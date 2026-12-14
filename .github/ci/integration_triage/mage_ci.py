"""Anonymous read-only XMage Maven triage, never a merge gate. Python 3.10+."""
from datetime import datetime, timezone
import json
from urllib.request import urlopen
from urllib.parse import urlencode
import re
import sys

REPO = "moeendres-png/mage"
BASE = "claude/xmage-mp-candidate-20260929"
PATH = ".github/workflows/maven.yml"


def get(path, **filters):
    url = f"https://api.github.com/repos/{REPO}/{path}?{urlencode(filters)}"
    with urlopen(url, timeout=20) as response:
        return json.load(response)


def exact_run(pr, runs):
    if runs["total_count"] != len(runs["workflow_runs"]):
        return "INCOMPLETE_PAGE"
    found = [r for r in runs["workflow_runs"] if r["path"] == PATH]
    if not found:
        return "NO_MAVEN_RUN"
    if len(found) != 1:
        return "REVIEW_MULTIPLE_RUNS"
    r = found[0]
    if (r["event"] != "pull_request" or r["head_sha"] != pr["head"]["sha"]
            or r["head_repository"]["full_name"] != REPO):
        return "WRONG_RUN"
    if not any(a["number"] == pr["number"] and a["head"]["sha"] == pr["head"]["sha"]
               and a["base"]["repo"]["id"] == a["head"]["repo"]["id"] == 1335754904
               and a["base"]["sha"] == pr["base"]["sha"] and a["base"]["ref"] == BASE
               for a in r["pull_requests"]):
        return "STALE_BASE_OR_PR"
    if r["status"] != "completed":
        return "PENDING"
    if r["conclusion"] != "success":
        return "RUN_" + str(r["conclusion"]).upper()
    return r


def triage(pr, compare, runs, jobs=None):
    if pr["head"]["repo"]["full_name"] != REPO or pr["base"]["ref"] != BASE:
        return "MANUAL_SCOPE"
    if (compare["behind_by"] != 0
            or compare["merge_base_commit"]["sha"] != pr["base"]["sha"]
            or not compare["commits"] or compare["commits"][-1]["sha"] != pr["head"]["sha"]):
        return "BASE_OR_HEAD_MISMATCH"
    r = exact_run(pr, runs)
    if isinstance(r, str):
        return r
    if jobs is None:
        jobs = get(f"actions/runs/{int(r['id'])}/jobs", filter="latest", per_page=100)
    if jobs["total_count"] != 1 or len(jobs["jobs"]) != 1:
        return "REVIEW_JOB_SET"
    j = jobs["jobs"][0]
    if (j["name"] != "build (17, temurin, jdk)" or j["run_id"] != r["id"]
            or j["run_attempt"] != r["run_attempt"] or j["head_sha"] != r["head_sha"]
            or j["status"] != "completed" or j["conclusion"] != "success"
            or [s["conclusion"] for s in j["steps"] if s["name"] == "Build and test"] != ["success"]):
        return "UNCONFIRMED_JOB"
    return "MAVEN_JOB_REPORTED_SUCCESS"


def main():
    print(datetime.now(timezone.utc).isoformat(), "Job metadata only; review workflow content, checkout and final reactor manually.")
    prs = get("pulls", state="open", per_page=100)
    if len(prs) >= 100:
        sys.exit("Incomplete snapshot: paginate manually")
    for p in prs:
        label = "HOLD" if p["draft"] or p["number"] == 79 else "REVIEW"
        try:
            head, base = p["head"]["sha"], p["base"]["sha"]
            if not all(re.fullmatch("[0-9a-f]{40}", s) for s in (base, head)):
                raise ValueError()
            if p["head"]["repo"]["full_name"] != REPO or p["base"]["ref"] != BASE:
                print(p["number"], label, head, base, "MANUAL_SCOPE")
                continue
            runs = get("actions/runs", event="pull_request", head_sha=head, per_page=100)
            result = exact_run(p, runs)
            status = result
            if isinstance(result, dict):
                c = get(f"compare/{base}...{head}")
                status = triage(p, c, runs)
                refreshed = get(f"pulls/{int(p['number'])}")
                if (refreshed["state"] != "open" or refreshed["head"]["sha"] != head
                        or refreshed["base"]["sha"] != base or refreshed["base"]["ref"] != BASE
                        or refreshed["draft"] != p["draft"]):
                    status = "SNAPSHOT_CHANGED"
            ids = [(r["id"], r["run_attempt"]) for r in runs["workflow_runs"] if r["path"] == PATH]
            print(p["number"], label, head, base, status, ids)
        except Exception as e:
            print(p["number"], "UNKNOWN", type(e).__name__)


if __name__ == "__main__":
    main()

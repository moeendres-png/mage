import json
from copy import deepcopy
from pathlib import Path
import mage_ci as ci

fixtures = json.loads(Path(__file__).with_name("samples.json").read_text())
for data in fixtures:
    n = data["pr"]["number"]
    expected = {75:"RUN_FAILURE",79:"MAVEN_JOB_REPORTED_SUCCESS"}.get(n,"NO_MAVEN_RUN")
    if ci.triage(**data) != expected:
        raise AssertionError(n)
good = next(x for x in fixtures if x["pr"]["number"] == 79)
cases = [
    ("pr.head.repo.full_name","other/repo"),
    ("compare.behind_by",1), ("compare.merge_base_commit.sha","old"),
    ("runs.total_count",2), ("runs.workflow_runs.0.path","other.yml"),
    ("runs.workflow_runs.0.event","push"), ("runs.workflow_runs.0.head_sha","stale"),
    ("runs.workflow_runs.0.pull_requests.0.base.repo.id",7),
    ("runs.workflow_runs.0.pull_requests.0.base.sha","moved"),
    ("runs.workflow_runs.0.status","pending"), ("runs.workflow_runs.0.conclusion","failure"),
    ("jobs.jobs.0.run_attempt",2), ("jobs.jobs.0.steps.4.conclusion","skipped"),
    ("jobs.jobs.0.name","unexpected"), ("jobs.jobs.0.run_id",1),
    ("jobs.jobs.0.head_sha","wrong"), ("jobs.total_count",99)]
for path, value in cases:
    record = deepcopy(good)
    parent = record
    keys = path.split(".")
    for k in keys[:-1]:
        parent = parent[int(k) if k.isdigit() else k]
    parent[keys[-1]] = value
    if ci.triage(**record) == "MAVEN_JOB_REPORTED_SUCCESS":
        raise AssertionError(path)
print(len(fixtures), "live snapshots +",len(cases),"negative controls passed")

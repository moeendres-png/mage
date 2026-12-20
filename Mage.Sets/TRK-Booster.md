# Star Trek Play Booster: XMage scope

- Official product: https://magic.wizards.com/en/news/feature/collecting-star-trek
- Sheet membership and weights: MTGJSON 5.3.0+20261213, https://mtgjson.com/api/v5/TRK.json
  (SHA-256 156ae62c45a777173d85f257a7bd8d489bcccfe3c230877fdbce2e32a38352fe)
  and https://mtgjson.com/api/v5/SDS.json
  (9125140f90f4967ce0777354b5d8531ed1b854ecaf6c40e2d2fd1c4f1b4fa7e1).
- Planet classes, related TRK printings and SDS registrations adapted from
  https://github.com/magefree/mage/tree/3559c758d9db1898a503bb1a341d107939962859/Mage.Sets/src/mage
  under the same MIT license as this fork (LICENSE.txt).

This pack is for a **partial implementation**, not retail simulation.
14 playable cards; seven common slots (one becomes a Stardates insert in
1/25 packs), three uncommons, one wildcard, one rare/mythic, one foil-sheet
draw and one dedicated land. No token or finish flags are modeled.
The two equal land sheets (foil and nonfoil) are collapsed. Their 60 units
allocate 30 to common Planet duals, 20 to regular basics and 5 to each of
the two special basic treatments. Wizards' published treatment percentages
are rounded. All 30 land printings and all 30 equally weighted SDS inserts
are supported.

Intersect each play sheet with implemented printings by exact set and
collector number: 43/82 commons, 17/138 uncommons, 33/180 rare/mythic,
93/395 wildcard and 93/395 foil. Exclude non-play printings. First draw
rarity using the complete sheet weights (C/U/R/M): wildcard
8264167560/22711625640/7137123840/1115175600, rare/mythic 0/0/2560/400,
foil 2608/1944/426/72. These include alternate treatments: for example,
the overall wildcard common probability is 21.067%, not just the published
20.8% for main-set commons. Draw a supported printing within that rarity
weighted by its sheet entry. Individual face and art odds therefore differ
from a retail pack. Repeated ordinary slots draw without replacement on
that sheet only. This is not a reconstruction of factory sheet sequencing.

This is a **static** intersection. The registry test pins all 143 TRK and
30 SDS registrations (including out-of-sheet entries), not future
printings. Reconcile any changes against the source sheet UUIDs, names,
collector numbers, class and rarity before updating those hashes.
No runtime guard is added for unrelated new printings. Keep partial
coverage explicit in release notes: 123 of 430 TRK play printings plus
30 of 30 SDS are modeled. Count all distinct play sheet UUIDs, including
the five uncommon-only TRK numbers 402, 406, 409, 419 and 420.
The standard client set label does not surface
this distinction. Do not treat this implementation as retail draft parity.
The normal draft controller does not guarantee clean cancellation on a
pack creation exception; do not activate unverified set tables.

Refresh the explicit supported subset and seeded fixtures together as more
cards become available. Reference streams use java.util.Random, one
nextInt(25) per pack for the insert (zero is a hit), nextDouble per sheet
draw, an extra nextInt(30) after the sixth common on a hit, and an extra
nextDouble before each mixed-rarity draw in C/U/R/M order. Order supported
printings by ascending (weight, number); sum remaining eligible units, then
take the interval containing floor(random * total). The digest format is
specified in StarTrekPlayBoosterTest.

MTGJSON license (https://mtgjson.com/license/):

Copyright © 2018 – Present, Zach Halpern
Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

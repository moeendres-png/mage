# Proposed fork-only exception: FBB and 4BB

Scope: enable the existing XMage English rules for the supported
Foreign Black Border (FBB) and Fourth Edition Foreign Black Border (4BB)
printings, using their own set codes and collector numbers. This does
not add translated game text, image retrieval or a general policy to
register foreign sets.

The upstream [discussion](https://github.com/magefree/mage/pull/6190#issuecomment-582354790)
and the unsupported-set statistics in VerifyCardDataTest historically
exclude non-English sets. The separate mandatory test_checkMissingSetData
requires implementations of sets with booster metadata including these
two sets. This fork exception does not change either test. The statistical
summary will continue to classify the sets as unsupported until a separate
decision. The two ScryfallImageSupportCards entries remain disabled.

## What is and is not supported

- FBB uses 302/307 printings, including Forest 306a. The source rows
  are 306 French and one German, not evidence of physical English editions.
- 4BB uses 373/378 printings, excluding the Fourth Edition-only 134+.
  Its 378 source rows are Spanish.
- Five unsupported rare printings per set are listed in the respective
  classes. Only existing card implementations are registered. No substitutes.
- Default draft boosters follow XMage's simplified 11 common, three
  uncommon, one rare model, not exact retail distributions. In particular
  FBB's original common and uncommon sheets contain 15 and 13 basic land
  entries respectively. XMage classifies them separately as LAND. Neither
  historical sheet weights nor a starter product are simulated.
- The source starter recipes are 45C + 13U + 2R or 45C + 12U + 3R
  for FBB and 22 basics + 26C + 9U + 3R for 4BB. These are not selectable
  products in this implementation. The existing required check tests set
  existence and whether the set has boosters, not each individual product.
- The tests bind each supported printing to its number, English rules name
  and rarity, and sample actual generated packs. Updating a parent set
  requires rechecking the registration digest against the source.

## Sources

MTGJSON 5.3.0+20261213, SHA-256:

- https://mtgjson.com/api/v5/FBB.json
  365a6e26f59d74d53d39ea57cf97c1c0e6a16af611ebcaf4c36a436c506eb6c1
- https://mtgjson.com/api/v5/4BB.json
  ceef4b3be4334078f4ca4d78e17b71a8283e7b9da509cd2f064468481aa52728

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

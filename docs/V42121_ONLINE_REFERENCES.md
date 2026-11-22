# Online-source-driven audit (physical-device checks deferred)

## Source priority and reproducibility

1. **Manufacturer specifications and official manuals** establish intended original-hardware behavior. Their claims are appropriate for source-level contract tests.
2. **User forums, including Reddit** contribute observations about confusing interactions and feature discoverability. They are anecdotal and do not establish exact hardware key sequencing or limits.
3. **Our tests** distinguish `online published-spec constant checks` from `source JVM`, `stubbed Android UI`, `native APK compilation` and `physical device/hardware comparison`. The last two are not established by this source release.

## Manufacturer references and grounded checks

- Official fx-991CW product page: https://www.casio.com/in/scientific-calculators/product.FX-991CW/ — the spreadsheet supports **45 rows × 5 columns**, with up to **170 data items**. `V42121OnlineReferenceTest` checks `SheetMath.ROWS`, `COLS` and `LIMIT` for these constants; it does not certify editor navigation or cell-clearing behavior.
- Official fx-991CW online manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW/ — use for future menu and key-by-key workflows for the original CW, not a newer UK edition with changed shortcuts.
- DJ-120D official product page: https://www.casio.com/in/basic-calculators/product.DJ-120D/ and international details https://www.casio-intl.com/asia/en/calc/products/DJ-120D/ — **150-step review** is specified for the non-Plus original model.
- MJ-12D original product page: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/ — original model's review supports up to **150 steps**. `V42121OnlineReferenceTest` confirms the shared source MAX_REVIEW_STEPS constant; it does not claim review-key parity.

## Community usability findings (not hardware ground truth)

- r/calculators 991CW discussion: https://www.reddit.com/r/calculators/comments/1idk1do/hot_take_the_casio_classwiz_is_actually_an_awful/ — some users report deep, slow menu navigation. Decision: expose Advanced math tools in a native task-oriented dashboard without altering authentic CW navigation.
- r/calculators comparison: https://www.reddit.com/r/calculators/comments/1an9is8/what_do_folks_here_think_of_the_casio_fx991cw/ — users note the original CW relocates functions into menus rather than dedicated keys. Decision: do not transfer CW navigation assumptions to Advanced.
- r/calculators spreadsheet persistence discussion: https://www.reddit.com/r/calculators/comments/1j1a9iv/casio_fx991ex_vs_casio_fx991cw_some_thoughts/ — anecdotal concerns about original hardware spreadsheet state when switching modes. This is **not** adopted as a specification until checked in the relevant original manual. Advanced snapshots instead use independent durable history by design.

## Deferred manual acceptance

The user does not possess all four originals. Therefore visual fidelity, device key sequences, fast-review timing, screen pixel comparison and physical tactile behavior are **not certified**. Source protection tests compare six original-mode engine/keypad files with the historical v4.21.8.1 hashes to catch accidental modifications. Official manuals support future scripted key-path cases, and community reports guide prioritization without overriding manuals.

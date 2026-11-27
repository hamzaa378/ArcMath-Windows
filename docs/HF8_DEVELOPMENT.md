# HF8 development checkpoint

## Baseline and scope

HF8 was developed against the exact user-verified HF7 ZIP, SHA-256 `9327270cee546d04da650c6cdd7af93e507aeaff5325f823a5cbfb6de2534926`. The original ZIP was not altered. HF8 is desktop-only; the separate mobile project is not included or modified. Physical profiles remain separate from the Advanced workspace.

## Implemented behavior

### Scientific Menu (CW)

- The contextual Matrix and Vector catalog now inserts register names and operations into a calculation expression instead of requiring the fixed operation forms. Four registers and the answer register are supported in both modes. The existing VARIABLE list remains a definition/edit portal.
- The Matrix Calc submenu supports square, cube, inverse, determinant, transpose and the documented 1–4-dimensional identity command. Expressions such as `Identity(2)+MatA`, `MatA*MatB+MatD`, and determinant followed by scalar arithmetic are supported.
- The Vector Calc submenu supports dot and cross products, angle and unit vector. The active angle setting is used. Absolute value of a vector yields magnitude. Register results are stored in VctAns, and vector/scalar result continuation is supported. The fourth register and CW-specific commands are not enabled in the ES parser.
- Register and command tokens support atomic cursor navigation and deletion. AC clears the expression and EXE returns from a computed result to its editable expression. Failed expressions preserve the last successful answer register.
- Scope limitation: this is the contextual Matrix/Vector command subset, not a complete reimplementation of every global Catalog category, exact full menu order, initial hint screen, or all physical store/copy routes. The previous TOOLS operation paths remain available for compatibility, pending a broader physical transition audit. Scientific LCD geometry is not pixel-exact.

### Business Review and Business Compact (DJ/MJ)

- CORRECT rollback for an invalid division edit retains the ledger and Grand Total; a subsequent valid correction works without restarting review.
- Corrected replay after a markup sale followed by an independent calculation: the old optional profit-inspection flag no longer suppresses the following calculation's Grand Total contribution.
- Root/memory/result terminal markers are not treated as editable operands. Correction of the input to a square-root calculation is supported.
- Limitations: no new INSERT/DELETE review feature, full memory-terminal replay, or complete physical replay semantics are claimed. Direct physical-device verification is still required.

### Scientific Classic (ES) and Advanced

The HF6/HF7 behavior is retained. The shared register parser changes are profile-gated; no new major ES workflow or Advanced feature was added. The extra ES SOLVE confirmation remains open.

## Manual references

- CW Matrix: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/matrix_calculations.html
- CW Vector: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/vector_calculations.html
- CW priority: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/technical_information/calculation_priority_sequence.html

## Verification and packaging

- HF8 new independent controller/engine assertions: 62/62.
- 10 targeted programs: 489 reported checks; 2 optional graphical programs: 278 reported checks. Total 12/12, 767 checks, tested on Linux JDK 21.0.12.1 with `--release 17` and Xvfb. Test sources from HF7 were not rewritten to achieve these results.
- All 56 included desktop test files compiled without external mobile project or SDK. 12 mobile-dependent differential test files are excluded from this desktop-only distribution, but remain in the original HF7 release. See EXCLUDED_MOBILE_TESTS.md.
- The inherited cross-profile regression is still open and is not in the targeted gate. Its original source remains included for future reconciliation.
- Windows HF8, GitHub Actions execution, optional JavaFX adapter, native Windows/Linux installer packaging, full physical calculator acceptance and the original comprehensive UI audit have not been run for this batch. No new 179-scenario recording pass is required for targeted verification.
- The build path now takes pure-Java dependencies from `desktop/core/src/main/java`, not from any external app tree. All platform-independent shared sources are kept byte-for-byte from HF7; the desktop-specific engine/controller files implement the new behavior. The public source ZIP includes no mobile app source, APKs, SDK, build files, or audit recordings. The original Java package names remain for API compatibility.

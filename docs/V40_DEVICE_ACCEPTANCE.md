# v4.0 physical-device acceptance checklist — pending

**Status:** All procedures below require an Android device and, for parity claims, the corresponding original fx-991CW/fx-991ES calculator. No on-hardware tests are claimed completed in the source authoring environment. QR and accessibility excluded.

## Priority acceptance cases (original CW)

1. **Distribution menu ordering:** HOME → Distribution. Check Binomial PD, Binomial CD, Normal PD, Normal CD, Inverse Normal, Poisson PD, Poisson CD in the exact original order. Exercise UP/DOWN/OK and BACK.
2. **Distribution List row errors:** Binomial PD → List. Enter valid x, negative x, and x exceeding n. Enter n and p, execute. Check `ERROR` appears only on invalid row(s), correct P values on valid rows. Edit a row and confirm recalculation state.
3. **Matrix entry and dimensions:** HOME → Matrix must show calculation screen. VARIABLE → MatA → Define → Rows 3 → Columns 1 → Confirm. Fill 3×1 grid; exit and revisit MatA to verify values/dimensions.
4. **Matrix answer arithmetic:** Define MatA, MatB. Compute `MatA + MatB` and observe MatAns. Press `+` and confirm input starts `MatAns+`. HOME and return to Matrix (same app), confirm MatAns remains. Open Vector; return to Matrix and verify MatAns no longer exists.
5. **Vector answer arithmetic:** Define VctA/VctB; compute vector sum and press `−` from VctAns result. HOME and switch to a different app. Check VctAns lifecycle.
6. **Reset: Settings & Data:** Save named matrix and vector, enter Distribution parameters and define f(x), and set ordinary variable A. SETTINGS → Reset → Settings & Data → Yes. Verify named data/functions cleared, ordinary A/Ans retained, contrast and Auto Power Off retained.
7. **Reset: Variable Memory:** Save named matrix/vector and a variable A. SETTINGS → Reset → Variable Memory → Yes. Verify A/Ans cleared but named matrix/vector still present. Repeat with Initialize All; both categories must clear.
8. **HOME function retention:** Define f(x), g(x). Visit HOME and return to Calculate/Table; check definitions cleared. Confirm named registers survive HOME.
9. **ES regression:** MODE → MATRIX, EQN and TABLE physical key routes; SHIFT/ALPHA labels and STORE/RECALL. Confirm no CW-specific menu choice leaks into ES profile.
10. **Screen/UI:** Android portrait, landscape, small phone and tablet; check yellow legends, fraction/root glyphs, HOME icons, LCD table row density, touch coordinates, and cursor scrolling. Compare matched-resolution screenshots with the physical model where practical.

## Acceptance evidence for each case

Record phone model, Android version, screen resolution/density, the exact keys pressed, original-calculator screen photo (where applicable), NovaCalc screenshot, numerical output, observed error text, state after BACK/AC/HOME, and pass/fail. A passing JVM stub regression is not physical-device acceptance.

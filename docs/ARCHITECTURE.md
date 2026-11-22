# NovaCalc v1.3 architecture

Native Java Android 10+ app, no runtime INTERNET permission or external math service. Original vector artwork is drawn in one `CalculatorSkin` View.

1. `MainActivity` creates exactly one full-window `CalculatorSkin`. Immersive sticky flags hide Android status/navigation bars until a system gesture reveals them. The app has **no bottom footer** and no action bar.
2. `CalculatorSkin` renders ES/CW × portrait/landscape as four independently authored virtual keypad layouts. It scales the entire virtual body to the physical Android viewport in X and Y; touch coordinates are inversely transformed using the same scale factors. Each profile has independent navigation-pad coordinates. It owns the in-LCD CW HOME pages, spreadsheet grid, unit-circle, number-line and offline graph displays.
3. `MainActivity` holds numeric expression editing, shift/alpha, memory and mode state, launches calculator apps, manages numeric forms and provides in-app HTML guides. Scalar variables, matrix/vector registers and style preferences persist through Android SharedPreferences. Spreadsheet values are session-only.
4. `Expression`, `Complex`, `CWMath`, `GraphMath`, `SheetMath`, `MatrixMath`, `PolynomialMath`, `EquationMath`, `StatisticsMath` and other math classes are ordinary Java, with no Android dependencies. `Expression` uses a bounded recursive-descent parser, never executes code from the input.
5. CW HOME uses 2×3 tile pages inside the calculator LCD. Arrow keys, central OK/EXE, numeric 1–6 and tapping a tile select apps. Spreadsheet navigates a 5×45 grid with four visible rows; EXE opens a native form to edit the focused cell. This is an improved interaction, but not yet an exact CW firmware editor.
6. Math Box and an additional offline graph draw via Canvas; graph source is computed by `GraphMath.sample` using the existing expression parser. No QR encoder or online handoff has been added.
7. Functions and audit HTML/Markdown files are generated from `scripts/build_docs.py`. Guides are offline assets; JavaScript is disabled in the WebView.
8. The mathematical engine has 480 regression checks. `check_keypad_geometry.py` validates four keypad layouts and six viewport mappings. `check_android_sources_with_stubs.sh` is Java source-level signature compilation only, **not a full Android SDK compilation**.

Remaining engineering work includes real device UI automation, nested editable MathIO, QR graph parity, individual TalkBack virtual-key semantics, and replacing remaining Android forms with authentic LCD-managed keypad workflows.

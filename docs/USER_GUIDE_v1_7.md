# NovaCalc v1.7 — physical-key workflows

## First run and display

1. Launch NovaCalc. Select **fx-991ES-style** or **fx-991CW-style** on the full-screen chooser. The calculator occupies the whole display; there is no footer.
2. In ES style, press **MODE** and select the desired mode. Press **SHIFT → MODE** for SETUP.
3. In CW style, press **HOME**, use the arrows to choose an app and press **EXE/OK**. Use **TOOLS** for app-specific operations; **CATALOG** for math functions and symbols; **FUNCTION** for `f(x)`/`g(x)` where available.
4. Settings can switch between the two styles without reinstalling the app.

## Statistics tables

**ES:** MODE → 3 (STAT) → choose data type. **CW:** HOME → Statistics → 1-Variable or 2-Variable. Values appear as a real LCD table, not a CSV prompt. Enter digits into the selected cell, use arrows to move, press EXE to commit, and use TOOLS for results or row operations. The Freq column is optional. Statistics maximum rows reflect the selected ES/CW profile.

## Equation coefficient editor

**ES:** MODE → EQN → select linear/quadratic/cubic. **CW:** HOME → Equation → Simul Equation (2/3/4 Unknowns) or Polynomial (degree 2/3/4). A navigable coefficient table appears. The column headings are `a,b,c,d,e` and rows denote equations. Type a coefficient, press EXE for the next cell, or use arrows to revisit one. The final EXE opens a result-by-result LCD screen. Move with ↑↓ and BACK returns to the editor. Additional NovaCalc polynomial degrees 5–8 use horizontally scrolling coefficient pages, not CSV values.

## Matrix editor

**CW:** HOME → Matrix → TOOLS → MatA/MatB/MatC/MatD. If a matrix is undefined, choose its size on the LCD using Rows and Columns (1–4) and press EXE to confirm. Enter every element using the cell grid; the active cell is highlighted. Use arrows to move, DEL to delete digits, and EXE to commit. BACK/AC stores the current defined register and exits. The content survives app changes. For a stored register, choose Edit, Define New or View.

**ES:** MODE → MATRIX → MatA/MatB/MatC (maximum 3×3). The available editor follows the ES profile limit.

For direct CW matrix calculations, enter expressions from CATALOG: `MatA+MatB`, `MatA*MatB`, `det(MatA)`, `transpose(MatA)`, `MatA^2`, `MatA^(-1)`. MatAns receives matrix results, and the LCD shows paginated rows. Some operation menu shortcuts are also available.

## Vectors and direct expressions

**CW:** HOME → Vector → TOOLS → VctA/VctB/VctC/VctD. Select the two- or three-dimensional editor and use the number keys and arrows to enter components. **ES:** MODE → VECTOR uses VctA–VctC.

Supported direct input includes `VctA+VctB`, `VctB-VctA`, `2*VctA`, `dot(VctA,VctB)`, `cross(VctA,VctB)`, `norm(VctA)`, `unit(VctA)`, and `angle(VctA,VctB)`. Numeric angle respects the current DEG/RAD/GRAD setting. Vector answers are stored as VctAns.

## Editor keys and safety

- **Arrows** move between coefficient, matrix and vector cells.
- **EXE / =** commits the current cell and moves forward; on the last cell, it solves or stores.
- **DEL** erases one character in a cell being edited.
- **AC or BACK** leaves the grid. For saved matrix/vector registers it commits valid edits; for equation/polynomial coefficient entry it exits without solving. It does **not** destroy the entire table.
- **TOOLS → Clear selected cell / Clear all cells** changes data intentionally.
- **CW VARIABLE** can insert a saved variable into a coefficient/matrix/vector field.

## ES/CW interface notes

SHIFT/ALPHA alternate legends are visible on the keys. ES SHIFT+sin gives asin; ES SHIFT+×10ˣ gives π. CW SHIFT+sin gives asin; CW SHIFT+7 gives π. The profiles intentionally differ in their memory keys, HOME/MODE selection and register capacity.

## Building on Windows

Requirements: JDK 17, Gradle 8.9 and Android SDK Platform 35. This is a source project with Android 10/API 29 configured as the minimum version. From the extracted `NovaCalc_Android_v1_7` directory:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

If Android Studio reports an SDK-location error, set `ANDROID_HOME` to your local SDK installation or add a valid `sdk.dir=...` to `local.properties`. Expected output after a successful build: `app\build\outputs\apk\debug\app-debug.apk`.

## Read before using in exams

This is an independent software calculator inspired by the originals. It has not been proven numerically identical to Casio firmware, and mobile apps may not be permitted in examination rooms. See `REAL_CALCULATOR_DIFFERENCES_v1_7.md` for the unimplemented and partial behaviors.

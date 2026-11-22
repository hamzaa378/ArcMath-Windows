# v1.6 update: CATALOG/FUNCTION navigation

Start with [`CATALOG_FUNCTION_GUIDE_v1_6.md`](CATALOG_FUNCTION_GUIDE_v1_6.md). It describes the newly corrected CW menu hierarchy and FUNCTION/FORMAT controls, and distinguishes supported operations from visual or firmware-level parity still missing.

---

# NovaCalc Android v1.5 — Easy User Guide

NovaCalc is a standalone, offline scientific calculator with a physical-style keypad. This is **not a Casio product or a complete clone**. Features and limitations are documented individually in [FUNCTION_REFERENCE.md](FUNCTION_REFERENCE.md) and [FEATURE_AUDIT.md](FEATURE_AUDIT.md). The same detailed help is inside the app. On ES press `SHIFT` then `MODE` → 9 → User guide; on CW press `TOOLS` → User guide. `CATALOG` opens the function list and `SETUP/SETTINGS` offers the function audit. There is **no toolbar outside the calculator**.


## What changed in v1.5: physical key routes and on-screen editors

The first screen asks **Classic ES** or **Modern CW**. The chosen interface uses the full available phone screen, without any bottom menu. In-key gold labels visibly identify shifted functions. ES **SHIFT + ×10ˣ** and CW **SHIFT + 7** insert π. Both calculators support **SHIFT + tan** for tan⁻¹, **SHIFT + sin** for sin⁻¹, and **SHIFT + cos** for cos⁻¹. Test in DEG mode: `atan(1)` → **45**. Use **hyp**, followed by `sin` for `sinh(`, or hyp + SHIFT + sin for `asinh(`.

Mathematical operation choices, coefficient forms and calculations use an **LCD menu/editor**, rather than opening your phone's keyboard. Move with the arrow pad. Press `=` (ES) or `EXE` (CW) to select a menu entry, move to the next input field, or evaluate the final field. `DEL` deletes, `AC` clears the active field, and left/right positions the edit cursor. CW CATALOG or ES SHIFT + log□ opens token insertion while editing; choose letters, commas, functions, angle names, or number-base names using arrows and EXE. CW BACK or ES ON closes the field editor without calculating.

To change calculators, choose **Change calculator style** in ES SHIFT + MODE / CW SETTINGS, and use CW SETTINGS → System Settings → Change NovaCalc style.

## 1. First calculation

1. Open the app. A full-screen chooser asks you to select **ES Classic** or **CW ClassWiz**. ES starts in COMP; CW starts with the HOME app grid. Choose a profile before calculations.
2. Press `2` `+` `3` `×` `4` `=`. You should see **14**.
3. Press `AC` to clear the expression. Use `DEL` to delete one character.
4. Use `◀` and `▶` to move the visible insertion cursor; `SHIFT` + `DEL` toggles insert/overwrite. `↑` and `↓` show previous calculations from this session.

## 2. What the physical-style keys do

| Key | How to use it |
|---|---|
| `SHIFT` | Tap once and then a yellow-labelled secondary key. |
| `ALPHA` | ES only: tap once, then a red-letter key A–F, X, Y or M. CW has VARIABLE instead. |
| `MODE` | Opens LCD mode menu; then tap `1` through `8`.  |
| `SHIFT MODE` | ES: 3 DEG, 4 RAD, 5 GRAD, 6 FIX + digit, 7 SCI + digit, 8 NORM + 1/2, 9 more NovaCalc options. |
| `RCL` | ES: RCL followed by red-letter key recalls; SHIFT → RCL (STO), then the red-letter key stores Ans. CW: use VARIABLE list. |
| `M+` | Add the last result to memory M. `SHIFT M+` subtracts it. |
| `Ans` | Insert the last calculation answer. |
| `x²`, `xʸ`, `x⁻¹` | Square, exponent, reciprocal. |
| `SHIFT x²` | Cube. |
| `√`, `SHIFT √` | Square root, cube root. |
| `SHIFT sin/cos/tan` | Inverse trig functions. |
| `hyp` then `sin/cos/tan` | Hyperbolic functions. |
| `ENG` | Engineering display; in CMPLX inserts `i`. |
| `ES SHIFT ×10ˣ` / `CW SHIFT 7` | Insert π; gold legend is visible in the key top area. |
| `ES SHIFT 7` / `ES SHIFT 8` | Open constants or unit conversions. CW SHIFT 8 inserts e. |
| `SHIFT ENG` | Insert ∠ for complex polar notation. |
| `SHIFT Ans` | Insert colon for a second calculation in the same expression. |
| `SHIFT )` | Insert comma for two-argument functions. |
| `SHIFT ÷` / `SHIFT ×` | Insert `ncr(` / `npr(` for combinations and permutations; close the function arguments with `)`. |
| `ES SHIFT log□` | Open the LCD function catalog; select with arrows and =. CW has a dedicated CATALOG key. |
| `S⇔D` | Switch to a rational approximation and back. |
| `×10ˣ` | Enter exponent `E` (e.g. `2E3`). |
| `SHIFT AC` | Switch the display off. Tap ON to turn it back on. |

## 3. The eight modes

- **COMP**: General arithmetic, trigonometry, logs, factorial, roots, powers, constants and numerical calculus.
- **CMPLX**: Enter complex expressions including `i` using ENG, e.g. `(3+4i)/(1+i)`. Enter polar input with `2∠30` or `pol(2,30)` in DEG. Complex utilities appear under FUNCTIONS.
- **STAT**: One-variable statistics with optional frequencies, linear/quadratic/logarithmic/exponential/power/inverse regression, normal P/Q/R, z-score standardization, plus binomial/Poisson distributions. Enter **one observation per LCD table cell**. Use arrows to move, `=`/`EXE` to commit; select results from ES `SHIFT+1` or CW `TOOLS`. No comma-separated STAT input.
- **BASE-N**: Signed 32-bit DEC/BIN/OCT/HEX conversions, logic operations, and direct base-specific expressions such as HEX `FF+1`.
- **EQN**: Linear equations in 2/3/4 unknowns, numerical polynomial roots of degrees 2–8, and exact-form quadratic roots for bounded integer coefficients. Higher-degree roots are extensions.
- **MATRIX**: Enter rows separated by semicolon `;`, values separated by comma `,`. E.g. `1,2;3,4`. Save MatA/MatB/MatC in the mode menu and use those names in operation forms.
- **TABLE**: Enter `f(x)` and optional `g(x)`, start/end and positive step. Max 100 rows.
- **VECTOR**: Enter 2D/3D vectors like `1,2,3`; choose dot, cross, magnitude, unit, sum and angle. Save VctA/VctB/VctC for reuse.

## 4. Worked questions

### Scientific
- `sin(30)` in DEG → 0.5
- `sin(π/2)` in RAD → 1
- `ncr(5,2)` through nCr form → 10
- `5!` → 120
- `logb(32,2)` → 5

### Complex
- `(1+i)^2` → 2i
- `abs(3+4i)` → 5
- `arg(1+i)` in DEG → 45
- `2∠30` in DEG → approximately 1.732050808 + i
- `sin(30°)` in RAD → 0.5

### Equations
For 2x+y=5 and x−y=1, choose MODE > EQN > two variables. Enter `2,1,5` and `1,-1,1`. You get x=2 and y=1.

For quadratic x²−3x+2=0, enter `1,-3,2` to obtain roots 1 and 2. For x²−2=0 choose **Exact quadratic roots** and enter `1,0,-2` to see a result containing √2.

### Matrices
Choose determinant and enter `1,2;3,4`. The determinant is −2. Choose inverse to get `[−2,1;1.5,−0.5]`.

### Calculus
- `d/dx`: f(x)=`x^3`, x=2 → approximately 12
- `∫`: f(x)=`x^2`, bounds 0 and 3 → approximately 9
- `SHIFT ∫`: Σ of `x^2` from 1 to 5 → 55
- `SHIFT CALC` (SOLVE): f(x)=`x^2-2`, initial guess 1 → approximately 1.414213562

### Tables
For `x^2+1`, x=0 to 3, step 1: values are 1, 2, 5, 10. Add g(x)=`x^3` to see both columns.

### Stats
For `1,2,3,4,5`, mean=3, population variance=2 and sample standard deviation≈1.58113883.

### Display settings

ES `SHIFT → MODE → 6 → 4` selects FIX4. CW `SETTINGS → Calc Settings → Number Format → Fix → 4`. Use FIX digits `4` to display π as `3.1416`, or mode `SCI`, digits `3` for three significant figures. NORM1 and NORM2 control the small-number scientific-notation threshold. These settings persist across app restarts.

### Base arithmetic and probabilities

In BASE-N → Direct arithmetic, enter `HEX` and `FF+1` to obtain hexadecimal `100`. In STAT → Binomial, enter n=5, k=2, p=.5 to get PMF=0.3125 and CDF=0.5. In STAT → Poisson, enter k=2 and λ=3 to obtain PMF≈0.22404.

### Vector
A=(1,2,3) and B=(4,5,6) give A·B=32.

## 5. Constants and conversions

Open FUNCTIONS to access 40 scientific constants and 40 directional unit conversions. Their values are contemporary and may differ from the historic tables embedded in a physical fx-991ES calculator. Individual entries are documented in the function reference.

## 6. Limitations and safety

Mathematical menus and coefficient-entry fields are now operated inside the calculator LCD using the arrow pad and calculator keys, though exact original firmware sequences are not duplicated. True textbook-style fraction/surd editing, full original SHIFT mappings, arbitrary-degree symbolic algebra and individual key focus for TalkBack remain incomplete. Named matrix and vector registers now persist on-device. The default portrait-style keypad also works in landscape through the two-panel horizontal arrangement. Numerical calculus and iterative polynomial solving are approximations. Verify sensitive results independently. An Android app is not necessarily allowed wherever a physical scientific calculator is permitted in an exam.

## 7. Trouble finding a function?

In CW press **CATALOG** for the function picker or **TOOLS → User guide** for instructions. In ES press **SHIFT + log□** for the function catalog, **SHIFT + MODE → 9 → User guide** for GUIDE, or SHIFT + MODE → View function coverage. The detailed function index includes **312 entries**, covering every implemented function family, 40 individual scientific constants, and 40 unit conversion directions.

## 8. Android 10 and the Java 27 build failure

The app targets Android 10 (API 29) and later, but has not been installed on all supported device sizes. Gradle 8.9 cannot run with Java 27. The updated Windows build script selects an installed JDK 17–22 (JDK 17 recommended) while leaving Java 27 in place. Read [WINDOWS_JAVA27_FIX.md](WINDOWS_JAVA27_FIX.md) for exact commands.


## 9. Two calculator styles — fullscreen v1.5

The entire available screen contains the calculator body, LCD and keys. There are **no bottom buttons, tabs, footer or scrolling area**. Android status/navigation bars are temporarily hidden with immersive mode; a system gesture can reveal them.

**Change style using physical-style calculator controls:**

- ES: press `SHIFT`, then `MODE` to enter SETUP, select `9` More settings → **Change NovaCalc style**, then **Modern CW**.
- CW: press `SETTINGS` → **System Settings** → **Change NovaCalc style**, then **Classic ES**.

The selected profile, angle mode and value memories persist, but the app asks you to select ES or CW whenever the activity is launched anew. The four keypad variants are ES portrait, ES landscape, CW portrait, CW landscape. In landscape, the LCD/arrow pad is on the left and the keypad on the right. On unusually small screens, keys may be physically small despite all staying visible.

**CW HOME:** Press `HOME`. Six app tiles appear inside the calculator LCD on each of the first two pages, with the last app on page three. Use the arrow pad to select a tile and press center `OK` or `EXE`; alternatively, tap the tile itself. `BACK`, `AC` or `HOME` exits HOME. This is not an external Android app-selection menu.

For long expressions, tap the LCD to see the on-calculator result/detail screen; use up/down to scroll and BACK/AC to exit.

### CW-specific navigation

| Control | What it does |
|---|---|
| HOME | 13-app grid: Calculate, Statistics, Distribution, Spreadsheet, Table, Equation, Inequality, Complex, Base-N, Matrix, Vector, Ratio, Math Box. |
| SETTINGS | Nested Calc Settings, System Settings, Reset, Get Started. Angle/number formats are under Calc Settings; app-specific controls and style are under System Settings. |
| FUNCTION | Save f(x), g(x); evaluate either at a chosen x; insert their expressions. |
| VARIABLE | Show, store, recall or clear saved memory values, including Z. |
| CATALOG | Full function picker. |
| TOOLS | Advanced menus for distribution, inequalities, ratios, spreadsheet, simulations and factorization. |
| FORMAT | Toggles fraction/decimal; SHIFT+FORMAT opens advanced formatting choices. |
| EXE | Evaluate an expression (same as ES `=`). |

### CW function workflows

- **Distribution:** Normal PD is normal density. Normal CD calculates a probability between lower/upper limits. Inverse Normal takes a left-tail area; for 0.975, μ=0 and σ=1 it returns approximately 1.959964. Binomial/Poisson each have probability and cumulative options.
- **Inequality:** Enter polynomial coefficients highest power first, degree 1–4, and one operator `>`, `>=`, `<`, `<=`. Example `1,0,-1`, `>=` gives x≤−1 or x≥1. This is numerical root/sign analysis and can be sensitive for repeated roots.
- **Ratio:** Enter A=2, B=3, D=9 into `A:B=X:D` to obtain X=6. The second form `A:B=C:X` solves for X in the last position.
- **Spreadsheet:** Cells A1–E45, up to 170 nonempty cells. Enter `2` in A1, `=A1*3` in A2, then `=SUM(A1:A2)` in A3. Results 2, 6, 8. Formula references, SUM, MEAN, MIN, MAX, and circular-reference error handling are available. Copy and Fill operations adjust relative references; a navigable LCD grid supports arrows, EXE editing and scrolling to all 45 rows. Cell formulas are entered using the calculator-LCD field editor and CATALOG tokens; system clipboard cut/paste and spreadsheet persistence remain unavailable.
- **Math Box:** Simulate 1–3 dice or coins over 1–250 trials. Number Line now plots polynomial solution regions and root markers in the LCD, while Unit Circle draws the circle, axes and angle radius with sine/cosine values. Finger-drag editing and full hardware firmware interactions remain incomplete.
- **Prime factorization:** Via TOOLS or FORMAT, 360 displays `2^3 × 3^2 × 5`. Supported integers range from 2 through 10^12.

### Accessibility and small screens

For TalkBack or an unusually small screen, select **ES SHIFT+MODE or CW SETTINGS → Accessible native-keypad mode**. Every key in this alternative is a native button with an accessible label. The drawn calculator keypad does not yet expose individual virtual keys for screen readers.

See [CW_UI_AND_APP_GUIDE.md](CW_UI_AND_APP_GUIDE.md) and [ANDROID_DEVICE_TEST_MATRIX.md](ANDROID_DEVICE_TEST_MATRIX.md) for more details and device verification procedures.

## 10. CW Spreadsheet using only calculator keys

Open `HOME → Spreadsheet`. The LCD shows columns `A`, `B`, `C`, `D`, `E` and four rows at a time. Press the physical-style arrows to select the cell; scrolling continues through row 45. Press `EXE` (or tap the already-selected cell) to enter a value or formula. Press EXE to commit the LCD field edit. Try `A1 = 2`, `A2 = =A1*3`; the grid shows 2 and 6. `TOOLS` exposes copy, fill, clear, and spreadsheet help. `AC` offers to clear the selected cell. Press `HOME` to return to the 13-app menu.

## 11. Visual Maths and offline graph

- **Unit circle:** `HOME → Math Box → Unit circle`, enter 30 in DEG using the LCD editor and press EXE on the final field. The LCD draws the unit circle, selected point and approximate cosine/sine values. `BACK` exits the display.
- **Number line:** `HOME → Math Box → Number line`, enter `1,0,-1` and `>=` in the LCD fields, then press EXE. The LCD marks roots and positive solution segments. `BACK` exits.
- **f(x) graph:** `CW TOOLS → Plot f(x) offline`. Set `x^2`, min `-3`, max `3`, then press EXE on the last LCD field. The LCD draws a small numerical function plot. This is an additional offline feature, **not the commercial CW QR graph handoff**.

## 12. Outstanding parity limitations

NovaCalc does **not** yet have a fully editable two-dimensional MathIO editor (nested fractions, roots, integrals), genuine CW QR graph handoff, exact commercial menu sequences or independent TalkBack accessibility nodes on every drawn key. Routine mathematical menus and input forms are now LCD-operated; the HTML user guide and an optional accessibility keypad still use native Android screens. Refer to the function audit for the actual coverage.


## 13. v1.5 — Physical statistics and variable workflows

The statistics dataset is **not comma-separated**: ES `MODE → 3 STAT` (select type) or CW `HOME → Statistics → 1-Variable / 2-Variable` opens a real cell grid. With optional frequency the grid has `x, Freq` or `x, y, Freq`; arrow keys move and `=`/EXE commits a cell. Open results with ES `SHIFT → 1` or CW `TOOLS`.

The ES gold **SHIFT** and pink **ALPHA** keys are color-coded. `SHIFT → RCL` then a red-marked letter key performs STO; plain RCL and a red key displays the saved value. `ALPHA → (-)` inserts A; `ALPHA → sin` inserts D.

CW has a gold SHIFT but **no separate ALPHA key**. It has a VARIABLE list and SHIFT-number shortcuts A–F, x, y, z. CW `SHIFT+x²` opens log input, `SHIFT+xʸ` reciprocal, `SHIFT+√` nth-root, and `SHIFT+log□` ln. For exact key path examples, see [PHYSICAL_WORKFLOWS_v1_5.md](PHYSICAL_WORKFLOWS_v1_5.md).

CW SETTINGS follows `Calc Settings → Angle Unit / Number Format / Input/Output / Statistics`, `System Settings`, `Reset`, and `Get Started`, with BACK returning to a parent menu. Color/key paths have been improved but original screen/font/2D input parity is still incomplete.

# NovaCalc v3.8 — MathIO expression editing and direct LCD selection

## What changed

The v3.7 MathIO tree still needed source-string edit ranges for direct interaction. This release adds `MathIODocument.java`, an immutable syntax tree containing sequences, text, operators, ordinary parentheses, function calls, and recursively nested native templates. An AST node serializes recursively to the existing evaluator's expression language. The AST protects all owned delimiters and exposes canonical ranges for a selection, including crossings of fraction bars, function prefixes, and parentheses.

The 2D renderer now publishes source-linked caret stops. `CalculatorSkin` maps actual LCD touch coordinates into those stops. A quick tap moves the cursor, a long press selects the nearby mathematical atom, and dragging across the LCD creates a range. A 2D visual highlight marks selected content. `MainActivity` routes tap/selection actions to `MathIODocument` and uses the same undo-aware editing transaction for replacement, function wrapping, fraction/power/root wrapping, and DEL. LEFT/RIGHT collapse a selection to its start/end. Undo/Redo restores a normalized document and clears the selection. These touch gestures are **NovaCalc Android conveniences**, not claims about physical ES/CW hardware touch interaction.

The source still preserves physical key sequences for both models, the distinct ES/CW menus, and the underlying evaluation engine. QR handoff remains out of scope.

## Source tests and status

Run `bash scripts/test_engine.sh` and `bash scripts/test_ui_paths.sh` on Linux with JDK 17 or later; on Windows run `scripts/build_windows.ps1` with JDK 17 and the Android SDK. v3.8 adds `V38AstAndHitTestingTest`, `V38MathSelectionUiTest`, and `V38MathTouchUiTest` to both release scripts. The UI test harness uses improved geometrically accurate Android `RectF` and synthetic `MotionEvent` signatures. They are local test doubles, **not** an installed emulator or real-device validation.

## Important remaining work

1. `MainActivity` still keeps a StringBuilder expression for compatibility with dozens of existing modes, though each MathI edit is normalized through the AST and selections operate on its slots. The evaluator is also a separate expression parser. An AST-only end-to-end editing/evaluation architecture is therefore **not complete**.
2. Exact Casio MathIO auto-parentheses, internal expression size limits, multiple statements and all partial-input error boundaries need differential hardware tests.
3. Pixel-accurate LCD text metrics, selection geometry, accessibility focus and gesture behavior require testing on Android devices at several resolutions and font scales.
4. The source-level tests are a growing sample of cases, not exhaustive proof of every fx-991ES and fx-991CW path. Proprietary QR operation is deliberately excluded.

**Release classification:** source-level improvements and JVM-verified UI paths. Not an Android Gradle build-certified APK and not hardware-certified 1:1 parity.

# v3.8 MathIO acceptance checklist

| Requirement | Source-level evidence | Status |
|---|---|---|
| Immutable hierarchical document, including operators, groups and user functions | `MathIODocument`, `V38AstAndHitTestingTest` | PASS |
| Round-trip serialization for supported nested template corpus | `V38AstAndHitTestingTest` | PASS |
| Protect nested fractions, function headers, commas and brackets during selection | `safeRange`, AST regression | PASS |
| Select and replace numerator/denominator, whole fraction and ordinary grouping | AST and production-key tests | PASS |
| 2D visual caret stops in numerator/denominator; long expressions | `NaturalMathLayout.Plan`, AST regression | PASS |
| LCD tap -> editor caret through `CalculatorSkin.onTouchEvent` | `V38MathTouchUiTest` | PASS in JVM test harness |
| LCD long press -> mathematical atom selection | `V38MathTouchUiTest` | PASS in JVM test harness |
| LCD drag -> structural selection | touch and MainActivity tests | PASS in JVM test harness |
| Highlight selection and replace with digits, DEL and function/root keys | renderer, key-dispatch tests | PASS in JVM test harness |
| ES and CW retain previous numerical and UI regressions | `scripts/test_engine.sh`, `scripts/test_ui_paths.sh` | PASS |
| Full independent AST editing state for every mode and mathematical evaluation | Mixed tree/serialized compatibility approach | PARTIAL |
| Exact Casio cursor, output metrics and errors | Real calculator comparison needed | NOT VERIFIED |
| Android Gradle APK compilation, emulator device gesture tests, TalkBack | Android SDK/device needed | NOT VERIFIED |
| Physical fx-991ES/fx-991CW behavior equivalence | Original devices needed | NOT VERIFIED |

*No 90% or 100% hardware-completion percentage can be inferred from these checks.*

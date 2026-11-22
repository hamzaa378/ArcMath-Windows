# v2.3 remaining differences versus physical fx-991ES / original fx-991CW

**Closed or improved:** TABLE editing and row limits now reflect the profile distinction; power is easier to access without losing normal multiplication; the APK source now includes adaptive and bitmap launcher assets.

| Feature | Remaining difference | Why it remains | How to validate or finish |
| --- | --- | --- | --- |
| Fully structured MathIO | Nested fraction/root/power editing is still limited versus a firmware mathematical editor | Current editor uses linear expression text plus graphical layout fragments | AST-based cursor/editor and visual differential tests |
| Exact keyboard and SHIFT/ALPHA legends | Some keys use NovaCalc shortcuts not present on the physical model | Accessibility changes and independently drawn keypad geometry | Key-by-key Casio manual map plus on-device comparison |
| CW TABLE exact firmware behavior | Cell clear, automatic recalc timing and settings retention differ in edge cases | Simplified in-memory table model | Compare every supported operation, including change of settings and app switching |
| ES TABLE exact prompts | Uses a single multi-field LCD form with sequential EXE/=/field movement, not a pixel-identical firmware screen | Shared NovaCalc input form | Rewrite model-specific screen transitions |
| CW Spreadsheet | Full row/column operations and layout parity remain incomplete | Separate grid and formula engine lack every firmware command | Expand sheet model and compare reference screenshots |
| CATALOG, FORMAT, FUNCTION and SETTINGS | Some context-specific submenus and key sequences differ | Many commands share generalized menu renderer | Create per-app menu transition test fixtures |
| Statistics and regression | Some result pages / order / formatting do not match every physical case | Shared display rows do not cover all firmware subtleties | Visual golden-image tests plus numerical comparison |
| Distribution and Math Box | List screen and graphical details remain approximate | Independently drawn UI and partial operations | Reference-video screenshot comparisons and touch-path tests |
| Exact symbolic result output | Full surd, π-form and firmware rounding not guaranteed | Numerical evaluator is not a general symbolic algebra system | Separate symbolic normalization engine and boundary tests |
| CW QR handoff | Not provided | Original proprietary QR-compatible payload and handoff not implemented | Add supported compatible alternative with clear labeling |
| Per-key TalkBack | Drawn keys have no separate virtual accessibility nodes | Canvas View rather than individual native Button widgets | Android ExploreByTouchHelper/accessibility node implementation |
| All Android screen sizes | Geometry tested statically, not visually on physical devices | Emulator/device validation is still required | Android 10, 12, 14, 16; small/tall/tablet/foldable, font scaling, cutouts |
| Full build and launcher rendering | v2.3 Android APK not built in this environment | Android SDK/Gradle runtime unavailable in container | User's Windows Android Studio build and home-screen icon check |

**Scope caveat:** Completing these differences requires feature engineering and device comparisons. Passing the Java suite does not establish one-to-one emulator parity with either calculator.

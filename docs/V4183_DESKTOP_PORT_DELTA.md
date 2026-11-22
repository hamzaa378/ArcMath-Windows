# Desktop handoff: delta from Android v4.18.2 to v4.18.3

The **newest Android baseline for the Windows and Linux port is v4.18.3**. Keep the previously supplied v4.18 → v4.18.2 handoff as well. The desktop roadmap remains v4.19 shared core, v4.20 Windows, v4.21 Linux, and v4.22 stabilization; the optional Enhanced profile is a feature of the existing core, not a new port phase.

## Shared code/state requirements

1. New `math/CalculatorProfile.java` has exactly three IDs: `ES`, `CW`, `ENHANCED`, with booleans `cwLayout` and `extendedFeatures`. Reuse this enum in the desktop controller. `restore(saved,oldCwPreference)` preserves compatibility with old persisted CW selection.
2. `MainActivity` maintains `calculatorProfile` and `enhancedProfile` while retaining the existing `cwProfile` branching: both CW and ENHANCED use the CW hardware engine and mode controllers. **Do not fork or duplicate the AST or numerical engine.**
3. Enhanced-only state: the history ring persists across HOME, and optional extended Table rows apply only when `enhancedProfile==true`. CW/ES hardware caps are enforced when their profiles are active even if a user previously selected a 500-row Enhanced preference.
4. The Enhanced tool-launcher actions are new UI-controller operations, not part of any Casio CATALOG/TOOLS/SETTINGS/FORMAT menus: quick app switch, prior expression/result snapshots, full-result inspector, readable display controls, and earlier NovaCalc extensions.
5. Port the quick switch cleanup carefully: discard transient edit/session data, apply the same HOME transitions as ordinary CW navigation, close HOME, then enter the requested app. Do not clear Enhanced calculation history during HOME, but do clear history when changing profiles.
6. Port the three-card profile selection to JavaFX. The Android short header tap opens Enhanced Tools; the desktop app should also expose it through a normal application menu/keyboard shortcut. The Android long-press app options should be accessible via a normal desktop menu.
7. Preserve the original model menus unchanged. Do not introduce Enhanced entries into physical CW/ES key functions or claim Enhanced is an actual Casio model.

## Acceptance tests to carry forward

- `engine-tests/V4183EnhancedProfileUiTest.java` verifies all profile definitions, 13-app quick switch, calculation/historical restoration, full-result screen, Enhanced capacity selection, isolation from the CW/ES menu, original header long-press, portrait and landscape touch selection, and profile-swap cleanup.
- Retain `V4182MenuAndFormatParityUiTest` and all inherited regression scripts. Port controller-only test logic into a platform-agnostic test module where possible.
- Check the calculation engine returns the same exact values for an expression across ES, CW and Enhanced; only the optional UI/navigation and limits are allowed to differ.
- Windows and Linux builds, installer generation and actual desktop rendering have **not** been performed by v4.18.3.

## Known remaining gaps

Hardware-identical glyphs, every CATALOG/TOOLS submenu, LCD font metrics, edge-case rounding, and native device rendering remain separate parity tasks. This patch does not claim those are complete. No Android SDK / Gradle APK test was available in the current environment.

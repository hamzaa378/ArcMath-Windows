#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
bash "$ROOT/scripts/build_desktop.sh"
mkdir -p "$ROOT/desktop/build/test-classes"
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/DesktopModelTest.java" "$ROOT/desktop/tests/DesktopModeServiceTest.java" "$ROOT/desktop/tests/V421DesktopParityTest.java" "$ROOT/desktop/tests/HardwareModeSessionTest.java" "$ROOT/desktop/tests/CrossProfileAndroidFlowTest.java" "$ROOT/desktop/tests/V422PhysicalKeyParityTest.java" "$ROOT/desktop/tests/V423WorkflowTest.java" "$ROOT/desktop/tests/V423StateStoreTest.java" "$ROOT/desktop/tests/V423ScalarWorkflowTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" DesktopModelTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" DesktopModeServiceTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" V421DesktopParityTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" HardwareModeSessionTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.CrossProfileAndroidFlowTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V422PhysicalKeyParityTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V423WorkflowTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V423StateStoreTest
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V423ScalarWorkflowTest
# Differential checks execute the production Android MainActivity dispatcher
# compiled against stubs, rather than a desktop copy of the menu definitions.
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes:$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/AndroidDesktopDifferentialTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes:$ROOT/engine-tests/android-stub-classes" \
  com.novacalc.desktop.AndroidDesktopDifferentialTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes:$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V423ProductionWorkflowDifferentialTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes:$ROOT/engine-tests/android-stub-classes" \
  com.novacalc.desktop.V423ProductionWorkflowDifferentialTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4231EnhancedParityTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4231EnhancedParityTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4232ParityTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4232ParityTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes:$ROOT/engine-tests/android-stub-classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4232AndroidGraphDifferentialTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes:$ROOT/engine-tests/android-stub-classes" com.novacalc.desktop.V4232AndroidGraphDifferentialTest
# Standalone Windows-compatible parity tests run on Linux too.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" \
  "$ROOT/desktop/tests/V4233WindowsMenuTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" \
  com.novacalc.desktop.V4233WindowsMenuTest
# Run *production Android MainActivity* vs desktop menu selection/key tests.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes:$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4233SubmenuDifferentialTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes:$ROOT/engine-tests/android-stub-classes" \
  com.novacalc.desktop.V4233SubmenuDifferentialTest
# 4.24.1: regressions for real Android CW HOME grid and ES Statistics.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" \
  "$ROOT/desktop/tests/V4234WindowsHomeAndStatsTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" \
  com.novacalc.desktop.V4234WindowsHomeAndStatsTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes:$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4234AndroidHomeAndEsStatsDifferentialTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes:$ROOT/engine-tests/android-stub-classes" \
  com.novacalc.desktop.V4234AndroidHomeAndEsStatsDifferentialTest
python3 "$ROOT/scripts/check_no_legacy_parser.py"
if command -v xvfb-run >/dev/null 2>&1; then
  # Main GUI creation: the process must stay alive for at least 2s without an exception.
  set +e
  timeout 5s xvfb-run -a java -jar "$ROOT/desktop/dist/ArcMathStudio-Desktop-v4.26.0.jar" > "$ROOT/desktop/build/gui.log" 2>&1
  code=$?
  set -e
  if [ "$code" -ne 124 ]; then echo "GUI exited unexpectedly ($code)"; cat "$ROOT/desktop/build/gui.log"; exit 1; fi
  if [ -s "$ROOT/desktop/build/gui.log" ]; then cat "$ROOT/desktop/build/gui.log"; exit 1; fi
  echo 'PASS: Java desktop window created and remained active under Xvfb'
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/SwingUiSmokeTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" SwingUiSmokeTest
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/ModeWorkspaceSmokeTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" ModeWorkspaceSmokeTest
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4231EnhancedGuiSmokeTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4231EnhancedGuiSmokeTest
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4232GuiParityTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4232GuiParityTest
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4234HomeGuiTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4234HomeGuiTest
else
  echo 'SKIP: GUI/Xvfb smoke test unavailable'
fi
# v4.24: graph inputs are edited on the physical LCD, without a secondary text editor.
if command -v xvfb-run >/dev/null 2>&1; then
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V424PhysicalGraphInputTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V424PhysicalGraphInputTest
fi

# v4.24.1 in-window APK-style profile selector and calculator face.
if command -v xvfb-run >/dev/null 2>&1; then
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4241ApkUiTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" V4241ApkUiTest
fi

# v4.26.0: validate the source-derived five-card Android selector, the 13-icon
# CW HOME launcher, the ES 4x2 mode screen, touch hitboxes and key navigation.
if command -v xvfb-run >/dev/null 2>&1; then
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4242SelectorParityTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4242SelectorParityTest
fi

# v4.26.0: CW/Enhanced Statistics CATALOG variable Store and Android
# five-row result navigation, with original ES context isolation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4243StatisticsParityTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4243StatisticsParityTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes:$ROOT/engine-tests/android-stub-classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4243AndroidStatisticsDifferentialTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes:$ROOT/engine-tests/android-stub-classes" com.novacalc.desktop.V4243AndroidStatisticsDifferentialTest

# v4.26.0: direct LCD workflows across Equation, Spreadsheet, Distribution,
# Matrix and Vector. Runs on Windows JDK 17 as well as Linux.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4244ModeParityTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4244ModeParityTest

# v4.26.0 Android 4.21.27 original model / ES setup / Advanced engine port
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V425Android42127PortTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V425Android42127PortTest

# v4.26.0 Android Advanced Studio GUI and mode-isolation acceptance
if command -v xvfb-run >/dev/null 2>&1; then
  javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V425StudioGuiTest.java"
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V425StudioGuiTest
fi

# v4.26.0 Android-derived structured LCD table, cell navigation and menu artwork.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" "$ROOT/desktop/tests/V4251TableMenuParityTest.java"
(cd "$ROOT" && java -Djava.awt.headless=true -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V4251TableMenuParityTest)

# v4.26.0: independent Android v4.21.34 Input/Output and Table parity.
javac --release 17 -encoding UTF-8 -cp "$ROOT/desktop/build/classes" -d "$ROOT/desktop/build/test-classes" \
  "$ROOT/desktop/tests/V426Android42134ParityTest.java" "$ROOT/desktop/tests/V426TableHeaderGuiTest.java"
java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V426Android42134ParityTest
if command -v xvfb-run >/dev/null 2>&1; then
  xvfb-run -a java -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/test-classes" com.novacalc.desktop.V426TableHeaderGuiTest
else
  echo 'SKIP: v4.26 GUI header hitbox test requires an active desktop or Xvfb'
fi

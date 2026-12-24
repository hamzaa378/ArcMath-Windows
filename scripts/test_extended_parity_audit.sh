#!/usr/bin/env bash
# Reproducible targeted headless tests (not a substitute for native device verification).
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR="$ROOT/desktop/dist/ArcMathStudio-Desktop-v4.26.22.jar"
[[ -f "$JAR" ]] || bash "$ROOT/scripts/build_desktop.sh"
TEST="$(mktemp -d)"
trap 'rm -rf "$TEST"' EXIT
CAPTURES="${1:-$TEST/captures}"
mkdir -p "$CAPTURES"
mapfile -d '' tests < <(find "$ROOT/desktop/tests" -maxdepth 1 -name '*.java' -print0 | sort -z)
javac --release 17 -encoding UTF-8 -cp "$JAR" -d "$TEST" "${tests[@]}"
CP="$JAR:$TEST"
for name in PhysicalFollowupAudit CommercialManualFollowupAudit CommercialLedgerAudit CommercialCorrectionFocusAudit CommercialAddModeAudit CommercialCorrectionPropertyAudit EsStructuredMemoryAudit CwStatInputContextAudit TableLiveSetupAudit BaseAnswerAudit RealModeIsolationAudit TouchPaintClipAudit HF8PhysicalWorkflowTest; do
    java -Djava.awt.headless=true -Darcmath.userDataDir="$TEST/state-$name" -cp "$CP" "com.novacalc.desktop.$name"
done
for name in CoordinateContextAudit EsErrorManualAudit EsSolveManualPromptAudit RotationPointerAudit TouchLargeKeyAudit AdvancedDiscoverabilityAudit; do
    java -Djava.awt.headless=true -Darcmath.userDataDir="$TEST/state-$name" -cp "$CP" "com.novacalc.desktop.$name" "$CAPTURES"
done

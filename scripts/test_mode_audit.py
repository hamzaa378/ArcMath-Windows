"""Compile and run the support-free Swing mode tests with Java 17+."""
import argparse
from pathlib import Path
import os
import subprocess
import tempfile

root = Path(__file__).resolve().parent.parent
p = argparse.ArgumentParser(description=__doc__)
p.add_argument("--previous", type=Path)
p.add_argument("--screenshots", type=Path)
args = p.parse_args()
jar = root / f"desktop/dist/ArcMathStudio-Desktop-v{(root / 'VERSION').read_text().strip()}.jar"
sources = root / "desktop/tests"
test_names = ["StudioHardwareUseTest", "DisplayAndArtworkAudit", "ModeInputOutputAudit", "PhysicalLcdParityAudit", "RegisterLcdAudit", "ReleaseEquivalenceFixTest", "PhysicalMenuParityAudit"]
if not jar.is_file():
    p.error(f"Build the desktop JAR first: {jar}")
with tempfile.TemporaryDirectory(prefix="arcmath-mode-tests-") as directory:
    subprocess.run(["javac", "--release", "17", "-encoding", "UTF-8", "-cp", str(jar),
                    "-d", directory, *(str(sources / (name + ".java")) for name in test_names)], check=True)
    def run(test, target, extra=()):
        return subprocess.run(["java", "-Djava.awt.headless=true", "-cp", str(target) + os.pathsep + directory,
                               "com.novacalc.desktop." + test, *extra]).returncode
    if args.previous:
        previous = args.previous.resolve()
        if not previous.is_file():
            p.error(f"Previous JAR not found: {previous}")
        print("Previous build (known differences may fail):", flush=True)
        run("RegisterLcdAudit", previous)
    print("Current build:", flush=True)
    screenshots = [str(args.screenshots.resolve())] if args.screenshots else []
    results = [run(t, jar, screenshots if t in ("PhysicalLcdParityAudit", "RegisterLcdAudit", "ReleaseEquivalenceFixTest", "PhysicalMenuParityAudit") else []) for t in test_names]
    raise SystemExit(int(any(results)))

#!/usr/bin/env bash
# Build a Windows NSIS installer on Linux using an explicitly supplied and
# checksum-verified Windows Java runtime. Native execution requires Windows.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
JAR="ArcMathStudio-Desktop-v$VERSION.jar"
: "${WINDOWS_RUNTIME:?set WINDOWS_RUNTIME to the root of a Windows Java 17+ desktop runtime}"
MAKENSIS="${MAKENSIS:-makensis}"
command -v "$MAKENSIS" >/dev/null || { echo 'makensis from NSIS 3 is required' >&2;exit 2; }
[[ -f "$WINDOWS_RUNTIME/bin/java.exe" && -f "$WINDOWS_RUNTIME/bin/javaw.exe" && -f "$WINDOWS_RUNTIME/lib/modules" && -f "$WINDOWS_RUNTIME/release" && -f "$WINDOWS_RUNTIME/bin/awt.dll" ]] || { echo 'Select a complete Windows Java desktop runtime.' >&2;exit 2; }
ARCH="$(python3 - "$WINDOWS_RUNTIME" <<'PY'
import pathlib,struct,sys,re
p=pathlib.Path(sys.argv[1])
data=(p/'bin/javaw.exe').read_bytes()
if data[:2]!=b'MZ': raise SystemExit('Not a Windows PE')
off=struct.unpack_from('<I',data,0x3c)[0]
if data[off:off+4]!=b'PE\0\0': raise SystemExit('Invalid PE signature')
arch={0x8664:'x64',0x14c:'x86'}.get(struct.unpack_from('<H',data,off+4)[0])
if arch is None: raise SystemExit('Only Windows x64/x86 installer layouts are supported')
line=(p/'release').read_text(errors='replace')
m=re.search(r'^JAVA_VERSION="(\d+)',line,re.M)
if not m or int(m.group(1))<17: raise SystemExit('Java 17 or newer required')
print(arch)
PY
)"
[[ "${SKIP_BUILD:-0}" = 1 ]] || bash "$ROOT/scripts/build_desktop.sh"
[[ -f "$ROOT/desktop/dist/$JAR" ]] || { echo "Build $JAR first." >&2;exit 2; }
IMAGE="$ROOT/desktop/native-packages/windows-direct/ArcMathStudio"
DIST="$ROOT/desktop/dist"
rm -rf -- "$IMAGE";mkdir -p "$IMAGE/runtime" "$IMAGE/app"
cp -a "$WINDOWS_RUNTIME/." "$IMAGE/runtime/"
cp "$ROOT/desktop/dist/$JAR" "$IMAGE/app/"
cp "$ROOT/desktop/installer/windows/ArcMathStudio.ico" "$IMAGE/"
cp "$ROOT/docs/THIRD_PARTY_RUNTIME_NOTICES.md" "$ROOT/docs/THIRD_PARTY_NSIS_NOTICE.txt" "$IMAGE/"
printf '%s\r\n' "$VERSION" > "$IMAGE/VERSION"
cat > "$IMAGE/Start_ArcMath.cmd" <<BAT
@echo off
setlocal
start "" "%~dp0runtime\\bin\\javaw.exe" "-Darcmath.userDataDir=%~dp0data" -jar "%~dp0app\\$JAR"
BAT
cat > "$IMAGE/RUN_SELF_TEST.cmd" <<BAT
@echo off
"%~dp0runtime\\bin\\java.exe" -jar "%~dp0app\\$JAR" --self-test
exit /b %ERRORLEVEL%
BAT
sed -i 's/$/\r/' "$IMAGE/"{Start_ArcMath.cmd,RUN_SELF_TEST.cmd}
cat > "$IMAGE/README_WINDOWS.txt" <<README
ArcMath Studio $VERSION, Windows $ARCH portable image with bundled Java desktop runtime.
Double-click Start_ArcMath.cmd to launch without installing; portable data stays in data/.
The NSIS installer instead creates a Start menu application shortcut and uses normal AppData preferences.
Windows 10 and 11 are the primary targets. Windows 7 and 8.1 require a runtime whose vendor
explicitly supports that OS and separate application testing.
Cross-built on Linux; Windows launch and install/uninstall were not executed by this script.
README
"$MAKENSIS" -V3 "-DAPP_IMAGE=$IMAGE" "-DOUTPUT_DIR=$DIST" "-DAPP_VERSION=$VERSION" "-DAPP_ARCH=$ARCH" -DDIRECT_JAVA "$ROOT/desktop/installer/windows/NovaCalcInstaller.nsi"
SETUP="$DIST/ArcMathStudio_v${VERSION}_Windows_Setup.exe"
[[ -s "$SETUP" ]] || { echo 'Setup missing' >&2;exit 1; }
# Deliver an architecture-specific portable ZIP in addition to the installer.
python3 - "$IMAGE" "$DIST/ArcMathStudio_v${VERSION}_Windows_${ARCH}_Bundled_Portable.zip" <<'PY'
from pathlib import Path
import sys,zipfile
root=Path(sys.argv[1]);target=Path(sys.argv[2])
with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=5) as z:
    for p in sorted(root.rglob('*')):
        if p.is_file(): z.write(p, p.relative_to(root.parent).as_posix())
PY
printf 'BUILT WINDOWS NSIS SETUP: %s (%s), cross-build only; native Windows verification pending.\n' "$SETUP" "$ARCH"

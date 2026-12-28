#!/usr/bin/env bash
set -euo pipefail
HERE="$(cd -- "$(dirname -- "$(readlink -f -- "$0")")" && pwd)"
APP="$(cd -- "$HERE/../lib/app" && pwd)"
VERSION="$(tr -d '\r\n' < "$HERE/../VERSION")"
JAR="$APP/ArcMathStudio-Desktop-v$VERSION.jar"
[[ -r "$JAR" ]] || { echo "ArcMath Studio JAR missing: $JAR" >&2;exit 2; }
# Choose an installed Java 17+ desktop runtime, not an older system alternative.
# A headless runtime is adequate for the documented --self-test only.
need_gui=1; [[ "${1:-}" == "--self-test" ]] && need_gui=0
candidates=()
[[ -z "${JAVA_HOME:-}" ]] || candidates+=("$JAVA_HOME/bin/java")
if command -v java >/dev/null; then candidates+=("$(command -v java)");fi
for home in /usr/lib/jvm/java-17* /usr/lib/jvm/java-21* /usr/lib/jvm/java-25* /usr/lib/jvm/jdk*; do
    [[ -d "$home" ]] && candidates+=("$home/bin/java")
done
for candidate in "${candidates[@]}"; do
    [[ -x "$candidate" ]] || continue
    details="$("$candidate" -XshowSettings:properties -version 2>&1)" || continue
    major="$(sed -nE 's/^[[:space:]]*java\.specification\.version[[:space:]]*=[[:space:]]*([0-9]+).*$/\1/p' <<< "$details" | head -n1)"
    [[ "$major" =~ ^[0-9]+$ && "$major" -ge 17 ]] || continue
    if [[ "$need_gui" = 1 ]]; then
        runtime="$(sed -nE 's/^[[:space:]]*java\.home[[:space:]]*=[[:space:]]*(.*)$/\1/p' <<< "$details" | head -n1)"
        [[ -r "$runtime/lib/libawt_xawt.so" ]] || continue
    fi
    exec "$candidate" -jar "$JAR" "$@"
done
echo 'ArcMath Studio requires Java 17 or newer with desktop/AWT support (not a headless-only JRE).' >&2
echo 'On Debian/Ubuntu install a supported openjdk-17-jre or openjdk-21-jre package.' >&2
exit 1

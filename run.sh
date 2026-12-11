#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

if [ -x "dist/BioLabManager/BioLabManager" ]; then
    exec "dist/BioLabManager/BioLabManager"
fi

JAVA="java"
if ! command -v java >/dev/null 2>&1; then
    case "$(uname -m)" in
        aarch64|arm64) ARCH="aarch64" ;;
        *) ARCH="x64" ;;
    esac
    mkdir -p ".runtime"
    echo "No Java found - downloading a portable Java runtime (one time)..."
    curl -fL "https://api.adoptium.net/v3/binary/latest/17/ga/linux/${ARCH}/jre/hotspot/normal/eclipse" \
        -o ".runtime/jre.tar.gz"
    tar -xzf ".runtime/jre.tar.gz" -C ".runtime"
    JAVA="$(find .runtime -maxdepth 2 -path '*/bin/java' | head -n 1)"
fi

if [ -f "dist/BioLabManager.jar" ]; then
    exec "$JAVA" -jar "dist/BioLabManager.jar"
fi

echo "Nothing to run yet. Please run ./build-linux.sh once (it needs a JDK 17), then run this script again."
exit 1

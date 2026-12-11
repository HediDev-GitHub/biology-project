#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v java >/dev/null 2>&1 || ! command -v jpackage >/dev/null 2>&1; then
    echo "A JDK 17 (not just a JRE) is needed to build. Install it with:"
    echo "  sudo apt update && sudo apt install -y openjdk-17-jdk"
    exit 1
fi

mkdir -p lib dist-build/input dist

if [ ! -f lib/sqlite-jdbc-3.40.1.0.jar ]; then
    echo "Downloading the embedded database driver..."
    curl -fL "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.40.1.0/sqlite-jdbc-3.40.1.0.jar" -o lib/sqlite-jdbc-3.40.1.0.jar
fi
if [ ! -f lib/mysql-connector-j-8.4.0.jar ]; then
    echo "Downloading the MySQL driver..."
    curl -fL "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar" -o lib/mysql-connector-j-8.4.0.jar
fi

rm -rf dist-build/input dist/BioLabManager
mkdir -p dist-build/input

echo "Compiling..."
find src -name '*.java' > dist-build/sources.txt
javac -d out @dist-build/sources.txt

jar --create --file dist-build/input/biolab-manager.jar --main-class com.endlosoft.biolab.Main -C out .
cp lib/sqlite-jdbc-3.40.1.0.jar lib/mysql-connector-j-8.4.0.jar dist-build/input/

echo "Creating the bundled Java runtime (no Java install needed for end users)..."
rm -rf dist-build/runtime
jlink --add-modules java.base,java.desktop,java.sql,java.prefs,java.logging,java.management,jdk.crypto.ec,jdk.unsupported --no-header-files --no-man-pages --strip-debug --output dist-build/runtime

echo "Building the app bundle (dist/BioLabManager)..."
jpackage --type app-image --name BioLabManager --dest dist --input dist-build/input --main-jar biolab-manager.jar --main-class com.endlosoft.biolab.Main --runtime-image dist-build/runtime --vendor "BioLab Manager" --description "BioLab Manager - Laboratory Records"

echo "Building the portable single-file jar (dist/BioLabManager.jar)..."
rm -rf dist-build/fat
mkdir -p dist-build/fat
(
    cd dist-build/fat
    jar xf ../input/biolab-manager.jar
    jar xf ../../lib/sqlite-jdbc-3.40.1.0.jar
    jar xf ../../lib/mysql-connector-j-8.4.0.jar
    mkdir -p META-INF/services
    printf 'com.mysql.cj.jdbc.Driver\norg.sqlite.JDBC\n' > META-INF/services/java.sql.Driver
    rm -f META-INF/*.SF META-INF/*.RSA META-INF/*.DSA
    jar --create --file ../../dist/BioLabManager.jar --main-class com.endlosoft.biolab.Main -C . .
)

echo "Compressing the Linux bundle..."
tar -czf dist/BioLabManager-Linux.tar.gz -C dist BioLabManager

echo
echo "Done! Give people dist/BioLabManager-Linux.tar.gz - they extract it and run ./BioLabManager/BioLabManager (or ./run.sh). No Java or database setup needed."

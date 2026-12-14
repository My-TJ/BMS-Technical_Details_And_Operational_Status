#!/bin/bash

# Stop on errors, unset variables, and failed commands in a pipeline.
set -euo pipefail

# Find the project directory so the script works from any current directory.
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

SOURCE_DIR="$SCRIPT_DIR/src"
BUILD_DIR="$SCRIPT_DIR/build"
JAR_FILE="$SCRIPT_DIR/BusManagementGroup2.jar"
MAIN_CLASS="com.ictuniversity.busmanagement.group2.Main"

if [[ ! -d "$SOURCE_DIR" ]]; then
    echo "Error: source directory not found: $SOURCE_DIR" >&2
    exit 1
fi

# Start with a clean output directory for this build.
echo "Starting with a clean output directory for this build..."

rm -rf "$BUILD_DIR" "$JAR_FILE"
mkdir -p "$BUILD_DIR"

echo "Clean output directory created successfully: $BUILD_DIR
"

# Compile every Java source file into the build directory.
echo "Compiling every Java source file into the build directory..."
mapfile -d '' SOURCE_FILES < <(find "$SOURCE_DIR" -name "*.java" -print0)
if (( ${#SOURCE_FILES[@]} == 0 )); then
    echo "Error: no Java source files found under $SOURCE_DIR" >&2
    exit 1
fi

javac -d "$BUILD_DIR" "${SOURCE_FILES[@]}"
echo "Java source files compiled successfully into the build directory : $BUILD_DIR/
"

echo "Creating complete executable JAR..."
jar cfe "$JAR_FILE" "$MAIN_CLASS" -C "$BUILD_DIR" .
echo "Executable JAR file created successfully: BusManagementGroup2.jar"
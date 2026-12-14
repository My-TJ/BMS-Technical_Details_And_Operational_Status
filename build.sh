#!/bin/bash

# Stop on errors, unset variables, and failed commands in a pipeline.
set -euo pipefail

# Find the project directory so the script works from any current directory.
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
echo "Find the project directory so the script works from any current directory...
"

# Java source and compiled class directories.
SOURCE_DIR="src"
BUILD_DIR="build"

# Start with a clean output directory for this build.
echo "Starting with a clean output directory for this build..."

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

echo "Clean output directory created successfully: $BUILD_DIR
"

# Compile every Java source file into the build directory.
echo "Compiling every Java source file into the build directory..."
find "$SOURCE_DIR" -name "*.java" -print0 | xargs -0 javac -d "$BUILD_DIR"
echo "Java source files compiled successfully into the build directory : $BUILD_DIR/
"

echo "Creating executable JAR file..."
jar cfe BusManagementGroup2.jar com.ictuniversity.busmanagement.group2.Main -C build .
echo "Executable JAR file created successfully: BusManagementGroup2.jar"
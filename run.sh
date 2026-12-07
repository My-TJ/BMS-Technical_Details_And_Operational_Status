#!/bin/bash

# Stop on errors, unset variables, and failed commands in a pipeline.
set -euo pipefail

# Find the project directory so the script works from any current directory.
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Java source and compiled class directories.
SOURCE_DIR="src"
BUILD_DIR="build"

# Start with a clean output directory for this build.
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

# Compile every Java source file into the build directory.
find "$SOURCE_DIR" -name "*.java" -print0 \
    | xargs -0 javac -d "$BUILD_DIR"

# Start the application's main class.
java -cp "$BUILD_DIR" com.ictuniversity.busmanagement.group2.Main

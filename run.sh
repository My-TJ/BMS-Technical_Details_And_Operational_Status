#!/bin/bash

# Stop on errors, unset variables, and failed commands in a pipeline.
set -euo pipefail

# Find the project directory so the script works from any current directory.
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
echo "Finding the project directory so the script works from any current directory...
"

# Java source and compiled class directories.
SOURCE_DIR="src"
BUILD_DIR="build"

if [ ! -f "BusManagementGroup2.jar" ]; then
    echo "Executable JAR file not found. Please run build.sh first."
    exit 1
fi

if [ ! -d "$BUILD_DIR" ]; then
    echo "Build directory not found. Please run build.sh first."
    exit 1
fi

# Start the application's main class.
java -cp "$BUILD_DIR" com.ictuniversity.busmanagement.group2.Main

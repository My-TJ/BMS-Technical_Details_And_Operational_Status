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

# Check if the executable JAR file exists, if not build the project.
if [ ! -f "BusManagementGroup2.jar" ]; then
    echo "Executable JAR file not found. Building the project..."
    ./build.sh
fi

# Check if the build directory exists, if not build the project.
if [ ! -d "$BUILD_DIR" ]; then
    echo "Build directory not found. Building the project..."
    ./build.sh
fi

# Start the application's main class.
java -jar BusManagementGroup2.jar

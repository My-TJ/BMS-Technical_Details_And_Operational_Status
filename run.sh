#!/bin/bash

# Stop immediately if any command fails
set -e

# Directory containing the Java source files
SOURCE_DIR="src"

# Directory where compiled .class files will be placed
BUILD_DIR="build"

# Create a clean build directory
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

# Compile all Java source files
find "$SOURCE_DIR" -name "*.java" -print0 \
    | xargs -0 javac -d "$BUILD_DIR"

# Run the application's main class
java -cp "$BUILD_DIR" com.ictuniversity.busmanagement.group2.Main
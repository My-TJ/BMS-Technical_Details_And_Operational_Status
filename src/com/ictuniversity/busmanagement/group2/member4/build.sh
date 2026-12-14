#!/bin/bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/../../../../../.." && pwd)"
SOURCE_DIR="$PROJECT_ROOT/src"
BUILD_DIR="$SCRIPT_DIR/build"
JAR_FILE="$SCRIPT_DIR/member4.jar"

rm -rf "$BUILD_DIR" "$JAR_FILE"
mkdir -p "$BUILD_DIR"

PROJECT_MEMBER_ROOT="$SOURCE_DIR/com/ictuniversity/busmanagement/group2"

find "$PROJECT_MEMBER_ROOT/member1" "$PROJECT_MEMBER_ROOT/member2" "$PROJECT_MEMBER_ROOT/member3" "$SCRIPT_DIR" -name "*.java" -print0 | xargs -0 javac -sourcepath "$SOURCE_DIR" -d "$BUILD_DIR"

jar cfe "$JAR_FILE" com.ictuniversity.busmanagement.group2.AllTests \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/domain \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/repository \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/service \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/report \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/BusTest.class \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/BusServiceTest.class \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/JsonDataStoreTest.class \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/MaintenanceServiceTest.class \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/AllTests.class

echo "Member 4 JAR created: $JAR_FILE"

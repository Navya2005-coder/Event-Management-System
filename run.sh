#!/bin/bash
# ============================================================
# EventHub - Run Script (Mac/Linux)
# ============================================================
# This compiles and runs the backend server.
# Make sure you have:
#   1. JDK 11+ installed (java -version to check)
#   2. mysql-connector-j-*.jar placed in the lib/ folder
#   3. MySQL running with event_management_db created (see database/schema.sql)
# ============================================================

echo "Compiling Java source files..."
mkdir -p bin

javac -cp "lib/*" -d bin $(find src -name "*.java")

if [ $? -ne 0 ]; then
  echo "Compilation failed. Fix errors above and try again."
  exit 1
fi

echo "Compilation successful. Starting server..."
echo ""

java -cp "bin:lib/*" com.eventmanagement.server.Main

#!/usr/bin/env bash
# Compile the Java backend and start the server (Linux / macOS)
set -e
cd "$(dirname "$0")"
mkdir -p backend/out
javac -encoding UTF-8 -d backend/out backend/src/*.java backend/src/exceptions/*.java
echo "Compiled OK. Starting server..."
java -cp backend/out Main "${1:-8080}"

#!/bin/sh
cd "$(dirname "$0")" || exit 1
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')

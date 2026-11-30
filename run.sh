#!/bin/sh
# Compile backend + Swing frontend together and launch the GUI (macOS / Linux).
cd "$(dirname "$0")" || exit 1
rm -rf out
javac -encoding UTF-8 -d out src/*.java || exit 1
java -cp out ParkingApp

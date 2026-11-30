@echo off
rem Compile backend + Swing frontend together and launch the GUI (Windows).
if exist out rmdir /s /q out
javac -encoding UTF-8 -d out src\*.java || exit /b 1
java -cp out ParkingApp

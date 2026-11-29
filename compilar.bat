@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > out\fuentes.txt
javac -encoding UTF-8 -d out @out\fuentes.txt

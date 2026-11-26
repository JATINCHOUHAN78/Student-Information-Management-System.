@echo off
if not exist out mkdir out
javac -encoding UTF-8 -cp lib\sqlite-jdbc.jar -d out src\sims\*.java
if errorlevel 1 pause & exit /b
java -cp "out;lib\sqlite-jdbc.jar" sims.Main

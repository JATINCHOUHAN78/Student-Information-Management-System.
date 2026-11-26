#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -cp lib/sqlite-jdbc.jar -d out src/sims/*.java && java -cp "out:lib/sqlite-jdbc.jar" sims.Main

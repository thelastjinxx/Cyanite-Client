#!/bin/bash
# Writes the signatures (names and types only, no code) of the game, Mojang and Fabric classes.
./gradlew writeClasspath --no-configuration-cache -q || exit 0
CP=$(paste -sd: build/classpath.txt)
while read -r jar; do
  [[ -f $jar ]] && unzip -Z1 "$jar" 2>/dev/null | grep -E '^(net/minecraft|com/mojang|net/fabricmc/fabric/api)/.*\.class$'
done < build/classpath.txt | sed 's/\.class$//; s#/#.#g' | sort -u > build/classes.txt
xargs -n 400 javap -p -cp "$CP" < build/classes.txt | gzip -9 > "$RUNNER_TEMP/api.txt.gz"

#!/bin/bash
# Writes the signatures (names and types only, no code) of the game, Mojang and Fabric classes.
./gradlew writeClasspath --no-configuration-cache -q || exit 0
CP=$(paste -sd: build/classpath.txt)
while read -r jar; do
  [[ -f $jar ]] && unzip -Z1 "$jar" 2>/dev/null | grep -E '^(net/minecraft|com/mojang|net/fabricmc/fabric/api)/.*\.class$'
done < build/classpath.txt | sed 's/\.class$//; s#/#.#g' | sort -u > build/classes.txt
xargs -n 400 javap -p -cp "$CP" < build/classes.txt | gzip -9 > "$RUNNER_TEMP/api.txt.gz"

# Which methods the client's own attack and use code call, so Cyanite can do the same.
javap -c -p -cp "$CP" net.minecraft.client.Minecraft net.minecraft.client.multiplayer.MultiPlayerGameMode \
  | awk '/^  [^ ]/ {m=$0} /invoke/ && m ~ /(startAttack|continueAttack|startUseItem|continueDestroyBlock|attack\()/ {print m " => " $NF}' > "$RUNNER_TEMP/calls.txt"

# Bytecode of the classes the mixins change, to check injection points against.
python3 .github/mixin-targets.py | xargs javap -c -p -s -cp "$CP" 2>&1 | gzip -9 > "$RUNNER_TEMP/mixin-bytecode.txt.gz"
javap -constants -cp "$CP" com.mojang.blaze3d.platform.InputConstants >> "$RUNNER_TEMP/calls.txt"

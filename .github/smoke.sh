#!/usr/bin/env bash
# Porting aid: start the real game under a virtual display, make Mixin apply every mixin, and switch
# every module on inside a test world.
set -o pipefail
sudo apt-get update -qq && sudo apt-get install -y -qq xvfb libgl1-mesa-dri mesa-vulkan-drivers > /dev/null
cp .github/smoke/CyaniteSmokeTest.java src/client/java/com/cyanite/client/
python3 - <<'PY'
import json
p='src/main/resources/fabric.mod.json'
s=open(p).read().replace('"entrypoints": {','"entrypoints": {\n\t\t"fabric-client-gametest": ["com.cyanite.client.CyaniteSmokeTest"],',1)
open(p,'w').write(s)
PY
printf '\nloom { runs { client { vmArg "-Dfabric.client.gametest"; vmArg "-Dfabric.client.gametest.disableNetworkSynchronizer=true" } } }\n' >> build.gradle
timeout 600 xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClient --no-configuration-cache 2>&1 | tee run.log
mkdir -p "$RUNNER_TEMP/shots"; find . -path '*screenshots*' -name '*.png' -exec cp {} "$RUNNER_TEMP/shots/" \;
git checkout -q -- src build.gradle && rm src/client/java/com/cyanite/client/CyaniteSmokeTest.java
grep -q "CYANITE_TEST finished" run.log && ! grep -q "Crash Report\|Mixin apply for mod cyanite_client failed" run.log

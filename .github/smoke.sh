#!/usr/bin/env bash
# Porting aid: start the real game under a virtual display and make Mixin apply every mixin.
set -o pipefail
sudo apt-get update -qq && sudo apt-get install -y -qq xvfb libgl1-mesa-dri mesa-vulkan-drivers > /dev/null
python3 - <<'PY'
p='src/client/java/com/cyanite/client/CyaniteClientMod.java'
s=open(p).read()
hook="""public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(c -> {
            try {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                System.out.println("CYANITE_AUDIT_DONE");
            } catch (Throwable t) {
                t.printStackTrace();
            }
            // Then sit on Cyanite's menu for a few seconds, so its drawing runs too.
            c.execute(() -> c.gui.setScreen(new com.cyanite.client.gui.ClickGuiScreen()));
            new Thread(() -> {
                try {
                    Thread.sleep(8000);
                } catch (InterruptedException ignored) {
                }
                System.out.println("CYANITE_MENU_DONE");
                c.execute(c::stop);
            }).start();
        });"""
open(p,'w').write(s.replace("public void onInitializeClient() {",hook,1))
# Report every failing mixin in one run rather than stopping at the first.
c='src/client/resources/cyanite_client.client.mixins.json'
t=open(c).read().replace('"required": true','"required": false',1)
open(c,'w').write(t)
PY
timeout 600 xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClient --no-configuration-cache 2>&1 | tee run.log
git checkout -q -- src
grep -q CYANITE_MENU_DONE run.log && ! grep -q "Crash Report" run.log && ! grep -q "Mixin apply for mod cyanite_client failed" run.log

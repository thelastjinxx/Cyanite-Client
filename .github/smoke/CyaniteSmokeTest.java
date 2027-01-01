package com.cyanite.client;

import com.cyanite.client.gui.ClickGuiScreen;
import com.cyanite.client.system.Category;
import com.cyanite.client.system.Module;
import com.cyanite.client.system.Modules;
import com.cyanite.client.visuals.Group;
import com.cyanite.client.visuals.Visuals;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/** Porting aid, copied into the sources by smoke.sh only: switches everything on inside a real world. */
public class CyaniteSmokeTest implements FabricClientGameTest {
    private static void log(String s) {
        System.out.println("CYANITE_TEST " + s);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(mc -> org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit());
        log("audit done");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(60);
            for (String command : new String[] {"time set day", "summon zombie ~ ~ ~5 {NoAI:1b}", "summon villager ~2 ~ ~5 {NoAI:1b}",
                "summon end_crystal ~-2 ~ ~5", "setblock ~1 ~ ~3 chest", "setblock ~-1 ~ ~3 diamond_ore", "give @s diamond_sword"}) {
                world.getServer().runCommand("execute at @p run " + command);
            }
            context.waitTicks(20);
            for (Category category : Category.values()) {
                for (Module module : context.computeOnClient(mc -> Modules.get(category))) {
                    log("module " + module.name);
                    context.runOnClient(mc -> module.setEnabled(true));
                    context.waitTicks(4);
                    context.runOnClient(mc -> {
                        module.setEnabled(false);
                        mc.gui.setScreen(null);
                    });
                    context.waitTicks(1);
                }
            }
            for (Group group : Visuals.GROUPS) {
                log("visual " + group.name);
                context.runOnClient(mc -> group.enabled.set(true));
                context.waitTicks(3);
            }
            context.waitTicks(20);
            context.takeScreenshot("visuals");
            context.runOnClient(mc -> Visuals.GROUPS.forEach(g -> g.enabled.set(false)));
            context.runOnClient(mc -> Modules.get(Category.RENDER).forEach(m -> {
                if (m.name.equals("ESP") || m.name.equals("Storage ESP") || m.name.equals("Tracers") || m.name.equals("Nametags")) {
                    m.setEnabled(true);
                }
            }));
            context.waitTicks(30);
            context.takeScreenshot("esp");
            context.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_INSERT);
            context.waitTicks(20);
            log("menu key opened " + context.computeOnClient(mc -> String.valueOf(mc.gui.screen())));
            context.takeScreenshot("menu");
            context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
            context.waitTicks(20);
            context.runOnClient(mc -> mc.gui.setScreen(null));
            context.waitTicks(20);
        }
        context.waitTicks(20);
        context.takeScreenshot("title");
        log("finished");
    }
}

package com.cyanite.client.modules.render;

import com.cyanite.client.system.Category;
import com.cyanite.client.system.Module;
import com.cyanite.client.system.setting.ModeSetting;

import java.util.List;

/**
 * Motion blur: each frame of the world is blended with the ones before it, so turning and moving
 * smear smoothly. Done before the HUD is drawn, so your HUD and menus stay sharp. A post effect of
 * Cyanite's own (assets/cyanite_client/post_effect), one for each strength.
 */
public class MotionBlur extends Module {
    private final ModeSetting strength = add(new ModeSetting("Strength", "Medium", List.of("Low", "Medium", "High")));

    public MotionBlur() {
        super(Category.RENDER, "Motion Blur", "Smooth blur when you turn and move; the HUD stays sharp (not working yet on 26.3)");
    }

    @Override
    public String getInfo() {
        return strength.get();
    }

    /** Right after the world's drawn, before the HUD (the game renderer's hook). */
    public void apply() {
        // Switched off on 26.3: its shader does not load there yet.
    }
}

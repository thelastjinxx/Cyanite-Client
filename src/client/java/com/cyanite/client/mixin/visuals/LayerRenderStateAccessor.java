package com.cyanite.client.mixin.visuals;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface LayerRenderStateAccessor {
    @Accessor("quads")
    ItemQuads cyanite$quads();

    @Accessor("quads")
    void cyanite$setQuads(ItemQuads quads);

    @Accessor("tintLayers")
    IntList cyanite$tintLayers();

    @Accessor("specialRenderer")
    SpecialModelRenderer<Object> cyanite$specialRenderer();
}

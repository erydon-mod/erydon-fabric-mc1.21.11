package com.oliver.erydon.mixin.client;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.block.model.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/** Keep vanilla's display transforms, tints and render layers when supplying procedural geometry. */
@Mixin(BlockModelWrapper.class)
public interface CuboidItemModelAccessor {
    @Accessor("quads") List<BakedQuad> erydon$quads();
    @Accessor("tints") List<ItemTintSource> erydon$tints();
    @Accessor("properties") ModelRenderProperties erydon$properties();
    @Accessor("renderType") java.util.function.Function<?, ?> erydon$renderType();

    @Invoker("<init>")
    static BlockModelWrapper erydon$create(List<ItemTintSource> tints, List<BakedQuad> quads,
                                               ModelRenderProperties properties, java.util.function.Function<?, ?> renderType) {
        throw new AssertionError();
    }
}

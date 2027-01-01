package com.oliver.erydon;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.concurrent.atomic.AtomicInteger;

/** Supply the required construction keys for anonymous blocks in isolated launch probes. */
public final class FixtureProperties {
    private static final AtomicInteger NEXT = new AtomicInteger();

    private FixtureProperties() {}

    /** The protected constructor is the native dispenser-style path on 1.21.11. */
    public static net.minecraft.world.item.context.UseOnContext nonPlayer(
            net.minecraft.world.level.Level level, net.minecraft.world.item.ItemStack stack,
            net.minecraft.world.phys.BlockHitResult hit) {
        return new net.minecraft.world.item.context.UseOnContext(level, null,
                net.minecraft.world.InteractionHand.MAIN_HAND, stack, hit) {};
    }

    private static Identifier nextId() {
        return Identifier.fromNamespaceAndPath("erydon", "test/fixture_" + NEXT.getAndIncrement());
    }

    public static BlockBehaviour.Properties block() {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, nextId()));
    }

    public static BlockBehaviour.Properties copy(Block source) {
        return BlockBehaviour.Properties.ofFullCopy(source).setId(ResourceKey.create(Registries.BLOCK, nextId()));
    }

    public static Item.Properties item(Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    public static Item.Properties item() {
        return item(nextId());
    }
}

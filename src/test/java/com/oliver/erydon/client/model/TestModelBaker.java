package com.oliver.erydon.client.model;

import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.SpriteGetter;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;

import java.io.Reader;
import java.io.StringReader;
import java.util.function.Function;

/** Headless model fixture. Minecraft resolves parent textures and bakes faces as in a reload. */
final class TestModelBaker implements ModelBaker, ModelBaker.PartCache {
    private record Resolved(String debugName, UnbakedModel wrapped, ResolvedModel parent) implements ResolvedModel { }

    private final Function<Identifier, ResolvedModel> models;
    private final Function<Material, TextureAtlasSprite> sprites;
    private SpriteGetter materials;

    TestModelBaker(Function<Identifier, ResolvedModel> models, Function<Material, TextureAtlasSprite> sprites) {
        this.models = models;
        this.sprites = sprites;
    }

    static ArchitecturalModel read(String json) {
        return read(new StringReader(json));
    }

    static ArchitecturalModel read(Reader reader) {
        var resolved = new Resolved("fixture", BlockModel.fromStream(reader), null);
        return ArchitecturalModel.resolve(new TestModelBaker(id -> resolved, null),
                Identifier.fromNamespaceAndPath("erydon", "block/fixture"));
    }

    static ArchitecturalModel resolve(Identifier id, Function<Identifier, BlockModel> models) {
        var baker = new TestModelBaker(key -> resolveParent(key, models), null);
        return ArchitecturalModel.resolve(baker, id);
    }

    static ResolvedModel resolveParent(Identifier id, Function<Identifier, BlockModel> models) {
        var model = models.apply(id);
        return new Resolved(id.toString(), model, model.parent() == null || !model.parent().getNamespace().equals("erydon")
                ? null : resolveParent(model.parent(), models));
    }

    static net.fabricmc.fabric.api.renderer.v1.mesh.Mesh drain(
            net.fabricmc.fabric.api.renderer.v1.mesh.MutableMesh builder) {
        var snapshot = builder.immutableCopy();
        builder.clear();
        return snapshot;
    }

    static RenderContext.BakedModelConsumer consumer(java.util.function.Consumer<ErydonModel> target) {
        return new RenderContext.BakedModelConsumer() {
            public void accept(ErydonModel model) { target.accept(model); }
            public void accept(ErydonModel model, net.minecraft.world.level.block.state.BlockState state) {
                target.accept(model);
            }
        };
    }

    @Override public ResolvedModel getModel(Identifier id) { return models.apply(id); }
    @Override public BlockModelPart missingBlockModelPart() { throw new AssertionError("Unexpected missing model"); }
    @Override public SpriteGetter sprites() {
        if (materials == null) materials = new SpriteGetter() {
            @Override public TextureAtlasSprite get(Material material, ModelDebugName owner) {
                return sprites.apply(material);
            }
            @Override public TextureAtlasSprite reportMissingReference(String key, ModelDebugName owner) {
                throw new AssertionError("Unexpected missing material " + key + " on " + owner);
            }
        };
        return materials;
    }
    @Override public ModelBaker.PartCache parts() { return this; }
    @Override public Vector3fc vector(Vector3fc vector) { return vector; }
    @Override public <T> T compute(SharedOperationKey<T> key) { return key.compute(this); }
}

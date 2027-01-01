package com.oliver.erydon.client.model;

import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;
import java.util.List;

/** View of the resolved cuboid geometry, retaining the child's material bindings. */
record ArchitecturalModel(ModelBaker baker, ResolvedModel resolved, SimpleUnbakedGeometry geometry) {
    static ArchitecturalModel resolve(ModelBaker baker, Identifier id) {
        var model = baker.getModel(id);
        return model.getTopGeometry() instanceof SimpleUnbakedGeometry geometry
                ? new ArchitecturalModel(baker, model, geometry) : null;
    }

    List<BlockElement> getElements() { return geometry.elements(); }
    List<Identifier> getModelDependencies() {
        var parent = resolved.wrapped().parent();
        return parent == null ? List.of() : List.of(parent);
    }
    Material resolveSprite(String key) { return resolved.getTopTextureSlots().getMaterial(key); }
    TextureAtlasSprite sprite(Material material) { return baker.sprites().get(material, resolved); }

    GeometryQuad bake(Vector3fc from, Vector3fc to, BlockElementFace face, TextureAtlasSprite sprite,
                      Direction side, ModelState state, BlockElementRotation rotation, boolean shade) {
        return new GeometryQuad(FaceBakery.bakeQuad(baker.parts(), from, to, face,
                sprite, side, state, rotation, shade, 0));
    }
}

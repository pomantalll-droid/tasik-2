package com.example.tubboats.client;

import com.example.tubboats.TubBoats;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;

public class TubBoatsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TubBoats.TUBS.forEach((name, type) -> {
            ModelLayerLocation layer = new ModelLayerLocation(
                    Identifier.fromNamespaceAndPath(TubBoats.MOD_ID, "boat/" + name), "main");
            ModelLayerRegistry.registerModelLayer(layer, TubBoatsClient::createTub);
            EntityRenderers.register(type, context -> new BoatRenderer(context, layer));
        });
    }

    /** A hollow rectangular tub with a rim. Model Y points down. */
    private static LayerDefinition createTub() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        part(root, "bottom", box(-14, 3, -8, 28, 3, 16));
        // Each side is a wall plus a slightly wider lip on top.
        part(root, "left", box(-16, -3, 8, 32, 9, 2).addBox(-17, -4, 8, 34, 1, 3));
        part(root, "right", box(-16, -3, -10, 32, 9, 2).addBox(-17, -4, -11, 34, 1, 3));
        part(root, "front", box(14, -3, -8, 2, 9, 16).addBox(14, -4, -8, 3, 1, 16));
        part(root, "back", box(-16, -3, -8, 2, 9, 16).addBox(-17, -4, -8, 3, 1, 16));
        // The vanilla boat model expects these parts; left empty so there are no oars.
        part(root, "left_paddle", CubeListBuilder.create());
        part(root, "right_paddle", CubeListBuilder.create());
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static CubeListBuilder box(float x, float y, float z, float w, float h, float d) {
        return CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d);
    }

    private static void part(PartDefinition root, String name, CubeListBuilder cubes) {
        root.addOrReplaceChild(name, cubes, PartPose.ZERO);
    }
}

package com.example.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class ChinaHatRenderer {
    private static final int SEGMENTS = 40;

    private ChinaHatRenderer() {
    }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(ChinaHatRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        if (!VuzetModules.isEnabled("ChinaHat")) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null || minecraft.level == null || player.isInvisible()) {
            return;
        }

        Vec3 camera = context.worldState().cameraRenderState.pos;
        double centerX = player.getX() - camera.x;
        double centerY = player.getY() + player.getBbHeight() - 0.12 - camera.y;
        double centerZ = player.getZ() - camera.z;

        float radius = 0.58F;
        float coneHeight = 0.34F;

        Matrix4f matrix = new Matrix4f();
        VertexConsumer vertices = context.consumers().getBuffer(RenderTypes.debugTriangleFan());

        // Red cone: apex first, followed by the circular brim edge.
        vertices.addVertex(matrix, (float) centerX, (float) (centerY + coneHeight),
                (float) centerZ).setColor(0.88F, 0.04F, 0.06F, 1.0F);

        for (int i = 0; i <= SEGMENTS; i++) {
            double angle = Math.PI * 2.0 * i / SEGMENTS;
            float x = (float) (centerX + Math.cos(angle) * radius);
            float z = (float) (centerZ + Math.sin(angle) * radius);
            vertices.addVertex(matrix, x, (float) centerY, z)
                    .setColor(0.88F, 0.04F, 0.06F, 1.0F);
        }

        // Gold brim ring, rendered as a second triangle fan.
        VertexConsumer brim = context.consumers().getBuffer(RenderTypes.debugTriangleFan());
        brim.addVertex(matrix, (float) centerX, (float) (centerY - 0.015),
                (float) centerZ).setColor(1.0F, 0.72F, 0.08F, 1.0F);

        for (int i = 0; i <= SEGMENTS; i++) {
            double angle = Math.PI * 2.0 * i / SEGMENTS;
            float x = (float) (centerX + Math.cos(angle) * radius * 1.08);
            float z = (float) (centerZ + Math.sin(angle) * radius * 1.08);
            brim.addVertex(matrix, x, (float) (centerY - 0.015), z)
                    .setColor(1.0F, 0.72F, 0.08F, 1.0F);
        }
    }
}

package com.fastvisual.modules.impl.world;

import com.fastvisual.modules.Category;
import com.fastvisual.modules.VisualModule;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.LinkedList;

public class Trails extends VisualModule {
    private final LinkedList<Vec3d> points = new LinkedList<>();

    public Trails() {
        super("Trails", "Неоновый шлейф за игроком", Category.WORLD);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        points.add(mc.player.getPos().add(0, 0.1, 0));
        if (points.size() > 35) points.removeFirst();
    }

    @Override
    public void onRender3D(MatrixStack matrices, float tickDelta, Vec3d cameraPos) {
        if (!isEnabled() || points.size() < 2) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < points.size(); i++) {
            Vec3d p = points.get(i);
            float alpha = (float) i / points.size();
            buffer.vertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                  .color(0.3f, 0.6f, 1.0f, alpha).next();
        }
        tessellator.draw();
        matrices.pop();
        RenderSystem.disableBlend();
    }
                                                             }

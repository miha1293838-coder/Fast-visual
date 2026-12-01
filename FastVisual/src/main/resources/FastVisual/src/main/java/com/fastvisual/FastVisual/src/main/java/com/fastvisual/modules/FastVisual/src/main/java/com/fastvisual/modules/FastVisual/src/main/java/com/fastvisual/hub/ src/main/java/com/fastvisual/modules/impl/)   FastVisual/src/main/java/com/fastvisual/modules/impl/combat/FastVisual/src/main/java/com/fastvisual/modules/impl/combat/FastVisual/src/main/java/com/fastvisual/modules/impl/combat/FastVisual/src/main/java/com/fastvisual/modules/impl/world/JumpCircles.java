package com.fastvisual.modules.impl.world;

import com.fastvisual.modules.Category;
import com.fastvisual.modules.VisualModule;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCircles extends VisualModule {
    private static final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCircles() {
        super("JumpCircles", "Круги при прыжке", Category.WORLD);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (wasOnGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0) {
            circles.add(new Circle(mc.player.getPos(), System.currentTimeMillis()));
        }
        wasOnGround = mc.player.isOnGround();
    }

    @Override
    public void onRender3D(MatrixStack matrices, float tickDelta, Vec3d cameraPos) {
        if (!isEnabled() || circles.isEmpty()) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Iterator<Circle> it = circles.iterator();

        while (it.hasNext()) {
            Circle c = it.next();
            long age = System.currentTimeMillis() - c.createdAt;
            if (age > 850) { it.remove(); continue; }

            float progress = age / 850f;
            float radius = 0.2f + progress * 1.15f;
            float alpha = 1.0f - progress;

            matrices.push();
            matrices.translate(c.pos.x - cameraPos.x, c.pos.y - cameraPos.y + 0.02, c.pos.z - cameraPos.z);
            Matrix4f matrix = matrices.peek().getPositionMatrix();

            buffer.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
            for (int i = 0; i <= 36; i++) {
                double angle = Math.toRadians(i * 10);
                buffer.vertex(matrix, (float) (Math.cos(angle) * radius), 0, (float) (Math.sin(angle) * radius))
                      .color(0.25f, 0.55f, 1.0f, alpha).next();
            }
            tessellator.draw();
            matrices.pop();
        }
        RenderSystem.disableBlend();
    }

    private record Circle(Vec3d pos, long createdAt) {}
}

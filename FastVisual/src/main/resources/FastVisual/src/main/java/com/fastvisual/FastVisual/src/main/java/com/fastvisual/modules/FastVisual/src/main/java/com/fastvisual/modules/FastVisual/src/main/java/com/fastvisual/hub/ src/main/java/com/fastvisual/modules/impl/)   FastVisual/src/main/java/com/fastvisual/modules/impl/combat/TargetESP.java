package com.fastvisual.modules.impl.combat;

import com.fastvisual.modules.Category;
import com.fastvisual.modules.VisualModule;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class TargetESP extends VisualModule {
    public static LivingEntity currentTarget;
    public static long lastHitTime;

    public TargetESP() {
        super("TargetESP", "Кольцо вокруг цели", Category.COMBAT);
    }

    @Override
    public void onRender3D(MatrixStack matrices, float tickDelta, Vec3d cameraPos) {
        if (!isEnabled() || currentTarget == null || !currentTarget.isAlive()) return;
        if (System.currentTimeMillis() - lastHitTime > 3000) return;

        double x = currentTarget.prevX + (currentTarget.getX() - currentTarget.prevX) * tickDelta - cameraPos.x;
        double y = currentTarget.prevY + (currentTarget.getY() - currentTarget.prevY) * tickDelta - cameraPos.y;
        double z = currentTarget.prevZ + (currentTarget.getZ() - currentTarget.prevZ) * tickDelta - cameraPos.z;
        double heightOffset = (Math.sin(System.currentTimeMillis() / 300.0) + 1.0) * 0.5 * currentTarget.getHeight();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        matrices.push();
        matrices.translate(x, y + heightOffset, z);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        float radius = 0.65f;
        for (int i = 0; i <= 36; i++) {
            double angle = Math.toRadians(i * 10);
            buffer.vertex(matrix, (float) (Math.cos(angle) * radius), 0, (float) (Math.sin(angle) * radius))
                  .color(0.25f, 0.55f, 1.0f, 0.95f).next();
        }
        tessellator.draw();
        matrices.pop();
        RenderSystem.disableBlend();
    }
}

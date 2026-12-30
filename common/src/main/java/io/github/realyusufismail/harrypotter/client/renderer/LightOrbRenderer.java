package io.github.realyusufismail.harrypotter.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.realyusufismail.harrypotter.light.LightStyle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

public class LightOrbRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/particle/flash.png");

    private final int colour;
    private final float size;

    public LightOrbRenderer(EntityRendererProvider.Context context, LightStyle style, float size) {
        super(context);
        this.colour = style.colour();
        this.size = size;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        poseStack.pushPose();
        poseStack.translate(0, entity.getBbHeight() / 2, 0);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        orb(consumer, poseStack.last().pose(), size, colour, 160);
        orb(consumer, poseStack.last().pose(), size * 0.45f, 0xFFFFFF, 255);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void orb(VertexConsumer consumer, Matrix4f pose, float size, int colour, int alpha) {
        float half = size / 2;
        vertex(consumer, pose, -half, -half, 0, 1, colour, alpha);
        vertex(consumer, pose, half, -half, 1, 1, colour, alpha);
        vertex(consumer, pose, half, half, 1, 0, colour, alpha);
        vertex(consumer, pose, -half, half, 0, 0, colour, alpha);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, float x, float y, float u, float v,
                               int colour, int alpha) {
        consumer.addVertex(pose, x, y, 0)
                .setColor(colour >> 16 & 0xFF, colour >> 8 & 0xFF, colour & 0xFF, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }
}

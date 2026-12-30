package io.github.realyusufismail.harrypotter.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.entities.Tom;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TomRenderer extends MobRenderer<Tom, VillagerModel<Tom>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "textures/entity/tom.png");

    public TomRenderer(EntityRendererProvider.Context context) {
        super(context, new StoopedModel(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(Tom entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(Tom entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    private static class StoopedModel extends VillagerModel<Tom> {
        StoopedModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Tom entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                              float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
            getHead().y = 1.5F;
            getHead().z = -1.0F;
            getHead().xRot += 0.2F;
            getHead().zRot = 0.1F;
        }
    }
}

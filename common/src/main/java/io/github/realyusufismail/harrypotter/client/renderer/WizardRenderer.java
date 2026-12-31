package io.github.realyusufismail.harrypotter.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.client.model.WizardModel;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.stream.IntStream;

public class WizardRenderer extends MobRenderer<Wizard, WizardModel> {
    private static final ResourceLocation[] LOOKS = IntStream.range(0, Wizard.LOOKS)
            .mapToObj(look -> ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID,
                    "textures/entity/wizard/" + look + ".png"))
            .toArray(ResourceLocation[]::new);

    public WizardRenderer(EntityRendererProvider.Context context) {
        super(context, new WizardModel(WizardModel.createLayer().bakeRoot()), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(Wizard entity) {
        return LOOKS[Math.floorMod(entity.getLook(), LOOKS.length)];
    }

    @Override
    protected void scale(Wizard entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }
}

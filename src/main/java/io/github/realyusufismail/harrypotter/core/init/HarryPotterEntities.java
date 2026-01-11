package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom entities for the Harry Potter mod.
 */
public class HarryPotterEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, HarryPotterMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<AvadaKedavraEntity>> AVADA_KEDAVRA =
            ENTITY_TYPES.register("avada_kedavra",
                    () -> EntityType.Builder.<AvadaKedavraEntity>of(AvadaKedavraEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("avada_kedavra"));
}


package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Registers custom entities for the Harry Potter mod.
 */
public class HarryPotterEntities {
    public static final RegistrationProvider<EntityType<?>> ENTITY_TYPES =
            RegistrationProvider.get(Registries.ENTITY_TYPE, HarryPotterMod.MODID);

    public static final RegistryObject<EntityType<AvadaKedavraEntity>> AVADA_KEDAVRA =
            ENTITY_TYPES.register("avada_kedavra",
                    () -> EntityType.Builder.<AvadaKedavraEntity>of(AvadaKedavraEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("avada_kedavra"));

    public static void init() {
    }
}

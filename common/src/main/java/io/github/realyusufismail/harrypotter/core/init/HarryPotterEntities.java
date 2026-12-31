package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.entities.LumosMaximaEntity;
import io.github.realyusufismail.harrypotter.entities.Tom;
import io.github.realyusufismail.harrypotter.entities.Wizard;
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

    public static final RegistryObject<EntityType<LumosMaximaEntity>> LUMOS_MAXIMA =
            ENTITY_TYPES.register("lumos_maxima",
                    () -> EntityType.Builder.<LumosMaximaEntity>of(LumosMaximaEntity::new, MobCategory.MISC)
                            .sized(0.25f, 0.25f)
                            .fireImmune()
                            .noSave()
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .build("lumos_maxima"));

    public static final RegistryObject<EntityType<Tom>> TOM =
            ENTITY_TYPES.register("tom",
                    () -> EntityType.Builder.<Tom>of(Tom::new, MobCategory.MISC)
                            .sized(0.6f, 1.95f)
                            .eyeHeight(1.62f)
                            .clientTrackingRange(10)
                            .build("tom"));

    public static final RegistryObject<EntityType<Wizard>> WIZARD =
            ENTITY_TYPES.register("wizard",
                    () -> EntityType.Builder.<Wizard>of(Wizard::new, MobCategory.MISC)
                            .sized(0.6f, 1.95f)
                            .eyeHeight(1.62f)
                            .clientTrackingRange(10)
                            .build("wizard"));

    public static void init() {
    }
}

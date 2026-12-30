package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;

import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Blocks;

/**
 * Registers custom villager professions and POI types.
 */
public class HarryPotterVillagers {
    public static final RegistrationProvider<PoiType> POI_TYPES =
            RegistrationProvider.get(Registries.POINT_OF_INTEREST_TYPE, HarryPotterMod.MODID);

    public static final RegistrationProvider<VillagerProfession> VILLAGER_PROFESSIONS =
            RegistrationProvider.get(Registries.VILLAGER_PROFESSION, HarryPotterMod.MODID);

    // POI Type for the Wandmaker workstation (using enchanting table)
    public static final RegistryObject<PoiType> WANDMAKER_POI = POI_TYPES.register("wandmaker",
            () -> new PoiType(
                    ImmutableSet.copyOf(Blocks.ENCHANTING_TABLE.getStateDefinition().getPossibleStates()),
                    1,
                    1
            )
    );

    // Wandmaker Villager Profession
    public static final RegistryObject<VillagerProfession> WANDMAKER =
            VILLAGER_PROFESSIONS.register("wandmaker",
                    () -> new VillagerProfession(
                            "wandmaker",
                            holder -> holder.value() == WANDMAKER_POI.get(),
                            holder -> holder.value() == WANDMAKER_POI.get(),
                            ImmutableSet.of(),
                            ImmutableSet.of(),
                            SoundEvents.VILLAGER_WORK_LIBRARIAN
                    )
            );

    public static void init() {
    }
}

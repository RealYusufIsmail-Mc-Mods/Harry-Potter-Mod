package io.github.realyusufismail.harrypotter.core.init;

import com.google.common.collect.ImmutableSet;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom villager professions and POI types.
 */
public class HarryPotterVillagers {
    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, HarryPotterMod.MODID);

    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, HarryPotterMod.MODID);

    // POI Type for the Wandmaker workstation (using enchanting table)
    public static final DeferredHolder<PoiType, PoiType> WANDMAKER_POI = POI_TYPES.register("wandmaker",
            () -> new PoiType(
                    ImmutableSet.copyOf(Blocks.ENCHANTING_TABLE.getStateDefinition().getPossibleStates()),
                    1,
                    1
            )
    );

    // Wandmaker Villager Profession
    public static final DeferredHolder<VillagerProfession, VillagerProfession> WANDMAKER =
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
}


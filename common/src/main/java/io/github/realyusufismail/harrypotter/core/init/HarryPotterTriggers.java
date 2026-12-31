package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.advancements.NamedTrigger;
import io.github.realyusufismail.harrypotter.advancements.SpellsKnownTrigger;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;

public class HarryPotterTriggers {
    public static final RegistrationProvider<CriterionTrigger<?>> TRIGGERS =
            RegistrationProvider.get(Registries.TRIGGER_TYPE, HarryPotterMod.MODID);

    public static final RegistryObject<NamedTrigger> SPELL_CAST = TRIGGERS.register("spell_cast", NamedTrigger::new);
    public static final RegistryObject<SpellsKnownTrigger> SPELLS_KNOWN =
            TRIGGERS.register("spells_known", SpellsKnownTrigger::new);
    public static final RegistryObject<NamedTrigger> MOMENT = TRIGGERS.register("moment", NamedTrigger::new);

    public static void init() {
    }
}

package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * Registers custom sounds for the Harry Potter mod.
 *
 * To add custom sounds (MP3/OGG):
 * 1. Convert MP3 to OGG format (Minecraft only supports OGG)
 * 2. Place in: src/main/resources/assets/harrypottermod/sounds/
 * 3. Create sounds.json in: src/main/resources/assets/harrypottermod/
 * 4. Register sound events here
 */
public class HarryPotterSounds {
    public static final RegistrationProvider<SoundEvent> SOUND_EVENTS =
            RegistrationProvider.get(Registries.SOUND_EVENT, HarryPotterMod.MODID);

    // Avada Kedavra Spell Sounds
    public static final RegistryObject<SoundEvent> AVADA_KEDAVRA_CAST =
            registerSound("avada_kedavra_cast");

    public static final RegistryObject<SoundEvent> AVADA_KEDAVRA_HIT =
            registerSound("avada_kedavra_hit");

    // Lumos Spell Sounds
    public static final RegistryObject<SoundEvent> LUMOS_CAST =
            registerSound("lumos_cast");

    // Nox Spell Sounds
    public static final RegistryObject<SoundEvent> NOX_CAST =
            registerSound("nox_cast");

    // Accio Spell Sounds
    public static final RegistryObject<SoundEvent> ACCIO_CAST =
            registerSound("accio_cast");

    // Stupefy Spell Sounds
    public static final RegistryObject<SoundEvent> STUPEFY_CAST =
            registerSound("stupefy_cast");

    // Expelliarmus Spell Sounds
    public static final RegistryObject<SoundEvent> EXPELLIARMUS_CAST =
            registerSound("expelliarmus_cast");

    // Protego Spell Sounds
    public static final RegistryObject<SoundEvent> PROTEGO_CAST =
            registerSound("protego_cast");

    // Wingardium Leviosa Spell Sounds
    public static final RegistryObject<SoundEvent> WINGARDIUM_LEVIOSA_CAST =
            registerSound("wingardium_leviosa_cast");

    // Lumos Maxima and Lumos Solem Spell Sounds
    public static final RegistryObject<SoundEvent> LUMOS_MAXIMA_CAST =
            registerSound("lumos_maxima_cast");

    public static final RegistryObject<SoundEvent> LUMOS_SOLEM_CAST =
            registerSound("lumos_solem_cast");

    // General Spell Sounds
    public static final RegistryObject<SoundEvent> WAND_WHOOSH =
            registerSound("wand_whoosh");

    public static final RegistryObject<SoundEvent> SPELL_IMPACT =
            registerSound("spell_impact");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(location));
    }

    public static void init() {
    }
}

package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, HarryPotterMod.MODID);

    // Avada Kedavra Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> AVADA_KEDAVRA_CAST =
            registerSound("avada_kedavra_cast");

    public static final DeferredHolder<SoundEvent, SoundEvent> AVADA_KEDAVRA_HIT =
            registerSound("avada_kedavra_hit");

    // Lumos Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> LUMOS_CAST =
            registerSound("lumos_cast");

    // Nox Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> NOX_CAST =
            registerSound("nox_cast");

    // Accio Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> ACCIO_CAST =
            registerSound("accio_cast");

    // Stupefy Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> STUPEFY_CAST =
            registerSound("stupefy_cast");

    // Expelliarmus Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPELLIARMUS_CAST =
            registerSound("expelliarmus_cast");

    // Protego Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTEGO_CAST =
            registerSound("protego_cast");

    // Wingardium Leviosa Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> WINGARDIUM_LEVIOSA_CAST =
            registerSound("wingardium_leviosa_cast");

    // General Spell Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> WAND_WHOOSH =
            registerSound("wand_whoosh");

    public static final DeferredHolder<SoundEvent, SoundEvent> SPELL_IMPACT =
            registerSound("spell_impact");

    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(location));
    }
}


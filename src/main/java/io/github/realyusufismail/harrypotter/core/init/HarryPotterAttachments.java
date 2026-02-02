package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.KarmaCapability;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellCapability;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsCapability;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Registers data attachments for player capabilities.
 */
public class HarryPotterAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HarryPotterMod.MODID);

    public static final Supplier<AttachmentType<ManaCapability>> MANA = ATTACHMENT_TYPES.register(
            "mana",
            () -> AttachmentType.serializable(ManaCapability::new).build()
    );

    public static final Supplier<AttachmentType<SpellKnowledgeCapability>> SPELL_KNOWLEDGE = ATTACHMENT_TYPES.register(
            "spell_knowledge",
            () -> AttachmentType.serializable(SpellKnowledgeCapability::new).build()
    );

    public static final Supplier<AttachmentType<SelectedSpellCapability>> SELECTED_SPELL = ATTACHMENT_TYPES.register(
            "selected_spell",
            () -> AttachmentType.serializable(SelectedSpellCapability::new).build()
    );

    public static final Supplier<AttachmentType<KarmaCapability>> KARMA = ATTACHMENT_TYPES.register(
            "karma",
            () -> AttachmentType.serializable(KarmaCapability::new).build()
    );

    public static final Supplier<AttachmentType<WizardStatsCapability>> WIZARD_STATS = ATTACHMENT_TYPES.register(
            "wizard_stats",
            () -> AttachmentType.serializable(WizardStatsCapability::new).build()
    );
}

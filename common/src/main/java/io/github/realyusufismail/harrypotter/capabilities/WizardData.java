package io.github.realyusufismail.harrypotter.capabilities;

import io.github.realyusufismail.harrypotter.alley.WayBack;
import io.github.realyusufismail.harrypotter.network.WizardSync;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class WizardData {
    private static final String TAG = "harrypottermod";
    private static final String FIRST_JOIN_TAG = "harrypottermod:first_join";
    private static final String HANDBOOK_RECEIVED_TAG = "harrypottermod:received_handbook";
    private static final String WAY_BACK_TAG = "way_back";
    private static final String STREET_VERSION_TAG = "street_version";
    private static final String LEGACY_ATTACHMENTS_TAG = "neoforge:attachments";
    private static final String LEGACY_PERSISTENT_TAG = "NeoForgeData";

    private final ManaCapability mana = new ManaCapability();
    private final KarmaCapability karma = new KarmaCapability();
    private final SpellKnowledgeCapability spellKnowledge = new SpellKnowledgeCapability();
    private final SelectedSpellCapability selectedSpell = new SelectedSpellCapability();
    private final WizardStatsCapability stats = new WizardStatsCapability();
    private final WizardSync sync = new WizardSync();
    private boolean firstJoinDone;
    private boolean handbookReceived;
    private WayBack wayBack;
    private int streetVersion = 1;
    private boolean backInOldStreet;

    public static WizardData get(Player player) {
        return ((WizardDataHolder) player).harrypottermod$getWizardData();
    }

    public ManaCapability getMana() {
        return mana;
    }

    public KarmaCapability getKarma() {
        return karma;
    }

    public SpellKnowledgeCapability getSpellKnowledge() {
        return spellKnowledge;
    }

    public SelectedSpellCapability getSelectedSpell() {
        return selectedSpell;
    }

    public WizardStatsCapability getStats() {
        return stats;
    }

    public WizardSync getSync() {
        return sync;
    }

    public boolean isFirstJoinDone() {
        return firstJoinDone;
    }

    public void setFirstJoinDone(boolean firstJoinDone) {
        this.firstJoinDone = firstJoinDone;
    }

    public boolean isHandbookReceived() {
        return handbookReceived;
    }

    public void setHandbookReceived(boolean handbookReceived) {
        this.handbookReceived = handbookReceived;
    }

    public WayBack getWayBack() {
        return wayBack;
    }

    public void setWayBack(WayBack wayBack) {
        this.wayBack = wayBack;
    }

    public int getStreetVersion() {
        return streetVersion;
    }

    public void setStreetVersion(int streetVersion) {
        this.streetVersion = streetVersion;
    }

    public boolean isBackInOldStreet() {
        return backInOldStreet;
    }

    public void setBackInOldStreet(boolean backInOldStreet) {
        this.backInOldStreet = backInOldStreet;
    }

    public void saveToPlayerTag(CompoundTag playerTag, HolderLookup.Provider provider) {
        playerTag.put(TAG, save(provider));
    }

    public void loadFromPlayerTag(CompoundTag playerTag, HolderLookup.Provider provider) {
        if (playerTag.contains(TAG)) {
            load(playerTag.getCompound(TAG), provider);
        } else {
            loadLegacyNeoForge(playerTag, provider);
        }
    }

    public void copyFrom(WizardData other, boolean keepEverything, HolderLookup.Provider provider) {
        load(other.save(provider), provider);
        if (!keepEverything) {
            stats.endDuel();
            mana.setMana(mana.getMaxMana());
            mana.setLumosActive(false);
        }
    }

    private CompoundTag save(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put("mana", mana.serializeNBT(provider));
        tag.put("karma", karma.serializeNBT(provider));
        tag.put("spell_knowledge", spellKnowledge.serializeNBT(provider));
        tag.put("selected_spell", selectedSpell.serializeNBT(provider));
        tag.put("wizard_stats", stats.serializeNBT(provider));
        tag.putBoolean("first_join", firstJoinDone);
        tag.putBoolean("received_handbook", handbookReceived);
        tag.putInt(STREET_VERSION_TAG, streetVersion);
        if (wayBack != null) {
            tag.put(WAY_BACK_TAG, wayBack.save());
        }
        return tag;
    }

    private void load(CompoundTag tag, HolderLookup.Provider provider) {
        loadCapabilities(tag, "", provider);
        firstJoinDone = tag.getBoolean("first_join");
        handbookReceived = tag.getBoolean("received_handbook");
        wayBack = tag.contains(WAY_BACK_TAG) ? WayBack.load(tag.getCompound(WAY_BACK_TAG)) : null;
        streetVersion = tag.contains(STREET_VERSION_TAG) ? tag.getInt(STREET_VERSION_TAG) : 1;
    }

    private void loadLegacyNeoForge(CompoundTag playerTag, HolderLookup.Provider provider) {
        loadCapabilities(playerTag.getCompound(LEGACY_ATTACHMENTS_TAG), "harrypottermod:", provider);
        CompoundTag persistent = playerTag.getCompound(LEGACY_PERSISTENT_TAG);
        firstJoinDone = persistent.getBoolean(FIRST_JOIN_TAG);
        handbookReceived = persistent.getBoolean(HANDBOOK_RECEIVED_TAG);
    }

    private void loadCapabilities(CompoundTag tag, String prefix, HolderLookup.Provider provider) {
        if (tag.contains(prefix + "mana")) {
            mana.deserializeNBT(provider, tag.getCompound(prefix + "mana"));
        }
        if (tag.contains(prefix + "karma")) {
            karma.deserializeNBT(provider, tag.getCompound(prefix + "karma"));
        }
        if (tag.contains(prefix + "spell_knowledge")) {
            spellKnowledge.deserializeNBT(provider, tag.getCompound(prefix + "spell_knowledge"));
        }
        if (tag.contains(prefix + "selected_spell")) {
            selectedSpell.deserializeNBT(provider, tag.getCompound(prefix + "selected_spell"));
        }
        if (tag.contains(prefix + "wizard_stats")) {
            stats.deserializeNBT(provider, tag.getCompound(prefix + "wizard_stats"));
        }
    }
}

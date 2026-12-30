package io.github.realyusufismail.harrypotter.gametest;

import net.minecraft.world.item.TooltipFlag;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.Component;
import io.github.realyusufismail.harrypotter.items.HandbookPages;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterCreativeTabsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterStructures;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.events.PlayerLogoutHandler;
import io.github.realyusufismail.harrypotter.events.PlayerTickHandler;
import io.github.realyusufismail.harrypotter.events.VillagerInteractionHandler;
import io.github.realyusufismail.harrypotter.network.SelectSpellPacket;
import io.github.realyusufismail.harrypotter.network.SpellCastPacket;
import io.github.realyusufismail.harrypotter.network.SyncManaPacket;
import io.github.realyusufismail.harrypotter.network.SyncSelectedSpellPacket;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import io.github.realyusufismail.harrypotter.network.WizardSync;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellCooldowns;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import io.github.realyusufismail.harrypotter.commands.DiagonAlleyCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GameTestChecks {
    private GameTestChecks() {
    }

    public static void registeredContent(GameTestHelper helper) {
        assertRegistered(helper, BuiltInRegistries.ITEM, HarryPotterItemsInit.ITEMS, 27);
        assertRegistered(helper, BuiltInRegistries.ENTITY_TYPE, HarryPotterEntities.ENTITY_TYPES, 1);
        assertRegistered(helper, BuiltInRegistries.SOUND_EVENT, HarryPotterSounds.SOUND_EVENTS, 11);
        assertRegistered(helper, BuiltInRegistries.CREATIVE_MODE_TAB, HarryPotterCreativeTabsInit.CREATIVE_MODE_TABS, 1);
        assertRegistered(helper, BuiltInRegistries.VILLAGER_PROFESSION, HarryPotterVillagers.VILLAGER_PROFESSIONS, 1);
        assertRegistered(helper, BuiltInRegistries.POINT_OF_INTEREST_TYPE, HarryPotterVillagers.POI_TYPES, 1);
        assertRegistered(helper, BuiltInRegistries.STRUCTURE_TYPE, HarryPotterStructures.STRUCTURE_TYPES, 1);
        assertRegistered(helper, BuiltInRegistries.STRUCTURE_PIECE, HarryPotterStructurePieces.STRUCTURE_PIECE_TYPES, 1);
        helper.assertTrue(PoiTypes.forState(Blocks.ENCHANTING_TABLE.defaultBlockState())
                        .filter(holder -> holder.value() == HarryPotterVillagers.WANDMAKER_POI.get())
                        .isPresent(),
                "Enchanting table is not the wandmaker job site");
    }

    public static void knownSpellCostsMana(GameTestHelper helper, ServerPlayer player) {
        WizardData data = holdWand(helper, player);
        data.getSpellKnowledge().learnSpell("protego");
        data.getSelectedSpell().setSelectedSpell("protego");
        int before = data.getMana().getMana();

        useWand(helper, player);

        helper.assertTrue(data.getMana().getMana() < before, "Casting a known spell did not cost mana");
    }

    public static void unknownSpellDoesNotCast(GameTestHelper helper, ServerPlayer player) {
        WizardData data = holdWand(helper, player);
        data.getSelectedSpell().setSelectedSpell("protego");
        int before = data.getMana().getMana();

        InteractionResult result = useWand(helper, player);

        helper.assertTrue(result == InteractionResult.FAIL, "An unknown spell was cast");
        helper.assertValueEqual(data.getMana().getMana(), before, "mana after an unknown spell");
    }

    public static void playerDataSurvivesSaveAndLoad(GameTestHelper helper, ServerPlayer saved, ServerPlayer loaded) {
        fill(saved);

        loaded.load(saved.saveWithoutId(new CompoundTag()));

        assertCommonData(helper, loaded);
        assertManaKept(helper, loaded);
    }

    public static void legacyNeoForgeDataLoads(GameTestHelper helper, ServerPlayer saved, ServerPlayer loaded) {
        CompoundTag tag = saved.saveWithoutId(new CompoundTag());
        tag.remove("harrypottermod");
        tag.put("neoforge:attachments", legacyAttachments());
        CompoundTag persistent = new CompoundTag();
        persistent.putBoolean("harrypottermod:first_join", true);
        persistent.putBoolean("harrypottermod:received_handbook", true);
        tag.put("NeoForgeData", persistent);

        loaded.load(tag);

        assertCommonData(helper, loaded);
        assertManaKept(helper, loaded);
    }

    public static void playerDataAfterDeath(GameTestHelper helper, ServerPlayer original, ServerPlayer respawned) {
        fill(original);

        respawned.restoreFrom(original, false);

        assertCommonData(helper, respawned);
        WizardData data = WizardData.get(respawned);
        helper.assertValueEqual(data.getMana().getMaxMana(), 150, "max mana after death");
        helper.assertValueEqual(data.getMana().getMana(), 150, "mana after death");
        helper.assertFalse(data.getMana().hasLumosActive(), "Lumos stayed on after death");
    }

    public static void playerDataKeptWithoutDeath(GameTestHelper helper, ServerPlayer original, ServerPlayer returned) {
        fill(original);

        returned.restoreFrom(original, true);

        assertCommonData(helper, returned);
        assertManaKept(helper, returned);
    }

    public static void selectSpellPacketChecksTheId(GameTestHelper helper, ServerPlayer player) {
        WizardData data = WizardData.get(player);
        data.getSpellKnowledge().learnSpell("nox");

        SelectSpellPacket.handle(new SelectSpellPacket("nox"), player);
        helper.assertValueEqual(data.getSelectedSpell().getSelectedSpell(), "nox", "selected known spell");

        SelectSpellPacket.handle(new SelectSpellPacket("not_a_spell"), player);
        helper.assertValueEqual(data.getSelectedSpell().getSelectedSpell(), "nox", "selection after an unknown id");

        SelectSpellPacket.handle(new SelectSpellPacket("accio"), player);
        helper.assertValueEqual(data.getSelectedSpell().getSelectedSpell(), "nox", "selection after an unlearned spell");
    }

    public static void loginGivesStarterKitOnce(GameTestHelper helper, ServerPlayer player) {
        PlayerJoinHandler.onPlayerLogin(player);
        PlayerJoinHandler.onPlayerLogin(player);

        helper.assertValueEqual(count(player, HarryPotterItemsInit.BASIC_WAND.get()), 1, "starter wands");
        helper.assertValueEqual(count(player, HarryPotterItemsInit.WIZARDS_HANDBOOK.get()), 1, "handbooks");
        helper.assertTrue(WizardData.get(player).getSpellKnowledge().knowsSpell("lumos"), "Lumos was not learned");
    }

    public static void wandmakerTrades(GameTestHelper helper, ServerPlayer player) {
        Int2ObjectMap<VillagerTrades.ItemListing[]> trades =
                VillagerTrades.TRADES.get(HarryPotterVillagers.WANDMAKER.get());
        helper.assertTrue(trades != null, "The wandmaker has no trades");
        int[] expected = {4, 5, 6, 5, 4};
        for (int level = 1; level <= 5; level++) {
            VillagerTrades.ItemListing[] listings = trades.get(level);
            helper.assertTrue(listings != null, "No wandmaker trades at level " + level);
            helper.assertValueEqual(listings.length, expected[level - 1], "trades at level " + level);
            for (VillagerTrades.ItemListing listing : listings) {
                helper.assertFalse(listing.getOffer(player, player.getRandom()).getResult().isEmpty(),
                        "Empty trade at level " + level);
            }
        }
    }

    public static void commandsRegistered(GameTestHelper helper) {
        var root = helper.getLevel().getServer().getCommands().getDispatcher().getRoot();
        for (String name : List.of("diagonalley", "duel", "handbook", "karma", "mana", "spell", "wizardstats")) {
            helper.assertTrue(root.getChild(name) != null, "command not registered: " + name);
        }
    }

    public static void spellsHaveLangKeys(GameTestHelper helper) {
        JsonObject lang = readLang();
        helper.assertFalse(SpellRegistry.getAllSpells().isEmpty(), "No spells are registered");
        for (String spell : SpellRegistry.getAllSpells().keySet()) {
            String key = "spell." + HarryPotterMod.MODID + "." + spell;
            helper.assertTrue(lang.has(key), "Missing lang key " + key);
            helper.assertTrue(lang.has(key + ".desc"), "Missing lang key " + key + ".desc");
        }
    }

    public static void villageTagLoads(GameTestHelper helper) {
        var villages = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE)
                .getTag(StructureTags.VILLAGE);
        helper.assertTrue(villages.isPresent(), "The village tag did not load");
        for (var village : List.of(BuiltinStructures.VILLAGE_PLAINS, BuiltinStructures.VILLAGE_DESERT,
                BuiltinStructures.VILLAGE_SAVANNA, BuiltinStructures.VILLAGE_SNOWY, BuiltinStructures.VILLAGE_TAIGA)) {
            helper.assertTrue(villages.get().stream().anyMatch(holder -> holder.is(village)),
                    village.location() + " is not in the village tag");
        }
    }

    public static void spellCommandNeedsOperator(GameTestHelper helper, ServerPlayer player) {
        var spell = helper.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("spell");
        CommandSourceStack everyone = player.createCommandSourceStack().withPermission(0);
        CommandSourceStack operator = player.createCommandSourceStack().withPermission(2);
        for (String name : List.of("learn", "forget", "clear", "give")) {
            helper.assertFalse(spell.getChild(name).canUse(everyone), "Anyone can use /spell " + name);
            helper.assertTrue(spell.getChild(name).canUse(operator), "Operators can't use /spell " + name);
        }
        helper.assertTrue(spell.canUse(everyone) && spell.getChild("list").canUse(everyone),
                "/spell list is not open to everyone");
    }

    public static void clearedSpellsStayCleared(GameTestHelper helper, ServerPlayer player, ServerPlayer rejoined) {
        SpellKnowledgeCapability spells = WizardData.get(player).getSpellKnowledge();
        spells.learnSpell("lumos");
        spells.learnSpell("accio");

        SpellKnowledgeHelper.clearAllSpells(player);
        helper.assertTrue(spells.getKnownSpells().isEmpty(), "Spells are still known after clearing");

        rejoined.load(player.saveWithoutId(new CompoundTag()));
        helper.assertTrue(WizardData.get(rejoined).getSpellKnowledge().getKnownSpells().isEmpty(),
                "Cleared spells came back after rejoining");
    }

    public static void wandmakerTalksToEachPlayer(GameTestHelper helper, ServerPlayer first, ServerPlayer second) {
        Villager wandmaker = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 2, 1));
        wandmaker.setVillagerData(wandmaker.getVillagerData().setProfession(HarryPotterVillagers.WANDMAKER.get()));

        helper.assertTrue(talk(helper, first, wandmaker), "The wandmaker ignored the first player");
        helper.assertTrue(talk(helper, second, wandmaker), "The wandmaker ignored the second player");
        helper.assertFalse(talk(helper, first, wandmaker), "The wandmaker repeated themselves straight away");

        PlayerLogoutHandler.onPlayerLogout(first);
        helper.assertTrue(talk(helper, first, wandmaker), "The timer was kept after the player left");
        PlayerLogoutHandler.onPlayerLogout(first);
        PlayerLogoutHandler.onPlayerLogout(second);
    }

    public static void everySpellCostsItsMana(GameTestHelper helper, ServerPlayer player) {
        for (Spell spell : SpellRegistry.getAllSpells().values()) {
            WizardData data = aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), spell.getName());
            player.setHealth(10);
            player.getMainHandItem().setDamageValue(50);
            Husk target = spawnTarget(helper);
            ItemEntity item = dropItem(helper);
            boolean needsGate = spell.getName().equals("alohomora");
            if (needsGate) {
                helper.setBlock(new BlockPos(4, 3, 2), Blocks.OAK_FENCE_GATE);
            }

            useWand(helper, player);

            helper.assertValueEqual(data.getMana().getMana(), 100 - spell.getManaCost(),
                    "mana after casting " + spell.getName());
            clearArea(helper, target, item);
            LumosSpell.removeLumos(player, helper.getLevel());
        }
    }

    public static void failedCastCostsNothing(GameTestHelper helper, ServerPlayer player) {
        WizardData data = aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "stupefy");
        player.setXRot(-90);

        InteractionResult result = useWand(helper, player);

        helper.assertTrue(result == InteractionResult.FAIL, "A cast without a target counted as a success");
        helper.assertValueEqual(data.getMana().getMana(), 100, "mana after a failed cast");
        helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 0, "wand damage after a failed cast");

        player.setXRot(0);
        Husk target = spawnTarget(helper);
        useWand(helper, player);
        helper.assertTrue(target.getHealth() < target.getMaxHealth(), "A failed cast started the cooldown");
        clearArea(helper, target);
    }

    public static void spellsHaveTheirOwnCooldown(GameTestHelper helper, ServerPlayer player) {
        WizardData data = aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "protego");
        data.getSpellKnowledge().learnSpell("aparecium");

        useWand(helper, player);
        helper.assertValueEqual(data.getMana().getMana(), 80, "mana after Protego");
        InteractionResult repeated = useWand(helper, player);
        helper.assertTrue(repeated == InteractionResult.FAIL, "Protego was cast again before its cooldown ended");
        helper.assertValueEqual(data.getMana().getMana(), 80, "mana after repeating Protego");

        data.getSelectedSpell().setSelectedSpell("aparecium");
        useWand(helper, player);
        helper.assertValueEqual(data.getMana().getMana(), 65, "mana after Aparecium");

        Spell protego = SpellRegistry.getSpell("protego").orElseThrow();
        long now = helper.getLevel().getGameTime();
        helper.assertFalse(SpellCooldowns.isReady(player.getUUID(), protego, now + protego.getCooldownTicks() - 1),
                "The cooldown ended early");
        helper.assertTrue(SpellCooldowns.isReady(player.getUUID(), protego, now + protego.getCooldownTicks()),
                "The cooldown did not end");

        PlayerLogoutHandler.onPlayerLogout(player);
        data.getSelectedSpell().setSelectedSpell("protego");
        useWand(helper, player);
        helper.assertValueEqual(data.getMana().getMana(), 45, "mana after leaving and casting Protego");
    }

    public static void wallsBlockSpells(GameTestHelper helper, ServerPlayer player) {
        for (String spell : List.of("accio", "expelliarmus", "incendio", "obliviate", "petrificus_totalus",
                "reducto", "sectumsempra", "stupefy", "wingardium_leviosa")) {
            for (boolean wall : new boolean[]{true, false}) {
                aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), spell);
                Husk target = spawnTarget(helper);
                ItemEntity item = dropItem(helper);
                if (wall) {
                    BlockPos.betweenClosed(0, 1, 3, 7, 7, 3)
                            .forEach(pos -> helper.setBlock(pos.immutable(), Blocks.STONE));
                }

                useWand(helper, player);

                boolean hit = spell.equals("accio")
                        ? item.getDeltaMovement().lengthSqr() > 0
                        : target.getHealth() < target.getMaxHealth() || !target.getActiveEffects().isEmpty()
                        || target.getMainHandItem().isEmpty();
                helper.assertTrue(hit != wall, spell + (wall ? " went through a wall" : " missed in the open"));
                clearArea(helper, target, item);
            }
        }
    }

    public static void wandPowerChangesSpells(GameTestHelper helper, ServerPlayer player) {
        Item weak = HarryPotterItemsInit.BASIC_WAND.get();
        Item strong = HarryPotterItemsInit.PHOENIX_WAND.get();
        assertStupefy(helper, player, weak, 3, 30);
        assertStupefy(helper, player, strong, 9, 90);
        assertEpiskey(helper, player, weak, 4);
        assertEpiskey(helper, player, strong, 12);
        assertProtego(helper, player, weak, 50);
        assertProtego(helper, player, strong, 150);
    }

    public static void screenDataFollowsTheServer(GameTestHelper helper, ServerPlayer player, ServerPlayer screen) {
        WizardData data = WizardData.get(player);
        data.getMana().setMaxMana(150);
        data.getMana().setMana(40);
        data.getSpellKnowledge().learnSpell("accio");
        data.getSelectedSpell().setSelectedSpell("accio");
        assertSynced(helper, player, screen, 3, "joining");
        assertSynced(helper, player, screen, 0, "nothing changed");
        resend(helper, SpellCastPacket.CODEC, new SpellCastPacket("accio"));

        data.getMana().addMana(5);
        assertSynced(helper, player, screen, 1, "mana went up");
        helper.getLevel().getServer().getCommands().performPrefixedCommand(
                player.createCommandSourceStack().withPermission(2).withSuppressedOutput(), "mana set 70");
        helper.assertValueEqual(data.getMana().getMana(), 70, "mana after /mana set");
        assertSynced(helper, player, screen, 1, "/mana set");
        SpellKnowledgeHelper.learnSpell(player, "nox");
        assertSynced(helper, player, screen, 1, "learning a spell");
        SelectSpellPacket.handle(new SelectSpellPacket("nox"), player);
        assertSynced(helper, player, screen, 1, "selecting a spell");
        SelectSpellPacket.handle(new SelectSpellPacket("not_a_spell"), player);
        assertSynced(helper, player, screen, 1, "a refused selection");
        SpellKnowledgeHelper.clearAllSpells(player);
        assertSynced(helper, player, screen, 1, "clearing spells");

        player.setServerLevel(helper.getLevel().getServer().getLevel(Level.NETHER));
        assertSynced(helper, player, screen, 3, "changing dimension");
        player.setServerLevel(helper.getLevel().getServer().getLevel(Level.END));
        player.setServerLevel(helper.getLevel().getServer().getLevel(Level.NETHER));
        assertSynced(helper, player, screen, 3, "going to a dimension and back");
        player.setServerLevel(helper.getLevel());
    }

    public static void screenDataFollowsARespawn(GameTestHelper helper, ServerPlayer original, ServerPlayer respawned) {
        fill(original);
        assertSynced(helper, original, original, 3, "joining");

        respawned.restoreFrom(original, false);

        List<CustomPacketPayload> sent = new ArrayList<>();
        WizardData.get(respawned).getSync().sendChanges(respawned, sent::add);
        helper.assertTrue(sent.contains(new SyncManaPacket(150, 150)), "Mana was not sent after respawning");
        helper.assertTrue(sent.contains(new SyncSelectedSpellPacket("accio")),
                "The selected spell was not sent after respawning");
        helper.assertTrue(sent.contains(new SyncSpellKnowledgePacket(Set.of("accio"))),
                "Known spells were not sent after respawning");
    }

    public static void playerTickReachesTheMod(GameTestHelper helper, ServerPlayer player, Runnable tick) {
        ManaCapability mana = WizardData.get(player).getMana();
        mana.setMana(50);
        for (int i = 0; i < 20; i++) {
            tick.run();
        }
        helper.assertTrue(mana.getMana() > 50, "Mana did not come back while ticking");
    }

    public static void unsentScreenDataIsRetried(GameTestHelper helper, ServerPlayer player) {
        WizardSync sync = WizardData.get(player).getSync();
        sync.sendChanges(player, payload -> false);
        List<CustomPacketPayload> sent = new ArrayList<>();
        sync.sendChanges(player, sent::add);
        helper.assertValueEqual(sent.size(), 3, "packets after the first try could not be sent");
    }

    public static void beatingTheOpponentEndsTheDuel(GameTestHelper helper) {
        ServerPlayer winner = helper.makeMockServerPlayerInLevel();
        ServerPlayer loser = helper.makeMockServerPlayerInLevel();
        WizardStatsHelper.startDuel(winner, loser);

        loser.die(loser.damageSources().magic());

        assertDuelOver(helper, winner, loser);
        leave(winner);
        leave(loser);
    }

    public static void leavingEndsTheDuel(GameTestHelper helper) {
        ServerPlayer winner = helper.makeMockServerPlayerInLevel();
        ServerPlayer leaver = helper.makeMockServerPlayerInLevel();
        WizardStatsHelper.startDuel(leaver, winner);

        leave(leaver);

        assertDuelOver(helper, winner, leaver);
        CompoundTag saved = helper.getLevel().getServer().getPlayerList().load(leaver).orElseThrow();
        helper.assertValueEqual(saved.getCompound(HarryPotterMod.MODID).getCompound("wizard_stats").getInt("duelsLost"),
                1, "saved duels lost after leaving");
        leave(winner);
    }

    public static void duelSurvivesLeavingTheEnd(GameTestHelper helper, ServerPlayer player, ServerPlayer returned) {
        WizardStatsHelper.startDuel(player, helper.makeMockServerPlayerInLevel());
        ServerPlayer opponent = helper.getLevel().getServer().getPlayerList()
                .getPlayer(WizardStatsHelper.getStats(player).getDuelOpponent());

        returned.restoreFrom(player, true);

        helper.assertTrue(WizardStatsHelper.isInDuel(returned), "Leaving the End dropped one side of the duel");
        leave(opponent);
    }

    public static void spellsAndMagicKillsCount(GameTestHelper helper, ServerPlayer player, ServerPlayer rejoined) {
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "stupefy");
        player.setXRot(-90);
        useWand(helper, player);
        WizardStatsCapability stats = WizardStatsHelper.getStats(player);
        helper.assertValueEqual(stats.getSpellsCast(), 0, "spells cast after a failed cast");

        player.setXRot(0);
        Husk target = spawnTarget(helper);
        target.setHealth(1);
        useWand(helper, player);
        helper.assertValueEqual(stats.getSpellsCast(), 1, "spells cast");
        helper.assertValueEqual(stats.getSpellMastery("stupefy"), 1, "Stupefy uses");
        helper.assertValueEqual(stats.getKillsWithMagic(), 1, "magic kills");
        clearArea(helper, target);

        rejoined.load(player.saveWithoutId(new CompoundTag()));
        WizardStatsCapability loaded = WizardStatsHelper.getStats(rejoined);
        helper.assertValueEqual(loaded.getSpellsCast(), 1, "spells cast after rejoining");
        helper.assertValueEqual(loaded.getKillsWithMagic(), 1, "magic kills after rejoining");
        player.restoreFrom(rejoined, false);
        helper.assertValueEqual(WizardStatsHelper.getStats(player).getKillsWithMagic(), 1, "magic kills after death");
    }

    public static void killingCurseIsARealDeath(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "avada_kedavra");
        Husk target = spawnTarget(helper);
        target.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        target.setDropChance(EquipmentSlot.MAINHAND, 2);
        shootKillingCurse(helper, player);

        helper.assertTrue(target.isDeadOrDying(), "The killing curse did not kill");
        helper.assertValueEqual(WizardStatsHelper.getStats(player).getKillsWithMagic(), 1, "magic kills");
        helper.assertFalse(helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds(),
                item -> item.getItem().is(Items.STICK)).isEmpty(), "The target died without dropping its items");
        clearArea(helper, target);
    }

    public static void deadPlayersCannotStartADuel(GameTestHelper helper) {
        ServerPlayer challenger = helper.makeMockServerPlayerInLevel();
        ServerPlayer challenged = helper.makeMockServerPlayerInLevel();
        challenged.addTag("challenged");
        for (ServerPlayer dead : List.of(challenger, challenged)) {
            runCommand(challenger, "duel @a[tag=challenged,limit=1]");
            dead.setHealth(0);
            runCommand(challenged, "duel accept");
            helper.assertFalse(WizardStatsHelper.isInDuel(challenger) || WizardStatsHelper.isInDuel(challenged),
                    "A duel started with a dead player");
            dead.setHealth(20);
        }

        runCommand(challenger, "duel @a[tag=challenged,limit=1]");
        runCommand(challenged, "duel accept");
        helper.assertTrue(WizardStatsHelper.isInDuel(challenger) && WizardStatsHelper.isInDuel(challenged),
                "The duel did not start");
        leave(challenger);
        leave(challenged);
    }

    public static void lastingSpellDamageCounts(GameTestHelper helper, ServerPlayer player) {
        WizardStatsCapability stats = WizardStatsHelper.getStats(player);
        DamageSources sources = helper.getLevel().damageSources();
        Map<String, DamageSource> spells = Map.of("incendio", sources.onFire(), "sectumsempra", sources.wither());
        int kills = 0;
        for (Map.Entry<String, DamageSource> spell : spells.entrySet()) {
            aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), spell.getKey());
            Husk target = spawnTarget(helper);
            useWand(helper, player);
            helper.assertTrue(target.isAlive() && target.getHealth() < target.getMaxHealth(), spell.getKey() + " missed");
            target.invulnerableTime = 0;
            target.setHealth(1);
            target.hurt(spell.getValue(), 5);
            helper.assertTrue(target.isDeadOrDying(), "The target survived " + spell.getKey());
            PlayerTickHandler.onPlayerTick(player);
            PlayerTickHandler.onPlayerTick(player);
            helper.assertValueEqual(stats.getKillsWithMagic(), ++kills, "magic kills after " + spell.getKey());
            clearArea(helper, target);
        }
    }

    public static void otherDeathsAreNotMagicKills(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "incendio");
        Husk target = spawnTarget(helper);
        useWand(helper, player);
        target.invulnerableTime = 0;
        target.setHealth(1);
        target.hurt(helper.getLevel().damageSources().fall(), 5);
        PlayerTickHandler.onPlayerTick(player);
        helper.assertTrue(target.isDeadOrDying(), "The target survived the fall");
        helper.assertValueEqual(WizardStatsHelper.getStats(player).getKillsWithMagic(), 0, "magic kills after a fall");
        clearArea(helper, target);
    }

    public static void killingCurseSparesArmourStands(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "avada_kedavra");
        ArmorStand stand = helper.spawn(EntityType.ARMOR_STAND, new Vec3(4.5, 2, 5.5));
        shootKillingCurse(helper, player);

        helper.assertTrue(stand.isAlive(), "The killing curse destroyed an armour stand");
        helper.assertValueEqual(WizardStatsHelper.getStats(player).getKillsWithMagic(), 0, "magic kills");
        clearArea(helper, stand);
    }

    public static void dragonCountsAsAMagicKill(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "reducto");
        EnderDragon dragon = helper.spawn(EntityType.ENDER_DRAGON, new Vec3(4.5, 2, 5.5));
        dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        dragon.setHealth(1);
        useWand(helper, player);
        helper.assertValueEqual(WizardStatsHelper.getStats(player).getKillsWithMagic(), 1, "magic kills");
        clearArea(helper, dragon);
    }

    public static void diagonAlleyStaysInItsChunk(GameTestHelper helper) {
        var alley = new DiagonAlleyStructure.DiagonAlleyPiece(new BlockPos(8, 70, 8), RandomSource.create(1));
        BoundingBox bounds = alley.getBoundingBox();
        AlleyBlocks whole = new AlleyBlocks();
        whole.place(helper, alley, bounds, 1);

        AlleyBlocks byChunk = new AlleyBlocks();
        ChunkPos.rangeClosed(new ChunkPos(bounds.minX() >> 4, bounds.minZ() >> 4),
                new ChunkPos(bounds.maxX() >> 4, bounds.maxZ() >> 4)).forEach(chunk -> {
                    BoundingBox box = new BoundingBox(chunk.getMinBlockX(), 0, chunk.getMinBlockZ(),
                            chunk.getMaxBlockX(), 255, chunk.getMaxBlockZ());
                    byChunk.place(helper, alley, box, chunk.toLong());
                });

        helper.assertValueEqual(whole.outside + byChunk.outside, 0, "blocks placed outside the given area");
        helper.assertValueEqual(byChunk.villagers, 1, "villagers in the street");
        helper.assertValueEqual(byChunk.count(Blocks.CHEST), 1L, "chests in the street");
        helper.assertValueEqual(byChunk.count(Blocks.ENCHANTING_TABLE), 1L, "wandmaker job sites in the street");
        helper.assertTrue(byChunk.blocks.equals(whole.blocks), "The street differs when built chunk by chunk");
        helper.assertTrue(byChunk.blocks.keySet().stream().anyMatch(pos -> pos.getZ() == bounds.minZ()
                && byChunk.blocks.get(pos).is(Blocks.LANTERN)), "The entrance arch is missing");
    }

    public static void villagerBecomesWandmaker(GameTestHelper helper) {
        layFloor(helper);
        for (BlockState state : Blocks.ENCHANTING_TABLE.getStateDefinition().getPossibleStates()) {
            helper.assertTrue(PoiTypes.forState(state)
                    .filter(holder -> holder.value() == HarryPotterVillagers.WANDMAKER_POI.get())
                    .isPresent(), state + " is not the wandmaker job site");
        }
        for (BlockPos table : List.of(new BlockPos(3, 2, 2), new BlockPos(1, 2, 2), new BlockPos(2, 2, 3))) {
            helper.setBlock(table, Blocks.ENCHANTING_TABLE);
        }
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(2, 2, 2));

        helper.succeedWhen(() -> {
            helper.assertTrue(villager.getVillagerData().getProfession() == HarryPotterVillagers.WANDMAKER.get(),
                    "The villager did not become a wandmaker");
            helper.assertTrue(PoiTypes.forState(Blocks.ENCHANTING_TABLE.defaultBlockState()).orElseThrow()
                    .is(PoiTypeTags.ACQUIRABLE_JOB_SITE), "The job site is not in the acquirable tag");
        });
    }

    public static void petrifiedTargetIsNotGivenJumpBoost(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "petrificus_totalus");
        Husk target = spawnTarget(helper);

        useWand(helper, player);

        helper.assertTrue(target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "The target was not petrified");
        helper.assertFalse(target.hasEffect(MobEffects.JUMP), "Petrificus Totalus gave the target jump boost");
        clearArea(helper, target);
    }

    public static void levitatedItemComesDown(GameTestHelper helper, ServerPlayer player) {
        layFloor(helper);
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "wingardium_leviosa");
        Vec3 position = helper.absoluteVec(new Vec3(5.5, 2, 5.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), position.x, position.y, position.z,
                new ItemStack(Items.NETHER_STAR), 0, 0, 0);
        helper.getLevel().addFreshEntity(item);

        useWand(helper, player);

        double[] highest = {position.y};
        helper.succeedWhen(() -> {
            highest[0] = Math.max(highest[0], item.getY());
            helper.assertTrue(highest[0] - position.y > 3, "The item did not rise");
            helper.assertTrue(item.onGround() && item.getY() - position.y < 0.5, "The item did not come down");
            helper.assertFalse(item.isNoGravity(), "The item has no gravity");
        });
    }

    public static void expelliarmusEmptiesTheMainHand(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "expelliarmus");
        Husk target = spawnTarget(helper);
        target.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        target.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        target.startUsingItem(InteractionHand.OFF_HAND);

        useWand(helper, player);

        helper.assertTrue(target.getMainHandItem().isEmpty(), "The target kept the sword");
        helper.assertTrue(target.getOffhandItem().is(Items.SHIELD), "The target lost the shield");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, target.getBoundingBox().inflate(3),
                item -> item.getItem().is(Items.IRON_SWORD) && item.hasPickUpDelay()).size() == 1,
                "The sword can be picked up at once");
        clearArea(helper, target);
    }

    public static void diagonAlleyCommandLandsOnTheGround(GameTestHelper helper) {
        helper.setBlock(new BlockPos(3, 5, 3), Blocks.STONE);
        BlockPos ground = helper.absolutePos(new BlockPos(3, 5, 3));

        BlockPos landing = DiagonAlleyCommand.landingSpot(helper.getLevel(), ground.offset(-8, 0, -8).atY(0));

        helper.assertTrue(landing.getY() > ground.getY(), "The command lands below the ground");
        helper.assertFalse(helper.getLevel().getBlockState(landing.below()).isAir(), "The command lands in mid-air");
    }

    public static void handbookListsEverySpell(GameTestHelper helper) {
        List<String> keys = new ArrayList<>();
        for (int page = 0; page <= HandbookPages.LAST_PAGE; page++) {
            HandbookPages.page(page).forEach(line -> collectText(line, keys, new StringBuilder()));
        }
        for (String spell : SpellRegistry.getAllSpells().keySet()) {
            helper.assertTrue(keys.contains("spell." + HarryPotterMod.MODID + "." + spell),
                    "The handbook does not list " + spell);
        }
    }

    public static void spellBooksShowTheSpellName(GameTestHelper helper) {
        Item book = HarryPotterItemsInit.SPELL_BOOK_PETRIFICUS_TOTALUS.get();
        List<Component> tooltip = new ArrayList<>();
        book.appendHoverText(new ItemStack(book), Item.TooltipContext.EMPTY, tooltip, TooltipFlag.NORMAL);

        List<String> keys = new ArrayList<>();
        StringBuilder literal = new StringBuilder();
        tooltip.forEach(line -> collectText(line, keys, literal));

        helper.assertFalse(literal.toString().contains("petrificus_totalus"), "The tooltip shows the spell id");
        helper.assertTrue(keys.contains("spell." + HarryPotterMod.MODID + ".petrificus_totalus"),
                "The tooltip does not show the spell name");
    }

    private static void layFloor(GameTestHelper helper) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> helper.setBlock(pos.immutable(), Blocks.STONE));
    }

    private static void collectText(Component component, List<String> keys, StringBuilder literal) {
        if (component.getContents() instanceof TranslatableContents translatable) {
            keys.add(translatable.getKey());
        } else if (component.getContents() instanceof PlainTextContents text) {
            literal.append(text.text());
        }
        component.getSiblings().forEach(sibling -> collectText(sibling, keys, literal));
    }

    private static <T> void assertRegistered(GameTestHelper helper, Registry<T> registry,
                                             RegistrationProvider<T> provider, int expected) {
        helper.assertValueEqual(provider.getEntries().size(), expected,
                "entries in " + registry.key().location());
        for (RegistryObject<T> entry : provider.getEntries()) {
            helper.assertTrue(registry.containsKey(entry.getId()) && registry.get(entry.getId()) == entry.get(),
                    entry.getId() + " is not registered");
        }
    }

    private static WizardData holdWand(GameTestHelper helper, ServerPlayer player) {
        player.setGameMode(GameType.SURVIVAL);
        Vec3 position = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        player.setPos(position);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
        return WizardData.get(player);
    }

    private static void assertStupefy(GameTestHelper helper, ServerPlayer player, Item wand, int damage, int ticks) {
        aimWand(helper, player, wand, "stupefy");
        Husk target = spawnTarget(helper);
        useWand(helper, player);
        helper.assertValueEqual(Math.round(target.getMaxHealth() - target.getHealth()), damage, "Stupefy damage");
        assertEffect(helper, target, MobEffects.MOVEMENT_SLOWDOWN, ticks);
        clearArea(helper, target);
    }

    private static void assertEpiskey(GameTestHelper helper, ServerPlayer player, Item wand, int healed) {
        aimWand(helper, player, wand, "episkey");
        player.setHealth(2);
        useWand(helper, player);
        helper.assertValueEqual(Math.round(player.getHealth()), 2 + healed, "health after Episkey");
    }

    private static void assertProtego(GameTestHelper helper, ServerPlayer player, Item wand, int ticks) {
        aimWand(helper, player, wand, "protego");
        player.removeAllEffects();
        useWand(helper, player);
        assertEffect(helper, player, MobEffects.DAMAGE_RESISTANCE, ticks);
    }

    private static void assertEffect(GameTestHelper helper, LivingEntity entity, Holder<MobEffect> effect, int ticks) {
        MobEffectInstance instance = entity.getEffect(effect);
        helper.assertTrue(instance != null, "Missing effect " + effect.getRegisteredName());
        helper.assertValueEqual(instance.getDuration(), ticks, effect.getRegisteredName() + " ticks");
    }

    private static WizardData aimWand(GameTestHelper helper, ServerPlayer player, Item wand, String spell) {
        PlayerLogoutHandler.onPlayerLogout(player);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 position = helper.absoluteVec(new Vec3(4.5, 2, 0.5));
        player.moveTo(position.x, position.y, position.z, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wand));
        WizardData data = WizardData.get(player);
        data.getSpellKnowledge().learnSpell(spell);
        data.getSelectedSpell().setSelectedSpell(spell);
        data.getMana().setMana(100);
        return data;
    }

    private static void shootKillingCurse(GameTestHelper helper, ServerPlayer player) {
        AvadaKedavraEntity curse = new AvadaKedavraEntity(helper.getLevel(), player);
        curse.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        curse.shoot(0, 0, 1, 1.5f, 0);
        for (int tick = 0; tick < 10 && !curse.isRemoved(); tick++) {
            curse.tick();
        }
        helper.assertTrue(curse.isRemoved(), "The killing curse hit nothing");
    }

    private static void runCommand(ServerPlayer player, String command) {
        try {
            player.server.getCommands().getDispatcher()
                    .execute(command, player.createCommandSourceStack().withPermission(2));
        } catch (CommandSyntaxException e) {
            throw new GameTestAssertException("/" + command + ": " + e.getMessage());
        }
    }

    private static Husk spawnTarget(GameTestHelper helper) {
        Husk target = helper.spawn(EntityType.HUSK, new Vec3(4.5, 2, 5.5));
        target.setNoAi(true);
        target.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        return target;
    }

    private static ItemEntity dropItem(GameTestHelper helper) {
        Vec3 position = helper.absoluteVec(new Vec3(5.5, 2, 5.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), position.x, position.y, position.z,
                new ItemStack(Items.STICK), 0, 0, 0);
        helper.getLevel().addFreshEntity(item);
        return item;
    }

    private static void clearArea(GameTestHelper helper, Entity... entities) {
        for (Entity entity : entities) {
            entity.discard();
        }
        helper.getLevel().getEntitiesOfClass(Entity.class, helper.getBounds(), entity -> !(entity instanceof Player))
                .forEach(Entity::discard);
        BlockPos.betweenClosed(0, 1, 0, 7, 7, 7).forEach(pos -> helper.setBlock(pos.immutable(), Blocks.AIR));
    }

    private static void assertDuelOver(GameTestHelper helper, ServerPlayer winner, ServerPlayer loser) {
        helper.assertFalse(WizardStatsHelper.isInDuel(winner), "The winner is still in a duel");
        helper.assertFalse(WizardStatsHelper.isInDuel(loser), "The loser is still in a duel");
        helper.assertValueEqual(WizardStatsHelper.getDuelsWon(winner), 1, "duels won by the winner");
        helper.assertValueEqual(WizardStatsHelper.getDuelsLost(winner), 0, "duels lost by the winner");
        helper.assertValueEqual(WizardStatsHelper.getDuelsWon(loser), 0, "duels won by the loser");
        helper.assertValueEqual(WizardStatsHelper.getDuelsLost(loser), 1, "duels lost by the loser");
    }

    private static void leave(ServerPlayer player) {
        if (player.server.getPlayerList().getPlayer(player.getUUID()) == player) {
            player.server.getPlayerList().remove(player);
        }
    }

    private static void assertSynced(GameTestHelper helper, ServerPlayer player, ServerPlayer screen, int packets,
                                     String when) {
        List<CustomPacketPayload> sent = new ArrayList<>();
        WizardData.get(player).getSync().sendChanges(player, sent::add);
        helper.assertValueEqual(sent.size(), packets, "packets after " + when);

        for (CustomPacketPayload payload : sent) {
            if (payload instanceof SyncManaPacket packet) {
                SyncManaPacket.handle(resend(helper, SyncManaPacket.CODEC, packet), screen);
            } else if (payload instanceof SyncSelectedSpellPacket packet) {
                SyncSelectedSpellPacket.handle(resend(helper, SyncSelectedSpellPacket.CODEC, packet), screen);
            } else if (payload instanceof SyncSpellKnowledgePacket packet) {
                SyncSpellKnowledgePacket.handle(resend(helper, SyncSpellKnowledgePacket.STREAM_CODEC, packet), screen);
            }
        }

        WizardData server = WizardData.get(player);
        WizardData client = WizardData.get(screen);
        helper.assertValueEqual(client.getMana().getMana(), server.getMana().getMana(), "mana after " + when);
        helper.assertValueEqual(client.getMana().getMaxMana(), server.getMana().getMaxMana(), "max mana after " + when);
        helper.assertValueEqual(client.getSelectedSpell().getSelectedSpell(),
                server.getSelectedSpell().getSelectedSpell(), "selected spell after " + when);
        helper.assertValueEqual(client.getSpellKnowledge().getKnownSpells(),
                server.getSpellKnowledge().getKnownSpells(), "known spells after " + when);
    }

    private static <T> T resend(GameTestHelper helper, StreamCodec<RegistryFriendlyByteBuf, T> codec, T packet) {
        RegistryFriendlyByteBuf buffer =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        codec.encode(buffer, packet);
        T decoded = codec.decode(buffer);
        helper.assertValueEqual(decoded, packet, "packet after encoding");
        helper.assertValueEqual(buffer.readableBytes(), 0, "bytes left after decoding");
        return decoded;
    }

    private static InteractionResult useWand(GameTestHelper helper, ServerPlayer player) {
        ItemStack wand = player.getItemInHand(InteractionHand.MAIN_HAND);
        return wand.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
    }

    private static boolean talk(GameTestHelper helper, ServerPlayer player, Villager villager) {
        return VillagerInteractionHandler.onEntityInteract(player, helper.getLevel(), villager);
    }

    private static int count(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static void fill(ServerPlayer player) {
        WizardData data = WizardData.get(player);
        data.getMana().setMaxMana(150);
        data.getMana().setMana(40);
        data.getMana().setLumosActive(true);
        data.getKarma().setKarma(-20);
        data.getKarma().incrementUnforgivableCount();
        data.getSpellKnowledge().learnSpell("accio");
        data.getSelectedSpell().setSelectedSpell("accio");
        data.getStats().incrementSpellUse("accio");
        data.setFirstJoinDone(true);
        data.setHandbookReceived(true);
    }

    private static CompoundTag legacyAttachments() {
        CompoundTag mana = new CompoundTag();
        mana.putInt("mana", 40);
        mana.putInt("maxMana", 150);
        mana.putFloat("regenRate", 0.5f);
        mana.putBoolean("hasLumosActive", true);
        CompoundTag karma = new CompoundTag();
        karma.putInt("karma", -20);
        karma.putInt("unforgivableCount", 1);
        CompoundTag spells = new CompoundTag();
        spells.putInt("count", 1);
        spells.putString("spell_0", "accio");
        CompoundTag selected = new CompoundTag();
        selected.putString("selected_spell", "accio");
        CompoundTag stats = new CompoundTag();
        stats.putInt("spellsCast", 1);
        stats.putInt("accioUses", 1);

        CompoundTag attachments = new CompoundTag();
        attachments.put("harrypottermod:mana", mana);
        attachments.put("harrypottermod:karma", karma);
        attachments.put("harrypottermod:spell_knowledge", spells);
        attachments.put("harrypottermod:selected_spell", selected);
        attachments.put("harrypottermod:wizard_stats", stats);
        return attachments;
    }

    private static void assertCommonData(GameTestHelper helper, ServerPlayer player) {
        WizardData data = WizardData.get(player);
        helper.assertValueEqual(data.getKarma().getKarma(), -20, "karma");
        helper.assertValueEqual(data.getKarma().getUnforgivableCount(), 1, "unforgivable count");
        helper.assertTrue(data.getSpellKnowledge().knowsSpell("accio"), "Known spell was lost");
        helper.assertValueEqual(data.getSelectedSpell().getSelectedSpell(), "accio", "selected spell");
        helper.assertValueEqual(data.getStats().getSpellsCast(), 1, "spells cast");
        helper.assertValueEqual(data.getStats().getSpellMastery("accio"), 1, "accio mastery");
        helper.assertTrue(data.isFirstJoinDone(), "First join flag was lost");
        helper.assertTrue(data.isHandbookReceived(), "Handbook flag was lost");
    }

    private static void assertManaKept(GameTestHelper helper, ServerPlayer player) {
        WizardData data = WizardData.get(player);
        helper.assertValueEqual(data.getMana().getMaxMana(), 150, "max mana");
        helper.assertValueEqual(data.getMana().getMana(), 40, "mana");
        helper.assertTrue(data.getMana().hasLumosActive(), "Lumos state was lost");
    }

    private static JsonObject readLang() {
        String path = "/assets/" + HarryPotterMod.MODID + "/lang/en_us.json";
        try (InputStream stream = GameTestChecks.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing " + path);
            }
            return GsonHelper.parse(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class AlleyBlocks {
        private final Map<BlockPos, BlockState> blocks = new HashMap<>();
        private int outside;
        private int villagers;

        private void place(GameTestHelper helper, StructurePiece piece, BoundingBox box, long seed) {
            WorldGenLevel level = (WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(),
                    new Class<?>[]{WorldGenLevel.class}, (proxy, method, args) -> {
                        if (args != null && args.length > 1 && args[0] instanceof BlockPos pos
                                && args[1] instanceof BlockState state) {
                            outside += box.isInside(pos) ? 0 : 1;
                            blocks.put(pos.immutable(), state);
                            return true;
                        }
                        if (args != null && args.length > 0 && args[0] instanceof Villager) {
                            villagers++;
                            return method.getReturnType() == boolean.class ? true : null;
                        }
                        if (method.getReturnType() == ServerLevel.class) {
                            return helper.getLevel();
                        }
                        if (List.class.isAssignableFrom(method.getReturnType())) {
                            return List.of();
                        }
                        throw new UnsupportedOperationException(method.toString());
                    });
            piece.postProcess(level, null, null, RandomSource.create(seed), box, new ChunkPos(0), BlockPos.ZERO);
        }

        private long count(Block block) {
            return blocks.values().stream().filter(state -> state.is(block)).count();
        }
    }
}

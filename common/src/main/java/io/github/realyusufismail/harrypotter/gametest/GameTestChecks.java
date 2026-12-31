package io.github.realyusufismail.harrypotter.gametest;

import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.gametest.framework.GameTestSequence;
import io.github.realyusufismail.harrypotter.alley.AlleyLayout;
import io.github.realyusufismail.harrypotter.blocks.ArchBricksBlock;
import io.github.realyusufismail.harrypotter.blocks.ShopSignBlock;
import io.github.realyusufismail.harrypotter.blocks.ShopBoardBlock;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import java.util.LinkedHashMap;
import java.util.Collections;
import net.minecraft.core.particles.ParticleType;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.Component;
import io.github.realyusufismail.harrypotter.util.ClientSettings;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import io.github.realyusufismail.harrypotter.items.WandHint;
import io.github.realyusufismail.harrypotter.items.ManaPotionItem;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaBar;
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
import io.github.realyusufismail.harrypotter.entities.LumosMaximaEntity;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.events.PlayerLogoutHandler;
import io.github.realyusufismail.harrypotter.events.PlayerTickHandler;
import io.github.realyusufismail.harrypotter.events.VillagerInteractionHandler;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.network.LumosPacket;
import io.github.realyusufismail.harrypotter.light.Bolt;
import io.github.realyusufismail.harrypotter.light.LightTint;
import io.github.realyusufismail.harrypotter.light.LightColour;
import io.github.realyusufismail.harrypotter.light.LightAtlas;
import io.github.realyusufismail.harrypotter.light.LevelLightSpace;
import io.github.realyusufismail.harrypotter.light.LightEngine;
import io.github.realyusufismail.harrypotter.light.LightMode;
import io.github.realyusufismail.harrypotter.light.LightSource;
import io.github.realyusufismail.harrypotter.light.LightSpace;
import io.github.realyusufismail.harrypotter.light.LightStyle;
import io.github.realyusufismail.harrypotter.light.MovingLights;
import io.github.realyusufismail.harrypotter.light.WandTip;
import io.github.realyusufismail.harrypotter.network.SelectSpellPacket;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.harrypotter.network.SyncManaPacket;
import io.github.realyusufismail.harrypotter.network.SyncSelectedSpellPacket;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import io.github.realyusufismail.harrypotter.network.WizardSync;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellAfterEffects;
import io.github.realyusufismail.harrypotter.spells.SpellCooldowns;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.SpellLook;
import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import io.github.realyusufismail.harrypotter.alley.DiagonAlleySite;
import io.github.realyusufismail.harrypotter.alley.WayBack;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.BlockHitResult;
import io.github.realyusufismail.harrypotter.commands.KarmaCommand;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.players.PlayerList;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.io.IOException;
import java.io.InputStream;
import java.util.stream.Collectors;
import java.util.Locale;
import java.io.Reader;
import net.minecraft.world.level.block.state.properties.Property;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.JsonOps;
import io.github.realyusufismail.harrypotter.entities.Tom;
import io.github.realyusufismail.harrypotter.entities.TomReturns;
import io.github.realyusufismail.harrypotter.mixin.StructureTemplatePoolAccessor;
import io.github.realyusufismail.harrypotter.worldgen.VillagePubs;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.phys.AABB;
import io.github.realyusufismail.harrypotter.alley.AlleyCrowd;
import io.github.realyusufismail.harrypotter.alley.Shopkeepers;
import io.github.realyusufismail.harrypotter.entities.ShoppingGoal;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import io.github.realyusufismail.harrypotter.villager.ShopTrades;
import net.minecraft.world.inventory.MerchantMenu;
import java.util.LinkedHashSet;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.OptionalDouble;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.handbook.HandbookContent;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry;
import io.github.realyusufismail.harrypotter.handbook.HandbookLayout;
import io.github.realyusufismail.harrypotter.handbook.HandbookStock;
import io.github.realyusufismail.harrypotter.handbook.HandbookTab;
import io.github.realyusufismail.harrypotter.handbook.NextSteps;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.contents.KeybindContents;
import java.util.EnumSet;
import java.util.Objects;

public final class GameTestChecks {
    private static final int SPAWN_RADIUS = 6;
    private static final int VILLAGES = 100;
    private static final BlockPos ARCH_AT = new BlockPos(4, 2, 5);
    private static final ResourceLocation PUB_TEMPLATE =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "village/leaky_cauldron");

    private GameTestChecks() {
    }

    // Minecraft can hang on shutdown if a joining player brings back chunks that are unloading, so keep them loaded
    public static void keepSpawnLoaded(ServerLevel level) {
        keepLoaded(level, new ChunkPos(level.getSharedSpawnPos()), SPAWN_RADIUS);
        ServerLevel alley = level.getServer().getLevel(DiagonAlley.LEVEL);
        if (alley != null) {
            MinecraftServer server = level.getServer();
            keepLoaded(alley, DiagonAlley.middleChunk(server), DiagonAlley.chunkRadius(server));
        }
    }

    private static void keepLoaded(ServerLevel level, ChunkPos centre, int radius) {
        level.getChunkSource().addRegionTicket(TicketType.START, centre, radius, Unit.INSTANCE);
        ChunkPos.rangeClosed(centre, radius).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
    }

    private static void letTheStreetGo(ServerLevel level) {
        ChunkPos middle = DiagonAlley.middleChunk(level.getServer());
        int radius = DiagonAlley.chunkRadius(level.getServer());
        for (int extra : new int[]{0, 2}) {
            level.getChunkSource().removeRegionTicket(TicketType.START, middle, radius + extra, Unit.INSTANCE);
        }
    }

    public static void registeredContent(GameTestHelper helper) {
        assertRegistered(helper, BuiltInRegistries.ITEM, HarryPotterItemsInit.ITEMS, 29);
        assertRegistered(helper, BuiltInRegistries.BLOCK, HarryPotterBlocksInit.BLOCKS, 3);
        assertRegistered(helper, BuiltInRegistries.ENTITY_TYPE, HarryPotterEntities.ENTITY_TYPES, 4);
        assertRegistered(helper, BuiltInRegistries.SOUND_EVENT, HarryPotterSounds.SOUND_EVENTS, 13);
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

    public static void wandmakerDoesNotSellTheElderWand(GameTestHelper helper, ServerPlayer player) {
        VillagerTrades.TRADES.get(HarryPotterVillagers.WANDMAKER.get()).forEach((level, listings) -> {
            for (VillagerTrades.ItemListing listing : listings) {
                helper.assertFalse(listing.getOffer(player, player.getRandom()).getResult()
                        .is(HarryPotterItemsInit.ELDER_WAND.get()), "The Elder Wand is sold at level " + level);
            }
        });
    }

    public static void oldWandmakerStopsSellingTheElderWand(GameTestHelper helper, ServerPlayer player) {
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(2, 2, 2));
        villager.setVillagerData(villager.getVillagerData().setProfession(HarryPotterVillagers.WANDMAKER.get()).setLevel(5));
        MerchantOffers offers = new MerchantOffers();
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 64),
                new ItemStack(HarryPotterItemsInit.ELDER_WAND.get()), 1, 30, 0.05f));
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 10),
                new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()), 3, 5, 0.05f));
        villager.setOffers(offers);
        ItemStack owned = new ItemStack(HarryPotterItemsInit.ELDER_WAND.get());
        player.getInventory().setItem(5, owned);

        VillagerInteractionHandler.onEntityInteract(player, helper.getLevel(), villager);

        helper.assertValueEqual(villager.getOffers().size(), 1, "offers left");
        helper.assertTrue(villager.getOffers().get(0).getResult().is(HarryPotterItemsInit.BASIC_WAND.get()),
                "The wrong offer is gone");
        helper.assertTrue(player.getInventory().getItem(5).is(HarryPotterItemsInit.ELDER_WAND.get()),
                "The player lost their Elder Wand");
    }

    public static void wandCoresAreRealCores(GameTestHelper helper) {
        Set<String> cores = Set.of("Phoenix Feather", "Dragon Heartstring", "Unicorn Hair", "Thestral Tail Hair");
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof WandItem wand) {
                helper.assertTrue(cores.contains(wand.getCoreType()), item + " has the core " + wand.getCoreType());
            }
        }
    }

    public static void wandmakerTrades(GameTestHelper helper, ServerPlayer player) {
        Int2ObjectMap<VillagerTrades.ItemListing[]> trades =
                VillagerTrades.TRADES.get(HarryPotterVillagers.WANDMAKER.get());
        helper.assertTrue(trades != null, "The wandmaker has no trades");
        int[] expected = {4, 5, 6, 5, 3};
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

    public static void villagePubPools(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Registry<StructureTemplatePool> pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (String village : VillagePubs.KINDS) {
            ResourceLocation id = VillagePubs.terminators(village);
            assertOnePub(helper, pools.get(id), readPool(helper, id));
        }
        VillagePubs.add(server);

        for (String village : VillagePubs.KINDS) {
            ResourceLocation id = VillagePubs.terminators(village);
            assertOnePub(helper, pools.get(id), readPool(helper, id));

            StructureTemplatePool nextServer = readPool(helper, id);
            VillagePubs.add(nextServer);
            VillagePubs.add(nextServer);
            assertOnePub(helper, nextServer, readPool(helper, id));

            for (String other : List.of("houses", "streets", "zombie/houses", "zombie/streets")) {
                StructureTemplatePool pool = pools.get(ResourceLocation.withDefaultNamespace(
                        "village/" + village + "/" + other));
                helper.assertFalse(((StructureTemplatePoolAccessor) pool).harrypottermod$getTemplates()
                        .contains(VillagePubs.PUB), "The pub is in the " + village + " " + other);
            }
        }
        helper.assertValueEqual(VillagePubs.KINDS.size(), 5, "kinds of village with a pub");
    }

    public static void villagesGetAtMostOnePub(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        warmVillageTemplates(level);

        for (String kind : VillagePubs.KINDS) {
            Structure village = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
                    .get(ResourceLocation.withDefaultNamespace("village_" + kind));
            long[] pubs = IntStream.range(0, VILLAGES).parallel().mapToLong(i -> pubsIn(level, village, i)).toArray();

            helper.assertTrue(Arrays.stream(pubs).allMatch(count -> count >= 0), "A " + kind + " village failed");
            helper.assertTrue(Arrays.stream(pubs).allMatch(count -> count <= 1), "A " + kind + " village has two pubs");
            long percent = Arrays.stream(pubs).sum() * 100 / VILLAGES;
            helper.assertTrue(percent >= 30 && percent <= 75, percent + "% of " + kind + " villages have a pub");
        }
    }

    public static void pubEndsAStreet(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Registry<StructureTemplatePool> pools = level.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        Holder<StructureTemplatePool> centres = pools.getHolderOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
                ResourceLocation.withDefaultNamespace("village/plains/town_centers")));

        int ground = level.getChunkSource().getGenerator().getFirstFreeHeight(0, 0,
                Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        int lowSky = level.getMaxBuildHeight() - ground - 6;
        int withPub = 0;
        for (int seed = 0; seed < 16; seed++) {
            var noRoom = shortVillage(level, centres, seed, lowSky);
            assertStreetsEnded(helper, noRoom);
            helper.assertValueEqual(pubsIn(noRoom), 0L, "pubs where none fits");

            var open = shortVillage(level, centres, seed, 0);
            assertStreetsEnded(helper, open);
            helper.assertTrue(pubsIn(open) <= 1, "Two pubs at the ends of one village, seed " + seed);
            withPub += (int) pubsIn(open);
            open.stream().filter(piece -> piece.getElement() == VillagePubs.PUB)
                    .forEach(pub -> assertSavedPub(helper, pub));
        }
        for (String kind : VillagePubs.KINDS) {
            var townCentres = pools.getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL,
                    ResourceLocation.withDefaultNamespace("village/" + kind + "/town_centers")));
            var zombieCentre = ((StructureTemplatePoolAccessor) townCentres).harrypottermod$getTemplates().stream()
                    .filter(element -> element.toString().contains("/zombie/")).findFirst().orElseThrow();
            Holder<StructureTemplatePool> zombies = Holder.direct(new StructureTemplatePool(
                    pools.getHolderOrThrow(Pools.EMPTY), List.of(Pair.of(zombieCentre, 1))));
            for (int seed = 0; seed < 16; seed++) {
                helper.assertValueEqual(pubsIn(shortVillage(level, zombies, seed, 0)), 0L,
                        "pubs in a " + kind + " zombie village");
            }
        }
        helper.assertTrue(withPub >= 8, "Only " + withPub + " of 16 short villages got a pub");
    }

    public static void pubTemplate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        StructureTemplate template = level.getStructureManager().get(ResourceLocation.fromNamespaceAndPath(
                HarryPotterMod.MODID, "village/leaky_cauldron")).orElse(null);
        helper.assertTrue(template != null, "The pub template did not load");
        helper.assertValueEqual(template.getSize(), new Vec3i(13, 12, 18), "pub size");

        var jigsaws = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW);
        helper.assertValueEqual(jigsaws.size(), 1, "jigsaws");
        helper.assertValueEqual(jigsaws.get(0).pos(), new BlockPos(8, 1, 0), "door jigsaw");
        helper.assertValueEqual(JigsawBlock.getFrontFacing(jigsaws.get(0).state()), Direction.NORTH, "jigsaw facing");
        var streetEnd = level.getStructureManager().get(ResourceLocation.withDefaultNamespace(
                        "village/plains/terminators/terminator_01")).orElseThrow()
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW).get(0);
        for (String key : List.of("name", "target", "pool", "joint")) {
            helper.assertValueEqual(jigsaws.get(0).nbt().getString(key), streetEnd.nbt().getString(key),
                    "jigsaw " + key);
        }
        helper.assertValueEqual(jigsaws.get(0).pos().getY(), streetEnd.pos().getY(), "jigsaw height");

        Set<BlockPos> bricks = new HashSet<>();
        template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.BRICKS)
                .forEach(info -> bricks.add(info.pos()));
        template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), arch())
                .forEach(info -> bricks.add(info.pos()));
        BlockPos.betweenClosed(1, 2, 16, 11, 5, 16).forEach(pos ->
                helper.assertTrue(bricks.contains(pos), "The yard wall has no brick at " + pos.toShortString()));

        BlockPos corner = level.getSharedSpawnPos().offset(8, 0, -6).atY(200);
        Rotation rotation = Rotation.CLOCKWISE_90;
        VillagePubs.PUB.place(level.getStructureManager(), level, level.structureManager(),
                level.getChunkSource().getGenerator(), corner, corner, rotation, BoundingBox.infinite(),
                level.getRandom(), LiquidSettings.APPLY_WATERLOGGING, false);
        BoundingBox placed = template.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), corner);
        List<Tom> toms = level.getEntitiesOfClass(Tom.class, AABB.of(placed));
        try {
            helper.assertValueEqual(toms.size(), 1, "Toms in a placed pub");
            Tom tom = toms.get(0);
            Vec3 expected = Vec3.atLowerCornerOf(corner).add(StructureTemplate.transform(new Vec3(3.5, 2, 6.5),
                    Mirror.NONE, rotation, BlockPos.ZERO));
            helper.assertTrue(tom.position().distanceTo(expected) < 0.01, "Tom is at " + tom.position());
            helper.assertTrue(GlobalPos.of(level.dimension(), tom.blockPosition()).equals(tom.getHome()),
                    "Tom's home is " + tom.getHome());
            helper.assertTrue(tom.yardWall() != null, "Tom cannot find his yard wall");

            CompoundTag saved = new CompoundTag();
            tom.save(saved);
            Entity loaded = EntityType.create(saved, level).orElse(null);
            helper.assertTrue(loaded instanceof Tom, "A saved Tom did not load");
            helper.assertValueEqual(((Tom) loaded).getHome(), tom.getHome(), "home after loading");
        } finally {
            toms.forEach(tom -> removeToms(helper, tom.blockPosition()));
            BlockPos.betweenClosedStream(placed).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        }
    }

    public static void archOpensFromTheRightBrickAndClosesAgain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        ServerPlayer player = traveller(helper);
        WizardData data = aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "stupefy");
        int mana = data.getMana().getMana();

        helper.assertTrue(click(player, level, key, Direction.NORTH).consumesAction(),
                "The click goes on to cast a spell");
        helper.assertValueEqual(data.getMana().getMana(), mana, "mana after tapping the wall");

        helper.startSequence()
                .thenExecuteAfter(5, () -> helper.assertTrue(
                        folded(level, origin, Direction.NORTH, ArchBricksBlock.Cell.TOP_RIGHT)
                                > folded(level, origin, Direction.NORTH, ArchBricksBlock.Cell.BOTTOM_LEFT),
                        "The cells did not open one after another from the right brick"))
                .thenExecuteAfter(35, () -> assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN,
                        "after two seconds"))
                .thenExecuteAfter(150, () -> assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN,
                        "before ten seconds are over"))
                .thenExecuteAfter(90, () -> {
                    assertArch(helper, origin, Direction.NORTH, 0, "after it closed");
                    helper.assertValueEqual(level.getBlockState(key).getValue(ArchBricksBlock.FOLDED), 0,
                            "the right brick's timer");
                })
                .thenSucceed();
    }

    public static void archStaysOpenLongerWhenTappedAgain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        ServerPlayer player = wandHolder(helper);
        click(player, level, key, Direction.NORTH);

        helper.startSequence()
                .thenExecuteAfter(150, () -> click(player, level, key, Direction.NORTH))
                .thenExecuteAfter(150, () -> assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN,
                        "after it was tapped again"))
                .thenExecuteAfter(200, () -> assertArch(helper, origin, Direction.NORTH, 0, "in the end"))
                .thenSucceed();
    }

    public static void onlyTheRightBrickWithAWandOpensTheArch(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        ServerPlayer player = wandHolder(helper);

        for (ArchBricksBlock.Cell cell : ArchBricksBlock.Cell.values()) {
            if (!cell.isKey()) {
                BlockPos pos = ArchBricksBlock.cellPos(origin, Direction.NORTH, cell);
                helper.assertFalse(click(player, level, pos, Direction.NORTH).consumesAction(),
                        "A wrong brick took the click: " + cell);
                helper.assertValueEqual(level.getBlockState(key).getValue(ArchBricksBlock.FOLDED), 0,
                        "the timer after tapping " + cell);
            }
        }
        for (Item item : List.of(Items.AIR, Items.STICK)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            helper.assertFalse(click(player, level, key, Direction.NORTH).consumesAction(), item + " took the click");
            helper.assertValueEqual(level.getBlockState(key).getValue(ArchBricksBlock.FOLDED), 0,
                    "the timer after tapping with " + item);
        }

        player.gameMode.changeGameModeForPlayer(GameType.ADVENTURE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.TORCH));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
        helper.assertTrue(click(player, level, key, Direction.NORTH).consumesAction(),
                "A wand in the other hand did not count");
        helper.assertTrue(level.getBlockState(key.north()).isAir(), "The tap also placed a torch");
        drive(level, origin, Direction.NORTH, ArchBricksBlock.OPEN);
        assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN, "with a wand in the other hand");
    }

    public static void openArchIsSaved(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        click(wandHolder(helper), level, key, Direction.NORTH);

        helper.runAfterDelay(40, () -> {
            assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN, "before saving");
            for (ArchBricksBlock.Cell cell : ArchBricksBlock.Cell.values()) {
                if (cell == ArchBricksBlock.Cell.KEY_LEFT) {
                    continue;
                }
                BlockPos pos = ArchBricksBlock.cellPos(origin, Direction.NORTH, cell);
                helper.assertValueEqual(reloaded(level, pos).getBlockState(pos), level.getBlockState(pos),
                        "the saved " + cell);
            }
            LevelChunk loaded = reloaded(level, key);
            helper.assertTrue(loaded.getBlockTicks().hasScheduledTick(key, arch()),
                    "A wall saved while open would never close");
            helper.succeed();
        });
    }

    public static void archWaitsForAPlayerInside(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        click(wandHolder(helper), level, key, Direction.NORTH);
        drive(level, origin, Direction.NORTH, ArchBricksBlock.OPEN);

        ServerPlayer inside = traveller(helper);
        inside.moveTo(Vec3.atBottomCenterOf(origin));
        level.addNewPlayer(inside);
        try {
            for (int i = 0; i < 40; i++) {
                level.getBlockState(key).tick(level, key, level.getRandom());
            }
            assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN, "with a player in it");
        } finally {
            sendAway(inside);
        }
        drive(level, origin, Direction.NORTH, 0);
        assertArch(helper, origin, Direction.NORTH, 0, "after the player left");
    }

    public static void onlyPlayersPassAnOpenArch(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        click(wandHolder(helper), level, key, Direction.NORTH);
        drive(level, origin, Direction.NORTH, ArchBricksBlock.OPEN);
        Vec3 start = Vec3.atBottomCenterOf(origin.north());
        Vec3 ahead = new Vec3(0, 0, 1.5);

        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, ARCH_AT.north());
        ItemEntity item = new ItemEntity(level, start.x, start.y, start.z, new ItemStack(Items.DIAMOND));
        level.addFreshEntity(item);
        for (Entity entity : List.of(pig, item)) {
            entity.moveTo(start.x, start.y, start.z);
            entity.move(MoverType.SELF, ahead);
            helper.assertTrue(entity.getBoundingBox().maxZ <= origin.getZ() + 0.001,
                    entity.getType().toShortString() + " went into the open arch");
            entity.discard();
        }

        ServerPlayer player = traveller(helper);
        player.moveTo(start);
        player.move(MoverType.SELF, ahead);
        helper.assertTrue(player.getBoundingBox().maxZ > origin.getZ() + 0.5, "A player cannot walk into the arch");
        helper.assertTrue(player.getBoundingBox().maxZ < origin.getZ() + 1, "A player walked out of the back");

        for (ArchBricksBlock.Cell cell : ArchBricksBlock.Cell.values()) {
            if (!cell.isKey()) {
                BlockPos pos = ArchBricksBlock.cellPos(origin, Direction.NORTH, cell);
                level.setBlock(pos, level.getBlockState(pos).setValue(ArchBricksBlock.FOLDED, 2),
                        Block.UPDATE_CLIENTS);
            }
        }
        player.moveTo(start);
        player.move(MoverType.SELF, ahead);
        helper.assertTrue(player.getBoundingBox().maxZ <= origin.getZ() + 0.001,
                "A player walked into a half open cell");
    }

    public static void archLeadsToDiagonAlleyAndBackInEveryRotation(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerLevel alley = alley(helper);
        DiagonAlley.build(alley);
        AlleyLayout layout = layout(alley);
        StructureTemplate template = level.getStructureManager().get(PUB_TEMPLATE).orElseThrow();
        BlockPos corner = level.getSharedSpawnPos().offset(8, 0, -6).atY(240);
        BlockPos street = ArchBricksBlock.cellPos(layout.arch().cell(), layout.arch().facing(),
                ArchBricksBlock.Cell.CENTRE);

        for (Rotation rotation : Rotation.values()) {
            VillagePubs.PUB.place(level.getStructureManager(), level, level.structureManager(),
                    level.getChunkSource().getGenerator(), corner, corner, rotation, BoundingBox.infinite(),
                    level.getRandom(), LiquidSettings.APPLY_WATERLOGGING, false);
            BoundingBox placed = template.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), corner);
            List<Tom> toms = level.getEntitiesOfClass(Tom.class, AABB.of(placed));
            ServerPlayer player = wandHolder(helper);
            try {
                BlockPos key = toms.get(0).yardWall();
                helper.assertTrue(key != null, "Tom has no yard wall with " + rotation);
                BlockState state = level.getBlockState(key);
                Direction facing = state.getValue(ArchBricksBlock.FACING);
                helper.assertValueEqual(facing, rotation.rotate(Direction.NORTH), "facing with " + rotation);
                BlockPos origin = ArchBricksBlock.origin(key, state);
                Vec3 yard = ArchBricksBlock.inFront(origin, facing);
                player.moveTo(yard);

                click(player, level, key, facing);
                drive(level, origin, facing, ArchBricksBlock.OPEN);
                walk(player, facing.getOpposite(), 1.6);
                helper.assertTrue(DiagonAlley.isInside(player), "Not in Diagon Alley with " + rotation);
                assertNear(helper, player.position(), layout.arrivalSpot(), "on arriving");
                helper.assertValueEqual(WizardData.get(player).getWayBack(),
                        new WayBack(level.dimension(), yard, facing.toYRot()), "way back with " + rotation);
                player.hasChangedDimension();
                player.baseTick();
                helper.assertTrue(DiagonAlley.isInside(player), "The player bounced back");

                BlockState open = alley.getBlockState(street);
                player.gameMode.destroyBlock(street);
                helper.assertValueEqual(alley.getBlockState(street), open, "the street arch after hitting it");
                walk(player, layout.arch().facing().getOpposite(), 2.0);
                helper.assertTrue(player.level() == level, "Still in Diagon Alley with " + rotation);
                assertNear(helper, player.position(), yard, "back in the yard with " + rotation);
                helper.assertValueEqual(Direction.fromYRot(player.getYRot()), facing, "looking at the pub");
                settle(player);
                helper.assertTrue(player.level() == level, "The player bounced into Diagon Alley again");
            } finally {
                sendAway(player);
                toms.forEach(tom -> removeToms(helper, tom.blockPosition()));
                BlockPos.betweenClosedStream(placed).forEach(pos -> level.setBlock(pos,
                        Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
            }
        }
    }

    public static void brokenArchDoesNotWork(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(ARCH_AT);
        BlockPos key = buildArch(level, origin, Direction.NORTH);
        BlockState cell = level.getBlockState(origin);
        ServerPlayer player = wandHolder(helper);
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        helper.assertValueEqual(cell.getSoundType(), Blocks.BRICKS.defaultBlockState().getSoundType(), "sound");
        helper.assertValueEqual(cell.getDestroySpeed(level, origin),
                Blocks.BRICKS.defaultBlockState().getDestroySpeed(level, origin), "hardness");
        helper.assertTrue(pickaxe.isCorrectToolForDrops(cell)
                && pickaxe.getDestroySpeed(cell) > 1, "A pickaxe is not the tool for the arch bricks");

        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        player.gameMode.destroyBlock(origin);
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(origin).inflate(1));
        helper.assertValueEqual(drops.stream().map(drop -> drop.getItem().getItem()).toList(),
                List.of(Items.BRICKS), "drops");
        drops.forEach(Entity::discard);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
        click(player, level, key, Direction.NORTH);
        helper.assertValueEqual(level.getBlockState(key).getValue(ArchBricksBlock.FOLDED), 0, "a broken wall's timer");

        buildArch(level, origin, Direction.NORTH);
        click(player, level, key, Direction.NORTH);
        drive(level, origin, Direction.NORTH, ArchBricksBlock.OPEN);
        level.destroyBlock(key, false);
        helper.runAfterDelay(5, () -> {
            assertArch(helper, origin, Direction.NORTH, 0, "without its right brick");
            helper.succeed();
        });
    }

    public static void pubArchTurnsWithThePub(GameTestHelper helper) {
        StructureTemplate template = helper.getLevel().getStructureManager().get(PUB_TEMPLATE).orElseThrow();
        List<StructureTemplate.StructureBlockInfo> blocks =
                template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), arch());
        helper.assertValueEqual(blocks.size(), 10, "arch bricks in the pub");

        for (Mirror mirror : Mirror.values()) {
            for (Rotation rotation : Rotation.values()) {
                String turned = mirror + " and " + rotation;
                Direction facing = rotation.rotate(mirror.mirror(Direction.NORTH));
                Set<BlockPos> origins = new HashSet<>();
                Set<ArchBricksBlock.Cell> cells = new HashSet<>();
                BlockPos key = null;
                for (StructureTemplate.StructureBlockInfo info : blocks) {
                    BlockPos pos = StructureTemplate.transform(info.pos(), mirror, rotation, BlockPos.ZERO);
                    BlockState state = info.state().mirror(mirror).rotate(rotation);
                    helper.assertValueEqual(state.getValue(ArchBricksBlock.FACING), facing, "facing with " + turned);
                    helper.assertValueEqual(state.getValue(ArchBricksBlock.FOLDED), 0, "folded with " + turned);
                    origins.add(ArchBricksBlock.origin(pos, state));
                    cells.add(state.getValue(ArchBricksBlock.CELL));
                    if (state.getValue(ArchBricksBlock.CELL).isKey()) {
                        key = pos;
                    }
                }
                helper.assertValueEqual(origins.size(), 1, "places the cells agree on with " + turned);
                helper.assertValueEqual(cells.size(), 10, "different cells with " + turned);
                BlockPos bar = StructureTemplate.transform(new BlockPos(3, 2, 6), mirror, rotation, BlockPos.ZERO);
                helper.assertValueEqual(key, bar.offset(StructureTemplate.transform(Tom.KEY_FROM_BAR, mirror,
                        rotation, BlockPos.ZERO)), "the right brick as Tom counts it, with " + turned);
            }
        }
    }

    public static void archHasAModelForEveryState(GameTestHelper helper) {
        JsonObject variants = readAsset("blockstates/arch_bricks.json").getAsJsonObject("variants");
        List<BlockState> states = arch().getStateDefinition().getPossibleStates();
        helper.assertValueEqual(states.size(), 176, "states");
        for (BlockState state : states) {
            String name = "cell=" + state.getValue(ArchBricksBlock.CELL).getSerializedName() + ",facing="
                    + state.getValue(ArchBricksBlock.FACING).getName() + ",folded="
                    + state.getValue(ArchBricksBlock.FOLDED);
            helper.assertTrue(variants.has(name), "No model for " + name);
            String model = variants.getAsJsonObject(name).get("model").getAsString();
            if (model.startsWith(HarryPotterMod.MODID + ":")) {
                assertAsset(helper, "models/" + model.substring(model.indexOf(':') + 1) + ".json");
            }
        }
        assertAsset(helper, "textures/block/arch_haze.png");
    }

    public static void shopBlocksHaveAModelForEveryState(GameTestHelper helper) {
        assertModelForEveryState(helper, HarryPotterBlocksInit.SHOP_BOARD.get(), "shop_board", 4 * 19 * 13);
        assertModelForEveryState(helper, HarryPotterBlocksInit.SHOP_SIGN.get(), "shop_sign", 4 * 16);
    }

    private static void assertModelForEveryState(GameTestHelper helper, Block block, String name, int count) {
        JsonObject variants = readAsset("blockstates/" + name + ".json").getAsJsonObject("variants");
        List<BlockState> states = block.getStateDefinition().getPossibleStates();
        helper.assertValueEqual(states.size(), count, "states of " + name);
        for (BlockState state : states) {
            String key = state.getValues().entrySet().stream()
                    .map(entry -> entry.getKey().getName() + "=" + valueName(entry.getKey(), entry.getValue()))
                    .sorted()
                    .collect(Collectors.joining(","));
            helper.assertTrue(variants.has(key), "No model for " + name + " " + key);
            String model = variants.getAsJsonObject(key).get("model").getAsString();
            String path = "models/" + model.substring(model.indexOf(':') + 1) + ".json";
            for (var texture : readAsset(path).getAsJsonObject("textures").entrySet()) {
                String id = texture.getValue().getAsString();
                if (id.startsWith(HarryPotterMod.MODID + ":")) {
                    assertAsset(helper, "textures/" + id.substring(id.indexOf(':') + 1) + ".png");
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> String valueName(Property<T> property, Comparable<?> value) {
        return property.getName((T) value);
    }

    public static void tomOpensTheWallWithoutAWand(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos corner = helper.absolutePos(new BlockPos(0, 60, 0));
        keepLoaded(level, new ChunkPos(corner), 3);
        VillagePubs.PUB.place(level.getStructureManager(), level, level.structureManager(),
                level.getChunkSource().getGenerator(), corner, corner, Rotation.NONE, BoundingBox.infinite(),
                level.getRandom(), LiquidSettings.APPLY_WATERLOGGING, false);
        BoundingBox placed = level.getStructureManager().get(PUB_TEMPLATE).orElseThrow()
                .getBoundingBox(new StructurePlaceSettings(), corner);
        Tom tom = level.getEntitiesOfClass(Tom.class, AABB.of(placed)).get(0);
        BlockPos home = tom.getHome().pos();
        BlockPos key = tom.yardWall();
        helper.assertTrue(key != null, "Tom has no yard wall");
        BlockPos origin = ArchBricksBlock.origin(key, level.getBlockState(key));
        Vec3 front = ArchBricksBlock.inFront(origin, Direction.NORTH);
        new Listener(level).interactOn(tom, InteractionHand.MAIN_HAND);
        long asked = level.getGameTime();

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(level.getBlockState(key).getValue(ArchBricksBlock.FOLDED) > 0,
                        "Tom has not tapped the wall"))
                .thenExecute(() -> {
                    helper.assertTrue(level.getGameTime() - asked < 200, "Tom did not get to the yard in time");
                    assertNear(helper, tom.position(), front, 2.0, "Tom when he tapped the wall");
                })
                .thenExecuteAfter(40, () -> assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN,
                        "after Tom tapped"))
                .thenWaitUntil(() -> assertNear(helper, tom.position(), Vec3.atBottomCenterOf(home), 2.0,
                        "Tom after opening the wall"))
                .thenExecute(() -> {
                    removeToms(helper, home);
                    BlockPos.betweenClosedStream(placed).forEach(pos -> level.setBlock(pos,
                            Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                })
                .thenSucceed();
    }

    public static void tomOpensTheWallWhenHeCannotGetThere(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos home = helper.absolutePos(new BlockPos(1, 44, 1));
        BlockPos origin = buildYard(helper, home);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            level.setBlockAndUpdate(home.relative(side), Blocks.BARRIER.defaultBlockState());
            level.setBlockAndUpdate(home.relative(side).above(), Blocks.BARRIER.defaultBlockState());
        }
        Tom tom = spawnTom(helper, new BlockPos(1, 44, 1));
        new Listener(level).interactOn(tom, InteractionHand.MAIN_HAND);

        helper.startSequence()
                .thenExecuteAfter(150, () -> assertArch(helper, origin, Direction.NORTH, 0, "before ten seconds"))
                .thenExecuteAfter(100, () -> {
                    assertArch(helper, origin, Direction.NORTH, ArchBricksBlock.OPEN, "after ten seconds");
                    assertNear(helper, tom.position(), Vec3.atBottomCenterOf(home), 2.0, "boxed in Tom");
                    removeToms(helper, home);
                })
                .thenSucceed();
    }

    public static void tomIsAtHisBarAfterAReload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos home = helper.absolutePos(new BlockPos(1, 44, 1));
        buildYard(helper, home);
        Tom before = spawnTom(helper, new BlockPos(1, 44, 1));
        new Listener(level).interactOn(before, InteractionHand.MAIN_HAND);
        CompoundTag saved = before.saveWithoutId(new CompoundTag());
        before.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);

        BlockPos yard = home.offset(3, 0, 6);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            level.setBlockAndUpdate(yard.relative(side), Blocks.BARRIER.defaultBlockState());
            level.setBlockAndUpdate(yard.relative(side).above(), Blocks.BARRIER.defaultBlockState());
        }
        Tom after = HarryPotterEntities.TOM.get().create(level);
        after.load(saved);
        after.moveTo(Vec3.atBottomCenterOf(yard));
        level.addFreshEntity(after);

        helper.runAfterDelay(40, () -> {
            boolean alive = after.isAlive();
            Vec3 position = after.position();
            removeToms(helper, home);
            helper.assertTrue(alive, "Tom left after the reload");
            assertNear(helper, position, Vec3.atBottomCenterOf(home), 4.0, "Tom after the reload");
            helper.succeed();
        });
    }

    public static void tomStaysOnHisFloor(GameTestHelper helper) {
        layFloor(helper);
        BlockPos shelf = helper.absolutePos(new BlockPos(3, 2, 2));
        helper.getLevel().setBlockAndUpdate(shelf, Blocks.STONE.defaultBlockState());
        Tom tom = spawnTom(helper, new BlockPos(2, 2, 2));
        BlockPos home = tom.getHome().pos();
        double[] highest = {home.getY()};
        helper.assertTrue(tom.getWalkTargetValue(shelf.above()) < tom.getWalkTargetValue(home),
                "Tom likes a shelf as much as his floor");
        helper.onEachTick(() -> {
            tom.getNavigation().moveTo(shelf.getX() + 0.5, shelf.getY() + 1, shelf.getZ() + 0.5, 0.5);
            highest[0] = Math.max(highest[0], tom.getY());
        });
        helper.runAfterDelay(60, () -> {
            removeToms(helper, home);
            helper.assertTrue(highest[0] < home.getY() + 0.6, "Tom climbed to " + (highest[0] - home.getY()));
            helper.succeed();
        });
    }

    public static void tomComesBackAfterDying(GameTestHelper helper) {
        tomComesBack(helper, tom -> tom.hurt(tom.damageSources().generic(), 1000));
    }

    public static void tomComesBackAfterKillCommand(GameTestHelper helper) {
        tomComesBack(helper, GameTestChecks::killTom);
    }

    public static void tomComesBackAfterRemoval(GameTestHelper helper) {
        tomComesBack(helper, Tom::discard);
    }

    private static void tomComesBack(GameTestHelper helper, Consumer<Tom> remove) {
        ServerLevel level = helper.getLevel();
        layFloor(helper);
        Tom tom = spawnTom(helper, new BlockPos(2, 2, 2));
        BlockPos home = tom.getHome().pos();
        TomReturns returns = TomReturns.of(level);
        returns.cancel(home);
        remove.accept(tom);

        helper.startSequence()
                .thenExecuteAfter(30, () -> {
                    helper.assertTrue(tom.isRemoved(), "Tom is still there");
                    Long due = returns.dueTime(home);
                    helper.assertTrue(due != null, "Tom is not coming back");
                    long left = due - level.getGameTime();
                    helper.assertTrue(left > TomReturns.DELAY - 60 && left <= TomReturns.DELAY,
                            "Tom comes back in " + left + " ticks");
                    returns.cancel(home);
                    returns.schedule(home, level.getGameTime() + 40);
                })
                .thenExecuteAfter(25, () -> helper.assertValueEqual(tomsAt(level, home).size(), 0, "early Toms"))
                .thenExecuteAfter(40, () -> {
                    helper.assertValueEqual(tomsAt(level, home).size(), 1, "Toms after the wait");
                    helper.assertValueEqual(tomsAt(level, home).get(0).getHome().pos(), home, "his home");
                    helper.assertTrue(returns.dueTime(home) == null, "Tom is still due");
                    removeToms(helper, home);
                })
                .thenSucceed();
    }

    private static void killTom(Tom tom) {
        MinecraftServer server = tom.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "kill " + tom.getStringUUID());
    }

    public static void tomReturnsAreSaved(GameTestHelper helper) {
        layFloor(helper);
        Tom tom = spawnTom(helper, new BlockPos(2, 2, 2));
        BlockPos his = tom.getHome().pos();
        tom.discard();
        TomReturns returns = TomReturns.of(helper.getLevel());
        helper.assertTrue(returns.dueTime(his) != null, "Tom is not coming back");
        helper.assertFalse(returns.isDirty(), "A crash now would forget Tom");
        returns.cancel(his);

        BlockPos home = new BlockPos(12, 70, -30);
        Path folder;
        try {
            folder = Files.createTempDirectory("harrypottermod");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        DimensionDataStorage first = savedData(helper, folder);
        TomReturns.of(first).schedule(home, 4321);
        first.save();

        helper.succeedWhen(() -> helper.assertTrue(
                Long.valueOf(4321).equals(TomReturns.of(savedData(helper, folder)).dueTime(home)),
                "The return was not read back"));
    }

    public static void neverTwoToms(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        layFloor(helper);
        Tom first = spawnTom(helper, new BlockPos(2, 2, 2));
        BlockPos home = first.getHome().pos();
        spawnTom(helper, new BlockPos(4, 2, 2)).setHome(GlobalPos.of(level.dimension(), home.east(2)));
        TomReturns returns = TomReturns.of(level);

        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertValueEqual(tomsAt(level, home).size(), 1, "Toms in one pub");
                    helper.assertTrue(returns.dueTime(home) == null && returns.dueTime(home.east(2)) == null,
                            "The extra Tom is coming back");
                    tomsAt(level, home).get(0).setHome(GlobalPos.of(level.dimension(), home));
                    tomsAt(level, home).get(0).discard();
                    Long due = returns.dueTime(home);
                    helper.assertTrue(due != null, "Tom is not coming back");
                    returns.cancel(home);
                    returns.schedule(home, due - 500);
                    spawnTom(helper, new BlockPos(2, 2, 2)).discard();
                    helper.assertValueEqual(returns.dueTime(home), due - 500, "due time after a second death");
                    spawnTom(helper, new BlockPos(3, 2, 2));
                    returns.cancel(home);
                    returns.schedule(home, level.getGameTime());
                })
                .thenExecuteAfter(30, () -> {
                    helper.assertValueEqual(tomsAt(level, home).size(), 1, "Toms after the wait");
                    helper.assertTrue(returns.dueTime(home) == null, "Tom is still due");
                    removeToms(helper, home);
                })
                .thenSucceed();
    }

    public static void tomWaitsForHisChunk(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos home = helper.absolutePos(new BlockPos(0, 2, 0)).offset(16000, 0, 16000);
        TomReturns returns = TomReturns.of(level);
        returns.schedule(home, level.getGameTime());

        helper.runAfterDelay(45, () -> {
            Long due = returns.dueTime(home);
            boolean loaded = level.hasChunk(home.getX() >> 4, home.getZ() >> 4);
            returns.cancel(home);
            helper.assertTrue(due != null, "Tom came back to an unloaded chunk");
            helper.assertFalse(loaded, "Waiting for Tom loaded his chunk");
            helper.succeed();
        });
    }

    public static void tomGivesHints(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos home = helper.absolutePos(new BlockPos(1, 20, 1));
        BlockPos origin = buildYard(helper, home);
        Tom tom = spawnTom(helper, new BlockPos(1, 20, 1));
        Listener player = new Listener(level);
        JsonObject lang = readLang();

        assertTomSays(helper, lang, player, tom, "welcome", "open", "no_wand");
        assertTomSays(helper, lang, player, tom);

        player.getInventory().add(new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
        PlayerJoinHandler.STARTER_SPELLS.forEach(WizardData.get(player).getSpellKnowledge()::learnSpell);
        PlayerLogoutHandler.onPlayerLogout(player);
        assertTomSays(helper, lang, player, tom, "welcome", "wall", "no_spells");

        WizardData.get(player).getSpellKnowledge().learnSpell("protego");
        helper.runAfterDelay(65, () -> {
            level.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
            assertTomSays(helper, lang, player, tom, "welcome_back", "broken", "spells");
            PlayerLogoutHandler.onPlayerLogout(player);
            removeToms(helper, home);
            helper.succeed();
        });
    }

    public static void tomStaysPut(GameTestHelper helper, ServerPlayer player) {
        ServerLevel level = helper.getLevel();
        layFloor(helper);
        Tom tom = spawnTom(helper, new BlockPos(2, 2, 2));
        BlockPos home = tom.getHome().pos();

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LEAD));
        player.interactOn(tom, InteractionHand.MAIN_HAND);
        helper.assertFalse(tom.canBeLeashed() || tom.isLeashed(), "Tom can be put on a lead");
        Boat boat = helper.spawn(EntityType.BOAT, new BlockPos(5, 2, 5));
        helper.assertFalse(tom.startRiding(boat), "Tom can be carried off in a boat");
        boat.discard();
        helper.assertTrue(tom.isPersistenceRequired() && !tom.removeWhenFarAway(10000), "Tom can despawn");
        helper.assertFalse(tom.canUsePortal(false), "Tom can use a portal");

        tom.teleportTo(tom.getX(), tom.getY() + 30, tom.getZ());
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(tom.isAlive() && tom.blockPosition().closerThan(home, 2), "Tom did not go home");
            removeToms(helper, home);
            helper.succeed();
        });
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
        resend(helper, SpellEffectPacket.CODEC, effect(1, "accio", List.of(), 0, 0));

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

    public static void advancementsHaveTextAndIcons(GameTestHelper helper) {
        ServerAdvancementManager manager = helper.getLevel().getServer().getAdvancements();
        JsonObject lang = readLang();
        List<ResourceLocation> before = new ArrayList<>();
        for (WizardAdvancement advancement : WizardAdvancement.values()) {
            AdvancementHolder holder = advancement(helper, advancement);
            ResourceLocation id = holder.id();
            DisplayInfo display = holder.value().display().orElse(null);
            helper.assertTrue(display != null, id + " is not shown");
            helper.assertValueEqual(BuiltInRegistries.ITEM.getKey(display.getIcon().getItem()).getNamespace(),
                    HarryPotterMod.MODID, "namespace of the icon of " + id);
            helper.assertValueEqual(display.getTitle(),
                    (Component) Component.translatable(advancement.titleKey()), "title of " + id);
            helper.assertValueEqual(display.getDescription(),
                    (Component) Component.translatable(advancement.descriptionKey()), "description of " + id);
            helper.assertTrue(lang.has(advancement.titleKey()) && lang.has(advancement.descriptionKey()),
                    id + " has no words");
            int words = lang.get(advancement.titleKey()).getAsString().split(" ").length;
            helper.assertTrue(words >= 2 && words <= 5, id + " has a title of " + words + " words");
            boolean root = advancement == WizardAdvancement.ROOT;
            helper.assertValueEqual(holder.value().parent().isEmpty(), root, id + " starting the tree");
            helper.assertValueEqual(display.getBackground().isPresent(), root, id + " having the background");
            holder.value().parent().ifPresent(parent -> helper.assertTrue(before.contains(parent),
                    id + " comes before its parent in the list"));
            helper.assertValueEqual(display.isHidden(), advancement == WizardAdvancement.KILLING_CURSE,
                    id + " being hidden");
            boolean rewarded = display.getType() != AdvancementType.TASK
                    && advancement != WizardAdvancement.KILLING_CURSE;
            helper.assertValueEqual(holder.value().rewards().experience() > 0, rewarded, id + " giving experience");
            before.add(id);
        }
        helper.assertValueEqual((int) manager.getAllAdvancements().stream()
                .filter(holder -> holder.id().getNamespace().equals(HarryPotterMod.MODID)
                        && holder.id().getPath().startsWith("wizard/"))
                .count(), before.size(), "advancements in the tab");
    }

    public static void advancementsComeFromTheSpellThatWorked(GameTestHelper helper) {
        for (Spell spell : List.of(SpellRegistry.LUMOS, SpellRegistry.NOX, SpellRegistry.ACCIO,
                SpellRegistry.STUPEFY, SpellRegistry.LUMOS_SOLEM, SpellRegistry.AVADA_KEDAVRA)) {
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), spell.getName());
            Husk target = spawnTarget(helper);
            ItemEntity item = dropItem(helper);
            useWand(helper, player);

            EnumSet<WizardAdvancement> expected = EnumSet.of(WizardAdvancement.FIRST_SPELL);
            if (spell == SpellRegistry.LUMOS) {
                expected.add(WizardAdvancement.LUMOS);
            } else if (spell == SpellRegistry.ACCIO) {
                expected.add(WizardAdvancement.ACCIO);
            } else if (spell == SpellRegistry.STUPEFY) {
                expected.add(WizardAdvancement.STUPEFY);
            } else if (spell == SpellRegistry.LUMOS_SOLEM) {
                expected.add(WizardAdvancement.LUMOS_SOLEM);
            } else if (spell == SpellRegistry.AVADA_KEDAVRA) {
                expected.add(WizardAdvancement.KILLING_CURSE);
            }
            assertEarned(helper, player, expected, "after casting " + spell.getName());

            helper.getLevel().getEntitiesOfClass(AvadaKedavraEntity.class, player.getBoundingBox().inflate(4))
                    .forEach(Entity::discard);
            target.discard();
            item.discard();
            leave(player);
        }
    }

    public static void failedSpellsEarnNothing(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        EnumSet<WizardAdvancement> nothing = EnumSet.noneOf(WizardAdvancement.class);
        for (String spell : List.of("accio", "stupefy")) {
            aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), spell);
            player.moveTo(player.getX(), player.getY() + 60, player.getZ());
            useWand(helper, player);
            assertEarned(helper, player, nothing, "after " + spell + " found nothing");
        }
        aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "lumos").getSpellKnowledge().forgetSpell("lumos");
        useWand(helper, player);
        assertEarned(helper, player, nothing, "after a spell that was not learned");

        aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "lumos_solem");
        player.moveTo(player.getX(), player.getY() + 60, player.getZ());
        useWand(helper, player);
        assertEarned(helper, player, EnumSet.of(WizardAdvancement.FIRST_SPELL),
                "after Lumos Solem with no undead near");
        Mob piglin = helper.spawnWithNoFreeWill(EntityType.ZOMBIFIED_PIGLIN, new BlockPos(1, 2, 1));
        piglin.moveTo(player.getX() + 1, player.getY(), player.getZ());
        aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "lumos_solem");
        useWand(helper, player);
        assertEarned(helper, player, EnumSet.of(WizardAdvancement.FIRST_SPELL),
                "after Lumos Solem on something that cannot burn");
        piglin.discard();
        leave(player);

        ServerPlayer watcher = helper.makeMockServerPlayerInLevel();
        watcher.setGameMode(GameType.SPECTATOR);
        WizardProgress.spellCast(watcher, "lumos");
        WizardProgress.moment(watcher, WizardProgress.WON_DUEL);
        SpellKnowledgeHelper.learnSpell(watcher, "accio");
        SpellKnowledgeHelper.learnSpell(watcher, "stupefy");
        SpellKnowledgeHelper.learnSpell(watcher, "protego");
        SpellKnowledgeHelper.learnSpell(watcher, "incendio");
        SpellKnowledgeHelper.learnSpell(watcher, "episkey");
        assertEarned(helper, watcher, nothing, "as a spectator");
        leave(watcher);
    }

    public static void advancementsForLearningSpells(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        SpellKnowledgeCapability known = knownOnly(player, "lumos", "nox");
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get()));
        useWand(helper, player);
        EnumSet<WizardAdvancement> expected = EnumSet.of(WizardAdvancement.SPELL_BOOK);
        assertEarned(helper, player, expected, "after reading a spell book");

        SpellKnowledgeHelper.learnSpell(player, "stupefy");
        assertEarned(helper, player, expected, "knowing 4 spells");
        MinecraftServer server = player.server;
        server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(2),
                "spell learn protego");
        helper.assertValueEqual(known.getKnownSpells().size(), 5, "spells known");
        expected.add(WizardAdvancement.FIVE_SPELLS);
        assertEarned(helper, player, expected, "after learning a fifth spell by command");
        leave(player);
    }

    public static void savedSpellsCountWhenJoining(GameTestHelper helper) {
        for (int spells : new int[]{4, 5}) {
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            SpellKnowledgeCapability known = knownOnly(player, "lumos", "nox", "accio", "stupefy");
            if (spells == 5) {
                known.learnSpell("protego");
            }
            EnumSet<WizardAdvancement> expected = EnumSet.noneOf(WizardAdvancement.class);
            assertEarned(helper, player, expected, "before joining");

            PlayerJoinHandler.onPlayerLogin(player);
            look(player);

            if (spells == 5) {
                expected.add(WizardAdvancement.FIVE_SPELLS);
            }
            assertEarned(helper, player, expected, "after joining with " + spells + " saved spells");
            leave(player);
        }
    }

    public static void winningADuelIsAnAdvancement(GameTestHelper helper) {
        ServerPlayer winner = helper.makeMockServerPlayerInLevel();
        ServerPlayer loser = helper.makeMockServerPlayerInLevel();
        WizardStatsHelper.startDuel(winner, loser);

        loser.die(loser.damageSources().magic());

        assertEarned(helper, winner, EnumSet.of(WizardAdvancement.DUEL), "after winning");
        assertEarned(helper, loser, EnumSet.noneOf(WizardAdvancement.class), "after losing");
        leave(winner);
        leave(loser);
    }

    public static void advancementsForTheHandbookAndWands(GameTestHelper helper) {
        ServerPlayer player = traveller(helper);
        player.initInventoryMenu();
        helper.assertFalse(earned(player, helper, WizardAdvancement.ROOT), "The tab started with no handbook");

        holdAlso(player, HarryPotterItemsInit.WIZARDS_HANDBOOK.get());
        helper.assertTrue(earned(player, helper, WizardAdvancement.ROOT), "The handbook did not start the tab");
        holdAlso(player, HarryPotterItemsInit.BASIC_WAND.get());
        assertEarned(helper, player, EnumSet.noneOf(WizardAdvancement.class), "with the Basic Wand");
        holdAlso(player, HarryPotterItemsInit.PHOENIX_WAND.get());
        assertEarned(helper, player, EnumSet.of(WizardAdvancement.SECOND_WAND), "with a Phoenix Feather Wand");
        holdAlso(player, HarryPotterItemsInit.DRAGON_WAND.get());
        assertEarned(helper, player, EnumSet.of(WizardAdvancement.SECOND_WAND, WizardAdvancement.STRONG_WAND),
                "with a Dragon Heartstring Wand");
    }

    public static void shoppingIsAnAdvancement(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        EnumSet<WizardAdvancement> expected = EnumSet.noneOf(WizardAdvancement.class);
        Wizard scribbulus = keeperOf(helper, ShopName.SCRIBBULUS);
        helper.getLevel().addFreshEntity(scribbulus);
        player.moveTo(scribbulus.position());
        player.interactOn(scribbulus, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.containerMenu instanceof MerchantMenu, "The keeper does not trade");
        MerchantMenu menu = (MerchantMenu) player.containerMenu;
        menu.getSlot(0).set(new ItemStack(Items.EMERALD, 64));
        helper.assertFalse(menu.quickMoveStack(player, 2).isEmpty(), "Nothing could be bought");
        player.closeContainer();
        scribbulus.discard();
        helper.assertValueEqual(shopsBoughtIn(helper, player), Set.of("scribbulus"), "shops after buying at one");

        for (int i = 0; i < 5; i++) {
            buy(player, scribbulus);
        }
        assertEarned(helper, player, expected, "after buying 5 times at one shop");

        Wizard shopper = HarryPotterEntities.WIZARD.get().create(helper.getLevel());
        buy(player, shopper);
        buy(player, shopVillager(helper, UUID.randomUUID()));
        helper.assertValueEqual(shopsBoughtIn(helper, player), Set.of("scribbulus"),
                "shops after buying from a shopper and a villager");

        buy(player, shopVillager(helper, DiagonAlley.OLLIVANDER));
        expected.add(WizardAdvancement.OLLIVANDER);
        assertEarned(helper, player, expected, "after buying from Mr. Ollivander");

        List<ShopName> others = new ArrayList<>(WizardProgress.shops());
        others.removeAll(List.of(ShopName.SCRIBBULUS, ShopName.OLLIVANDERS));
        helper.assertValueEqual(others.size(), 14, "other shops");
        for (int i = 0; i < others.size(); i++) {
            assertEarned(helper, player, expected, "after buying in " + (i + 2) + " shops");
            buy(player, keeperOf(helper, others.get(i)));
            if (i + 3 >= 5) {
                expected.add(WizardAdvancement.FIVE_SHOPS);
            }
        }
        expected.add(WizardAdvancement.EVERY_SHOP);
        assertEarned(helper, player, expected, "after buying in every shop");
        leave(player);
    }

    public static void theLeakyCauldronIsAnAdvancement(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos corner = helper.absolutePos(new BlockPos(0, 90, 0));
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        EnumSet<WizardAdvancement> expected = EnumSet.noneOf(WizardAdvancement.class);
        Structure village = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
                .getOrThrow(BuiltinStructures.VILLAGE_PLAINS);
        StructurePoolElement house = StructurePoolElement.single("minecraft:village/plains/houses/plains_small_house_1")
                .apply(StructureTemplatePool.Projection.RIGID);

        BoundingBox inHouse = buildInVillage(level, village, house, corner);
        player.moveTo(Vec3.atBottomCenterOf(inHouse.getCenter()));
        look(player);
        assertEarned(helper, player, expected, "in a village house");

        BoundingBox inPub = buildInVillage(level, village, VillagePubs.PUB, corner);
        player.moveTo(Vec3.atBottomCenterOf(inPub.getCenter().atY(inPub.maxY() + 1)));
        look(player);
        assertEarned(helper, player, expected, "above the Leaky Cauldron");

        player.moveTo(Vec3.atBottomCenterOf(inPub.getCenter()));
        look(player);
        expected.add(WizardAdvancement.LEAKY_CAULDRON);
        assertEarned(helper, player, expected, "in a saved and loaded Leaky Cauldron");

        level.getChunk(inPub.getCenter()).setStartForStructure(village, StructureStart.INVALID_START);
        leave(player);
    }

    public static void tomAndTheWallAreAdvancements(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos home = helper.absolutePos(new BlockPos(1, 74, 1));
        BlockPos origin = buildYard(helper, home);
        Tom tom = spawnTom(helper, new BlockPos(1, 74, 1));
        ServerPlayer wandless = helper.makeMockServerPlayerInLevel();
        wandless.getInventory().clearContent();
        ServerPlayer tapper = helper.makeMockServerPlayerInLevel();
        assertEarned(helper, wandless, EnumSet.noneOf(WizardAdvancement.class), "before meeting Tom");

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(tom.tickCount > 0, "Tom has not started moving"))
                .thenExecute(() -> {
                    wandless.interactOn(tom, InteractionHand.MAIN_HAND);
                    assertEarned(helper, wandless, EnumSet.of(WizardAdvancement.TOM), "after asking Tom");
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        folded(level, origin, Direction.NORTH, ArchBricksBlock.Cell.CENTRE) > 0,
                        "Tom has not opened the wall: age " + tom.tickCount + ", removed " + tom.getRemovalReason()
                                + ", at " + tom.position() + ", wall " + tom.yardWall()))
                .thenExecute(() -> {
                    assertEarned(helper, wandless, EnumSet.of(WizardAdvancement.TOM, WizardAdvancement.OPEN_WALL),
                            "after Tom opened the wall");
                    assertEarned(helper, tapper, EnumSet.noneOf(WizardAdvancement.class), "without asking Tom");
                    tapper.setGameMode(GameType.SURVIVAL);
                    tapper.setItemInHand(InteractionHand.MAIN_HAND,
                            new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
                    BlockPos key = ArchBricksBlock.cellPos(origin, Direction.NORTH, ArchBricksBlock.Cell.KEY_RIGHT);
                    tapper.gameMode.useItemOn(tapper, level, tapper.getMainHandItem(), InteractionHand.MAIN_HAND,
                            new BlockHitResult(Vec3.atCenterOf(key), Direction.NORTH, key, false));
                    assertEarned(helper, tapper, EnumSet.of(WizardAdvancement.OPEN_WALL), "after tapping the wall");
                    removeToms(helper, home);
                    leave(wandless);
                    leave(tapper);
                })
                .thenSucceed();
    }

    public static void arrivingInDiagonAlleyIsAnAdvancement(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        assertEarned(helper, player, EnumSet.noneOf(WizardAdvancement.class), "before going");

        player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "diagonalley");

        boolean arrived = DiagonAlley.isInside(player);
        leave(player);
        helper.assertTrue(arrived, "/diagonalley did not take the player there");
        assertEarned(helper, player, EnumSet.of(WizardAdvancement.DIAGON_ALLEY), "after arriving");
    }

    private static AdvancementHolder advancement(GameTestHelper helper, WizardAdvancement advancement) {
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(advancement.id());
        if (holder == null) {
            throw new GameTestAssertException(advancement.id() + " did not load");
        }
        return holder;
    }

    private static boolean earned(ServerPlayer player, GameTestHelper helper, WizardAdvancement advancement) {
        return player.getAdvancements().getOrStartProgress(advancement(helper, advancement)).isDone();
    }

    private static void assertEarned(GameTestHelper helper, ServerPlayer player,
                                     Set<WizardAdvancement> expected, String when) {
        EnumSet<WizardAdvancement> done = EnumSet.allOf(WizardAdvancement.class);
        done.removeIf(advancement -> advancement == WizardAdvancement.ROOT || !earned(player, helper, advancement));
        helper.assertValueEqual(done.toString(), expected.toString(), "advancements " + when);
    }

    private static SpellKnowledgeCapability knownOnly(ServerPlayer player, String... spells) {
        SpellKnowledgeCapability known = WizardData.get(player).getSpellKnowledge();
        known.clearSpells();
        for (String spell : spells) {
            known.learnSpell(spell);
        }
        return known;
    }

    private static void holdAlso(ServerPlayer player, Item item) {
        player.getInventory().add(new ItemStack(item));
        player.inventoryMenu.broadcastChanges();
    }

    private static Wizard keeperOf(GameTestHelper helper, ShopName shop) {
        Wizard keeper = HarryPotterEntities.WIZARD.get().create(helper.getLevel());
        keeper.keepShop(shop);
        Vec3 spot = helper.absoluteVec(new Vec3(1.5, 2, 1.5));
        keeper.moveTo(spot.x, spot.y, spot.z, 0, 0);
        return keeper;
    }

    private static Villager shopVillager(GameTestHelper helper, UUID id) {
        Villager villager = EntityType.VILLAGER.create(helper.getLevel());
        villager.setUUID(id);
        Vec3 spot = helper.absoluteVec(new Vec3(1.5, 2, 1.5));
        villager.moveTo(spot.x, spot.y, spot.z, 0, 0);
        return villager;
    }

    private static void buy(ServerPlayer player, AbstractVillager seller) {
        seller.setTradingPlayer(player);
        seller.notifyTrade(new MerchantOffer(new ItemCost(Items.EMERALD), new ItemStack(Items.PAPER), 16, 0, 0));
        seller.setTradingPlayer(null);
    }

    private static Set<String> shopsBoughtIn(GameTestHelper helper, ServerPlayer player) {
        AdvancementHolder everyShop = advancement(helper, WizardAdvancement.EVERY_SHOP);
        Set<String> shops = new HashSet<>();
        player.getAdvancements().getOrStartProgress(everyShop).getCompletedCriteria().forEach(shops::add);
        return shops;
    }

    private static BoundingBox buildInVillage(ServerLevel level, Structure village, StructurePoolElement element,
                                              BlockPos corner) {
        BoundingBox box = element.getBoundingBox(level.getStructureManager(), corner, Rotation.NONE);
        ChunkPos chunk = new ChunkPos(box.getCenter());
        StructurePieceSerializationContext context = StructurePieceSerializationContext.fromLevel(level);
        CompoundTag saved = new StructureStart(village, chunk, 0, new PiecesContainer(List.of(
                new PoolElementStructurePiece(level.getStructureManager(), element, corner, 0, Rotation.NONE, box,
                        LiquidSettings.APPLY_WATERLOGGING)))).createTag(context, chunk);
        level.getChunk(chunk.x, chunk.z)
                .setStartForStructure(village, StructureStart.loadStaticStart(context, saved, level.getSeed()));
        level.getChunk(chunk.x, chunk.z).addReferenceForStructure(village, chunk.toLong());
        return box;
    }

    private static void look(ServerPlayer player) {
        player.tickCount = 20;
        PlayerTickHandler.onPlayerTick(player);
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

    public static void diagonAlleyIsBuiltOnce(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsLoaded(helper, alley).thenExecute(() -> {
            DiagonAlleySite.of(alley).setBuiltVersion(0);
            ServerPlayer first = traveller(helper);
            ServerPlayer second = traveller(helper);

            helper.assertTrue(DiagonAlley.enter(first, WayBack.of(first)), "The first player could not go in");
            helper.assertTrue(DiagonAlley.enter(second, WayBack.of(second)), "The second player could not go in");

            helper.assertTrue(DiagonAlley.isInside(first) && DiagonAlley.isInside(second), "A player did not arrive");
            helper.assertValueEqual(DiagonAlleySite.of(alley).builtVersion(), DiagonAlley.BUILD_VERSION,
                    "built version");
            assertOneOllivander(helper, alley);
            assertStreetAsDesigned(helper, alley);
            helper.assertFalse(alley.noBlockCollision(null, first.getBoundingBox().move(0, -0.5, 0)),
                    "The first player arrived over nothing");

            BlockPos mark = new BlockPos(0, 70, 0);
            alley.setBlockAndUpdate(mark, Blocks.GOLD_BLOCK.defaultBlockState());
            DiagonAlley.build(alley);
            helper.assertTrue(alley.getBlockState(mark).is(Blocks.GOLD_BLOCK), "The street was built twice");

            alley.setBlockAndUpdate(mark, Blocks.AIR.defaultBlockState());
            sendAway(first, second);
        }).thenSucceed();
    }

    public static void diagonAlleyMatchesItsStreetFile(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        rebuild(alley);
        AlleyLayout layout = layout(alley);
        assertStreetAsDesigned(helper, alley);

        helper.assertFalse(layout.shops().isEmpty(), "There are no shops");
        for (AlleyLayout.Shop shop : layout.shops()) {
            helper.assertTrue(alley.getBlockState(shop.door()).getBlock() instanceof DoorBlock
                            && alley.getBlockState(shop.door().above()).getBlock() instanceof DoorBlock,
                    shop.name() + " has no door");
            BlockPos keeper = shop.counter().cell();
            helper.assertTrue(isOpenSpace(alley, keeper) && isOpenSpace(alley, keeper.above()),
                    "No room behind the counter of " + shop.name());
            helper.assertFalse(isOpenSpace(alley, keeper.relative(shop.counter().facing())),
                    shop.name() + " has no counter");
        }
        BoundingBox box = layout.ollivander().box();
        BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
                .forEach(pos -> helper.assertTrue(isOpenSpace(alley, pos),
                        "Mr. Ollivander's place is blocked at " + pos.toShortString()));
        helper.assertFalse(isOpenSpace(alley, layout.arrival().below()), "Players arrive over nothing");
    }

    public static void diagonAlleyIsBuiltAgainAfterAHalfBuild(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsLoaded(helper, alley).thenExecute(() -> {
            rebuild(alley);
            List<BlockState> finished = streetBlocks(alley);
            AlleyLayout layout = layout(alley);
            BoundingBox bounds = layout.bounds();
            DiagonAlleySite site = DiagonAlleySite.of(alley);

            site.setBuiltVersion(1);
            boolean crashed = false;
            try {
                DiagonAlley.build(alley, () -> {
                    throw new Crash();
                });
            } catch (Crash e) {
                crashed = true;
            }
            helper.assertTrue(crashed, "The build did not stop before the mark");
            helper.assertValueEqual(site.builtVersion(), 1, "built version after a crash");

            BlockPos.betweenClosed(bounds.minX(), bounds.minY(), (bounds.minZ() + bounds.maxZ()) / 2,
                    bounds.maxX(), bounds.maxY(), bounds.maxZ())
                    .forEach(pos -> alley.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS
                            | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS));
            alley.setBlockAndUpdate(new BlockPos(0, 70, 0), Blocks.GOLD_BLOCK.defaultBlockState());
            ItemEntity diamond = new ItemEntity(alley, 0.5, 65, 0.5, new ItemStack(Items.DIAMOND));
            alley.addFreshEntity(diamond);

            DiagonAlley.replaceOldStreet(alley.getServer());

            helper.assertTrue(streetBlocks(alley).equals(finished), "The street differs after a half finished build");
            helper.assertValueEqual(site.builtVersion(), DiagonAlley.BUILD_VERSION, "built version");
            helper.assertTrue(!diamond.isRemoved() && diamond.position().distanceTo(layout.arrivalSpot()) < 0.5,
                    "An item was not moved to the arch: " + diamond.position());
            assertOneOllivander(helper, alley);
            diamond.discard();

            BlockPos floor = layout.arrival().below();
            BlockPos built = new BlockPos(0, 75, 0);
            alley.setBlock(floor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            alley.setBlockAndUpdate(built, Blocks.GOLD_BLOCK.defaultBlockState());
            DiagonAlley.build(alley);
            helper.assertTrue(alley.getBlockState(floor).isAir() && alley.getBlockState(built).is(Blocks.GOLD_BLOCK),
                    "A street marked as built was built again");
            rebuild(alley);
        }).thenSucceed();
    }

    public static void diagonAlleyReplacesTheOldStreet(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        onceTheStreetIsLoaded(helper, alley).thenExecute(() -> {
            AlleyLayout layout = layout(alley);
            DiagonAlleySite site = DiagonAlleySite.of(alley);
            ServerPlayer player = traveller(helper);
            DiagonAlley.enter(player, WayBack.of(player));

            site.setBuiltVersion(0);
            DiagonAlley.replaceOldStreet(server);
            helper.assertValueEqual(site.builtVersion(), 0, "built version of a street nobody has been in");

            var old = DiagonAlleyStructure.DiagonAlleyPiece.hidden(new BlockPos(0, 64, 0), DiagonAlley.OLLIVANDER);
            old.postProcess(alley, alley.structureManager(), alley.getChunkSource().getGenerator(),
                    RandomSource.create(0), old.getBoundingBox(), new ChunkPos(0, 0), new BlockPos(0, 64, 0));
            BlockPos oldBarrier = new BlockPos(25, 84, 0);
            alley.setBlockAndUpdate(oldBarrier, Blocks.BARRIER.defaultBlockState());
            BlockPos chest = new BlockPos(-22, 65, -34);
            alley.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
            ((ChestBlockEntity) alley.getBlockEntity(chest)).setItem(0, new ItemStack(Items.EMERALD));
            BlockPos shulker = chest.above(2);
            alley.setBlockAndUpdate(shulker, Blocks.SHULKER_BOX.defaultBlockState());
            ((ShulkerBoxBlockEntity) alley.getBlockEntity(shulker)).setItem(0, new ItemStack(Items.NETHER_STAR));
            ItemEntity diamond = new ItemEntity(alley, 20.5, 65, -35.5, new ItemStack(Items.DIAMOND));
            alley.addFreshEntity(diamond);
            Villager ollivander = (Villager) alley.getEntity(DiagonAlley.OLLIVANDER);
            Component name = ollivander.getCustomName();
            int xp = ollivander.getVillagerXp();
            ollivander.setVillagerXp(77);
            ollivander.setCustomName(Component.literal("Garrick"));
            MerchantOffers offers = ollivander.getOffers();
            ItemStack firstOffer = offers.get(0).getResult().copy();
            BlockPos oldShop = old.ollivanderPos();
            ollivander.teleportTo(oldShop.getX() + 0.5, oldShop.getY(), oldShop.getZ() + 0.5);
            player.moveTo(0.5, 65, -37.5);

            site.setBuiltVersion(1);
            DiagonAlley.replaceOldStreet(server);

            helper.assertValueEqual(site.builtVersion(), DiagonAlley.BUILD_VERSION, "built version");
            assertStreetAsDesigned(helper, alley);
            BlockPos.betweenClosed(-25, 59, -41, 25, 84, layout.bounds().minZ() - 2)
                    .forEach(pos -> helper.assertTrue(alley.getBlockState(pos).isAir(),
                            "The old street is left at " + pos.toShortString()));
            helper.assertTrue(alley.getBlockState(oldBarrier).isAir(), "An old edge is left");
            assertNear(helper, player.position(), layout.arrivalSpot(), "for a player inside");
            assertOneOllivander(helper, alley);
            helper.assertTrue(alley.getEntity(DiagonAlley.OLLIVANDER) == ollivander, "Mr. Ollivander was replaced");
            assertAtHome(helper, ollivander);
            helper.assertValueEqual(ollivander.getVillagerXp(), 77, "his experience");
            helper.assertValueEqual(ollivander.getCustomName().getString(), "Garrick", "his name");
            helper.assertTrue(ItemStack.matches(ollivander.getOffers().get(0).getResult(), firstOffer),
                    "His trades changed");
            helper.assertTrue(!diamond.isRemoved() && diamond.position().distanceTo(layout.arrivalSpot()) < 0.5,
                    "A dropped item was not moved to the arch: " + diamond.position());
            List<ItemEntity> emeralds = alley.getEntitiesOfClass(ItemEntity.class,
                    AABB.ofSize(layout.arrivalSpot(), 1, 1, 1), item -> item.getItem().is(Items.EMERALD));
            helper.assertFalse(emeralds.isEmpty(), "What was in a chest is gone");
            List<ItemEntity> boxes = alley.getEntitiesOfClass(ItemEntity.class,
                    AABB.ofSize(layout.arrivalSpot(), 1, 1, 1), item -> item.getItem().is(Items.SHULKER_BOX));
            helper.assertValueEqual(boxes.size(), 1, "shulker boxes at the arch");
            helper.assertTrue(boxes.get(0).getItem().getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                    .copyOne().is(Items.NETHER_STAR), "What was in a shulker box is gone");

            BlockPos mark = new BlockPos(0, 70, 0);
            alley.setBlockAndUpdate(mark, Blocks.GOLD_BLOCK.defaultBlockState());
            DiagonAlley.replaceOldStreet(server);
            helper.assertTrue(alley.getBlockState(mark).is(Blocks.GOLD_BLOCK), "The new street was replaced");

            alley.setBlockAndUpdate(mark, Blocks.AIR.defaultBlockState());
            diamond.discard();
            emeralds.forEach(Entity::discard);
            boxes.forEach(Entity::discard);
            ollivander.setVillagerXp(xp);
            ollivander.setCustomName(name);
            sendAway(player);
        }).thenSucceed();
    }

    public static void diagonAlleyMovesAPlayerWhoLoggedOutInTheOldStreet(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        DiagonAlley.build(alley);
        Vec3 arrival = layout(alley).arrivalSpot();
        ServerPlayer player = traveller(helper);
        DiagonAlley.enter(player, WayBack.of(player));
        helper.assertValueEqual(WizardData.get(player).getStreetVersion(), DiagonAlley.BUILD_VERSION,
                "street of a player who went in");

        player.moveTo(0.5, 65, -37.5);
        CompoundTag old = player.saveWithoutId(new CompoundTag());
        old.getCompound(HarryPotterMod.MODID).remove("street_version");
        player.load(old);
        helper.assertValueEqual(WizardData.get(player).getStreetVersion(), 1, "street of an old save");

        PlayerJoinHandler.onPlayerLogin(player);
        assertNear(helper, player.position(), arrival, "after logging out in the old street");

        Pig mount = new Pig(EntityType.PIG, alley);
        mount.moveTo(0.5, 65, 5.5);
        alley.addFreshEntity(mount);
        player.moveTo(0.5, 65, 5.5);
        player.startRiding(mount, true);
        PlayerTickHandler.onPlayerTick(player);
        assertNear(helper, player.position(), arrival, "after logging out on a mount");
        assertNear(helper, mount.position(), arrival, "for the mount");
        mount.discard();

        ServerPlayer loaded = traveller(helper);
        ServerPlayer respawned = traveller(helper);
        loaded.load(player.saveWithoutId(new CompoundTag()));
        respawned.restoreFrom(player, false);
        helper.assertValueEqual(WizardData.get(loaded).getStreetVersion(), DiagonAlley.BUILD_VERSION,
                "saved street");
        helper.assertValueEqual(WizardData.get(respawned).getStreetVersion(), DiagonAlley.BUILD_VERSION,
                "street after death");

        player.moveTo(0.5, 65, 0.5);
        PlayerJoinHandler.onPlayerLogin(player);
        assertNear(helper, player.position(), new Vec3(0.5, 65, 0.5), "after logging out in this street");

        WizardData.get(player).setStreetVersion(1);
        PlayerTickHandler.onPlayerTick(player);
        helper.assertValueEqual(WizardData.get(player).getStreetVersion(), DiagonAlley.BUILD_VERSION,
                "street of a player standing in it");
        sendAway(player);
    }

    public static void diagonAlleyNamesItsShops(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        rebuild(alley);
        JsonObject street = streetFile(alley);

        JsonArray shops = street.getAsJsonArray("shops");
        helper.assertValueEqual(shops.size(), 16, "shops");
        for (JsonElement entry : shops) {
            JsonObject shop = entry.getAsJsonObject();
            String name = shop.get("name").getAsString();
            String slug = name.toLowerCase(Locale.ROOT).replace("'", "").replace("&", "and").replace(' ', '_');
            JsonObject board = shop.getAsJsonObject("board");
            Direction facing = Direction.byName(board.get("facing").getAsString());
            assertBoard(helper, alley, board.getAsJsonArray("cells"), facing, slug);
            BlockState sign = alley.getBlockState(cellOf(shop.getAsJsonArray("sign")));
            helper.assertTrue(sign.is(HarryPotterBlocksInit.SHOP_SIGN.get())
                    && sign.getValue(ShopSignBlock.FACING) == facing
                    && sign.getValue(ShopSignBlock.SHOP).getSerializedName().equals(slug), name + " has " + sign);
        }

        JsonObject panel = street.getAsJsonObject("bank_panel");
        Direction facing = Direction.byName(panel.get("facing").getAsString());
        JsonArray cells = panel.getAsJsonArray("cells");
        helper.assertValueEqual(cells.size(), 27, "cells of the bank panel");
        List<String> rows = List.of("gringotts_top", "gringotts_middle", "gringotts_bottom");
        for (int row = 0; row < rows.size(); row++) {
            JsonArray line = new JsonArray();
            for (int part = 0; part < 9; part++) {
                line.add(cells.get(row * 9 + part));
            }
            assertBoard(helper, alley, line, facing, rows.get(row));
            helper.assertValueEqual(cellOf(line.get(0).getAsJsonArray()).getY(),
                    cellOf(cells.get(0).getAsJsonArray()).getY() - row, "height of " + rows.get(row));
        }
    }

    private static void assertBoard(GameTestHelper helper, ServerLevel alley, JsonArray cells, Direction facing,
                                    String slug) {
        BlockPos first = cellOf(cells.get(0).getAsJsonArray());
        for (int part = 0; part < cells.size(); part++) {
            BlockPos pos = cellOf(cells.get(part).getAsJsonArray());
            helper.assertValueEqual(pos, first.relative(facing.getCounterClockWise(), part),
                    "part " + part + " of " + slug);
            BlockState state = alley.getBlockState(pos);
            helper.assertTrue(state.is(HarryPotterBlocksInit.SHOP_BOARD.get())
                    && state.getValue(ShopBoardBlock.FACING) == facing
                    && state.getValue(ShopBoardBlock.PART) == part
                    && state.getValue(ShopBoardBlock.SHOP).getSerializedName().equals(slug),
                    "Part " + part + " of " + slug + " is " + state);
        }
    }

    private static BlockPos cellOf(JsonArray cell) {
        return new BlockPos(cell.get(0).getAsInt(), cell.get(1).getAsInt(), cell.get(2).getAsInt());
    }

    private static JsonObject streetFile(ServerLevel level) {
        try (Reader reader = level.getServer().getResourceManager().openAsReader(AlleyLayout.FILE)) {
            return GsonHelper.parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void diagonAlleyStaysAsBuilt(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ChunkPos middle = DiagonAlley.middleChunk(alley.getServer());
        int radius = DiagonAlley.chunkRadius(alley.getServer()) + 2;
        onceTheStreetIsLoaded(helper, alley)
                .thenExecute(() -> {
                    keepLoaded(alley, middle, radius);
                    rebuild(alley);
                })
                .thenIdle(60)
                .thenExecute(() -> {
                    assertStreetAsDesigned(helper, alley);
                    alley.getChunkSource().removeRegionTicket(TicketType.START, middle, radius, Unit.INSTANCE);
                })
                .thenSucceed();
    }

    public static void diagonAlleyKeepsItsStreetWhenAReloadBreaksIt(GameTestHelper helper) {
        AlleyLayout street = layout(helper.getLevel());
        helper.assertTrue(AlleyLayout.of(ResourceManager.Empty.INSTANCE) == street, "The street was forgotten");
        helper.assertTrue(layout(helper.getLevel()).equals(street), "The street was not read again");
        helper.succeed();
    }

    public static void diagonAlleyFindsMrOllivanderInAnUnloadedChunk(GameTestHelper helper) {
        keepSpawnLoaded(helper.getLevel());
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        ChunkPos middle = DiagonAlley.middleChunk(server);
        int radius = DiagonAlley.chunkRadius(server);
        ChunkPos shop = new ChunkPos(layout(alley).ollivander().cell());
        onceTheStreetIsLoaded(helper, alley)
                .thenExecute(() -> {
                    ((Villager) alley.getEntity(DiagonAlley.OLLIVANDER)).setVillagerXp(77);
                    letTheStreetGo(alley);
                })
                .thenWaitUntil(() -> helper.assertTrue(!alley.areEntitiesLoaded(shop.toLong())
                        && alley.getEntity(DiagonAlley.OLLIVANDER) == null, "His chunk is still loaded"))
                .thenExecute(() -> {
                    DiagonAlleySite.of(alley).setBuiltVersion(1);
                    DiagonAlley.replaceOldStreet(server);
                })
                .thenWaitUntil(() -> helper.assertTrue(alley.getEntity(DiagonAlley.OLLIVANDER) != null
                        && !DiagonAlleySite.of(alley).isSortingStrays(), "He did not come back"))
                .thenExecute(() -> {
                    Villager ollivander = (Villager) alley.getEntity(DiagonAlley.OLLIVANDER);
                    helper.assertValueEqual(ollivander.getVillagerXp(), 77, "his experience");
                    assertOneOllivander(helper, alley);
                    helper.assertTrue(AABB.of(layout(alley).ollivander().box()).contains(ollivander.position()),
                            "Mr. Ollivander is not in his shop: " + ollivander.position());
                    ollivander.setVillagerXp(0);
                    keepLoaded(alley, middle, radius);
                })
                .thenSucceed();
    }

    public static void diagonAlleyHasAnArchWallAndClosedEdges(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        rebuild(alley);
        AlleyLayout layout = layout(alley);
        BlockPos arch = layout.arch().cell();
        Direction facing = layout.arch().facing();

        for (int x = -5; x <= 5; x++) {
            for (int y = 0; y < 5; y++) {
                BlockPos pos = arch.relative(facing.getClockWise(), x).above(y);
                boolean opening = Math.abs(x) <= 1 && y < 3;
                BlockState state = alley.getBlockState(pos);
                helper.assertTrue(opening ? state.is(arch()) && ArchBricksBlock.isOpen(state)
                                && state.getValue(ArchBricksBlock.FACING) == facing
                                && ArchBricksBlock.origin(pos, state).equals(arch) : !isOpenSpace(alley, pos),
                        "The arrival wall is wrong at " + pos.toShortString());
                if (opening) {
                    helper.assertFalse(isOpenSpace(alley, pos.relative(facing.getOpposite())),
                            "The opening leads out of the street at " + pos.toShortString());
                }
            }
        }
        BoundingBox bounds = layout.bounds();
        BlockPos.betweenClosed(bounds.minX() - 1, bounds.minY() + 1, bounds.minZ() - 1,
                bounds.maxX() + 1, bounds.maxY() + 4, bounds.maxZ() + 1).forEach(pos -> {
            if (pos.getX() < bounds.minX() || pos.getX() > bounds.maxX()
                    || pos.getZ() < bounds.minZ() || pos.getZ() > bounds.maxZ()) {
                helper.assertFalse(isOpenSpace(alley, pos), "A gap in the edge at " + pos.toShortString());
            }
        });
    }

    public static void diagonAlleyMarkAndWayBackAreSaved(GameTestHelper helper) {
        WayBack way = new WayBack(Level.NETHER, new Vec3(1.5, 70, -3.5), 90);
        ServerPlayer saved = traveller(helper);
        ServerPlayer loaded = traveller(helper);
        ServerPlayer respawned = traveller(helper);
        WizardData.get(saved).setWayBack(way);

        loaded.load(saved.saveWithoutId(new CompoundTag()));
        respawned.restoreFrom(saved, false);

        helper.assertTrue(way.equals(WizardData.get(loaded).getWayBack()), "The way back was not saved");
        helper.assertTrue(way.equals(WizardData.get(respawned).getWayBack()), "The way back was lost on death");

        ServerPlayer visitor = traveller(helper);
        DiagonAlley.enter(visitor, way);
        DiagonAlley.enter(visitor, new WayBack(Level.END, Vec3.ZERO, 0));
        helper.assertTrue(way.equals(WizardData.get(visitor).getWayBack()),
                "Going in from the street replaced the way back");
        sendAway(visitor);

        Path folder;
        try {
            folder = Files.createTempDirectory("harrypottermod");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        DimensionDataStorage first = savedData(helper, folder);
        DiagonAlleySite.of(first).setBuiltVersion(7);
        DiagonAlleySite.of(first).setSortingStrays(true);
        first.save();

        helper.succeedWhen(() -> {
            DiagonAlleySite read = DiagonAlleySite.of(savedData(helper, folder));
            helper.assertValueEqual(read.builtVersion(), 7, "built version read back");
            helper.assertTrue(read.isSortingStrays(), "The note to move entities was not saved");
        });
    }

    public static void diagonAlleyTakesYouBackWhereYouWere(GameTestHelper helper) {
        layFloor(helper);
        ServerPlayer player = travellerAt(helper, new Vec3(3.5, 2, 3.5));
        player.setYRot(90);
        Vec3 start = player.position();

        helper.assertTrue(DiagonAlley.enter(player, WayBack.of(player)), "The player could not go in");

        helper.assertTrue(DiagonAlley.isInside(player), "The player did not arrive");
        helper.assertTrue(player.position().distanceTo(layout(alley(helper)).arrivalSpot()) < 0.01, "Not at the arch");
        helper.assertValueEqual(player.getYRot(), 0F, "direction on arrival");

        player.fallDistance = 30;
        helper.assertTrue(DiagonAlley.leave(player), "The player could not leave");

        helper.assertTrue(player.level() == helper.getLevel(), "Not back in the same dimension");
        helper.assertTrue(player.position().distanceTo(start) < 0.01, "Not back where the player was");
        helper.assertValueEqual(player.getYRot(), 90F, "direction on the way back");
        helper.assertValueEqual(player.fallDistance, 0F, "fall distance");
        helper.assertFalse(DiagonAlley.leave(player), "Left the street twice");
        sendAway(player);
        clearArea(helper);
    }

    public static void diagonAlleyTakesYouNearbyWhenYourSpotIsTaken(GameTestHelper helper) {
        layFloor(helper);
        ServerPlayer player = travellerAt(helper, new Vec3(3.5, 2, 3.5));
        Vec3 start = player.position();
        DiagonAlley.enter(player, WayBack.of(player));

        helper.setBlock(new BlockPos(3, 2, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 3, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(4, 2, 3), Blocks.LAVA);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.MAGMA_BLOCK);
        helper.setBlock(new BlockPos(3, 2, 2), Blocks.FIRE);
        DiagonAlley.leave(player);

        assertStandsSafely(helper, player);
        helper.assertTrue(player.position().distanceTo(start) < 4, "Not close to where the player was");

        Vec3 midAir = helper.absoluteVec(new Vec3(6.5, 5, 6.5));
        DiagonAlley.enter(player, new WayBack(helper.getLevel().dimension(), midAir, 0));
        DiagonAlley.leave(player);

        assertStandsSafely(helper, player);
        helper.assertTrue(player.getY() < midAir.y - 1, "Put back over a drop");
        sendAway(player);
        clearArea(helper);
    }

    public static void diagonAlleyTakesYouHomeWhenTheWayBackIsGone(GameTestHelper helper) {
        layFloor(helper);
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
        helper.setBlock(new BlockPos(5, 2, 4), bed.setValue(BedBlock.PART, BedPart.FOOT));
        helper.setBlock(new BlockPos(5, 2, 5), bed.setValue(BedBlock.PART, BedPart.HEAD));
        ServerPlayer player = travellerAt(helper, new Vec3(1.5, 2, 1.5));
        BlockPos head = helper.absolutePos(new BlockPos(5, 2, 5));
        player.setRespawnPosition(helper.getLevel().dimension(), head, 0, false, false);
        WayBack gone = new WayBack(ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "gone")), Vec3.ZERO, 0);

        DiagonAlley.enter(player, gone);
        DiagonAlley.leave(player);

        helper.assertTrue(player.level() == helper.getLevel(), "Not in the dimension of the bed");
        helper.assertTrue(player.position().distanceTo(Vec3.atBottomCenterOf(head)) < 3.5, "Not by the bed");
        assertStandsSafely(helper, player);

        helper.setBlock(new BlockPos(5, 2, 4), Blocks.AIR);
        helper.setBlock(new BlockPos(5, 2, 5), Blocks.AIR);
        DiagonAlley.enter(player, gone);
        DiagonAlley.leave(player);

        ServerLevel overworld = helper.getLevel().getServer().overworld();
        Vec3 spawn = Vec3.atBottomCenterOf(overworld.getSharedSpawnPos());
        helper.assertTrue(player.level() == overworld, "Not in the overworld");
        helper.assertTrue(Math.abs(player.getX() - spawn.x) < 8 && Math.abs(player.getZ() - spawn.z) < 8,
                "Not at the world spawn: " + player.position());
        assertStandsSafely(helper, player);
        sendAway(player);
        clearArea(helper);
    }

    public static void diagonAlleyPutsYouBackIfYouFall(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ServerPlayer player = traveller(helper);
        DiagonAlley.enter(player, WayBack.of(player));
        DiagonAlleySite.of(alley).setBuiltVersion(0);
        float health = player.getHealth();
        player.moveTo(40.5, 20, 0.5);
        player.fallDistance = 50;

        PlayerTickHandler.onPlayerTick(player);

        helper.assertTrue(player.position().distanceTo(layout(alley(helper)).arrivalSpot()) < 0.01, "Not put back at the arch");
        helper.assertValueEqual(player.fallDistance, 0F, "fall distance");
        helper.assertValueEqual(player.getHealth(), health, "health");
        helper.assertValueEqual(DiagonAlleySite.of(alley).builtVersion(), DiagonAlley.BUILD_VERSION,
                "built version under a player who fell");

        player.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);
        player.moveTo(40.5, 20, 0.5);
        PlayerTickHandler.onPlayerTick(player);
        helper.assertValueEqual(player.getY(), 20D, "height of a spectator");
        sendAway(player);
    }

    public static void diagonAlleyHasNoBedsRaidsWeatherOrSpawns(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        DiagonAlley.build(alley);
        helper.assertFalse(alley.dimensionType().hasRaids(), "Raids can start");
        helper.assertTrue(alley.dimensionType().hasFixedTime(), "Time passes");
        helper.assertValueEqual(alley.dimensionType().fixedTime().orElse(-1), 10500L, "time of day");

        ServerPlayer player = traveller(helper);
        DiagonAlley.enter(player, WayBack.of(player));

        BlockPos foot = new BlockPos(0, 65, 0);
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
        alley.setBlock(foot, bed.setValue(BedBlock.PART, BedPart.FOOT), Block.UPDATE_CLIENTS);
        alley.setBlock(foot.south(), bed.setValue(BedBlock.PART, BedPart.HEAD), Block.UPDATE_CLIENTS);
        player.moveTo(0.5, 65, -0.5);
        alley.getBlockState(foot).useWithoutItem(alley, player,
                new BlockHitResult(Vec3.atCenterOf(foot), Direction.UP, foot, false));

        helper.assertTrue(alley.getBlockState(foot).is(Blocks.RED_BED), "The bed exploded");
        helper.assertFalse(player.isSleeping(), "The player fell asleep");
        helper.assertTrue(player.getRespawnPosition() == null, "The bed set a respawn point");

        alley.setRainLevel(1);
        alley.setThunderLevel(1);
        helper.assertValueEqual(alley.getRainLevel(1), 0F, "rain");
        helper.assertValueEqual(alley.getThunderLevel(1), 0F, "thunder");
        alley.setRainLevel(0);
        alley.setThunderLevel(0);

        Holder<Biome> biome = alley.getBiome(foot);
        helper.assertTrue(biome.unwrapKey().orElseThrow().location().equals(DiagonAlley.ID), "Wrong biome");
        for (MobCategory category : MobCategory.values()) {
            helper.assertTrue(biome.value().getMobSettings().getMobs(category).isEmpty(), category + " can spawn");
        }
        alley.setBlock(foot, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        alley.setBlock(foot.south(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        sendAway(player);
    }

    public static void diagonAlleyIsInOldWorldsWithoutAWarning(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        RegistryAccess.Frozen registries = server.registryAccess();
        Registry<LevelStem> datapack = RegistryDataLoader.load(server.getResourceManager(), registries,
                RegistryDataLoader.DIMENSION_REGISTRIES).registryOrThrow(Registries.LEVEL_STEM);
        Registry<LevelStem> running = registries.registryOrThrow(Registries.LEVEL_STEM);
        Map<ResourceKey<LevelStem>, LevelStem> vanilla = new HashMap<>();
        for (ResourceKey<LevelStem> key : List.of(LevelStem.OVERWORLD, LevelStem.NETHER, LevelStem.END)) {
            vanilla.put(key, running.getOrThrow(key));
        }
        CompoundTag oldWorld = new CompoundTag();
        oldWorld.put("WorldGenSettings", WorldGenSettings.encode(RegistryOps.create(NbtOps.INSTANCE, registries),
                server.getWorldData().worldGenOptions(), new WorldDimensions(vanilla)).getOrThrow());
        oldWorld.put("DragonFight", new CompoundTag());

        var loaded = LevelStorageSource.getLevelDataAndDimensions(new Dynamic<>(NbtOps.INSTANCE, oldWorld),
                WorldDataConfiguration.DEFAULT, datapack, registries);

        helper.assertTrue(loaded.dimensions().dimensions().containsKey(DiagonAlley.ID),
                "An old world does not get Diagon Alley");
        helper.assertTrue(registries.allRegistriesLifecycle() == Lifecycle.stable(),
                "The data makes worlds experimental");
        helper.assertTrue(loaded.dimensions().lifecycle() == Lifecycle.stable(),
                "The dimension makes worlds experimental");
        helper.assertTrue(loaded.worldData().worldGenSettingsLifecycle() == Lifecycle.stable(),
                "Opening an old world would warn about experimental settings");
    }

    public static void newPlainsGetNoDiagonAlley(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        RegistryAccess registries = level.registryAccess();
        Registry<Structure> structures = registries.registryOrThrow(Registries.STRUCTURE);
        ChunkGenerator normal = registries.registryOrThrow(Registries.WORLD_PRESET)
                .getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions().overworld();

        ChunkGeneratorStructureState state = ChunkGeneratorStructureState.createForNormal(
                level.getChunkSource().randomState(), 0, normal.getBiomeSource(),
                registries.lookupOrThrow(Registries.STRUCTURE_SET));

        helper.assertFalse(state.getPlacementsForStructure(
                structures.getHolderOrThrow(BuiltinStructures.VILLAGE_PLAINS)).isEmpty(), "No villages either");
        helper.assertTrue(state.getPlacementsForStructure(structures.getHolderOrThrow(
                ResourceKey.create(Registries.STRUCTURE, DiagonAlley.ID))).isEmpty(), "Streets still generate");
    }

    public static void oldDiagonAlleyStreetsStillLoad(GameTestHelper helper) {
        CompoundTag piece = new CompoundTag();
        piece.putString("id", "harrypottermod:diagon_alley_piece");
        piece.putIntArray("BB", new int[]{55, 59, -88, 105, 79, -8});
        piece.putInt("O", 1);
        piece.putInt("GD", 0);
        ListTag children = new ListTag();
        children.add(piece);
        CompoundTag saved = new CompoundTag();
        saved.putString("id", "harrypottermod:diagon_alley");
        saved.putInt("ChunkX", 5);
        saved.putInt("ChunkZ", -3);
        saved.putInt("references", 0);
        saved.put("Children", children);
        var context = StructurePieceSerializationContext.fromLevel(helper.getLevel());

        StructureStart start = StructureStart.loadStaticStart(context, saved, 0);

        helper.assertTrue(start != null && start.isValid(), "An old street did not load");
        helper.assertTrue(start.createTag(context, new ChunkPos(5, -3)).equals(saved), "An old street changed");
        StructurePiece street = start.getPieces().get(0);
        AlleyBlocks blocks = new AlleyBlocks();
        blocks.place(helper, street, street.getBoundingBox(), 1);
        helper.assertValueEqual(blocks.villagers, 1, "villagers in an old street");
    }

    public static void diagonAlleyCommandTakesYouThere(GameTestHelper helper) {
        layFloor(helper);
        ServerPlayer player = travellerAt(helper, new Vec3(3.5, 2, 3.5));
        Vec3 start = player.position();
        List<String> heard = new ArrayList<>();
        CommandSource ear = new CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                Component said = message.getSiblings().isEmpty() ? message : message.getSiblings().get(0);
                heard.add(said.getContents() instanceof TranslatableContents words ? words.getKey()
                        : said.getString());
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };
        var commands = helper.getLevel().getServer().getCommands();

        commands.performPrefixedCommand(player.createCommandSourceStack().withSource(ear), "diagonalley");

        helper.assertTrue(DiagonAlley.isInside(player), "The command did not take the player there: " + heard);
        helper.assertTrue(start.equals(WizardData.get(player).getWayBack().pos()), "Wrong way back");

        commands.performPrefixedCommand(player.createCommandSourceStack().withSource(ear), "diagonalley");

        helper.assertTrue(heard.equals(List.of("command.harrypottermod.diagonalley.welcome",
                "command.harrypottermod.diagonalley.already")), "The command said " + heard);
        helper.assertTrue(start.equals(WizardData.get(player).getWayBack().pos()), "The way back changed");
        sendAway(player);
        clearArea(helper);
    }

    public static void diagonAlleyHasItsOwnBorder(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        DiagonAlley.build(alley);
        WorldBorder border = helper.getLevel().getServer().overworld().getWorldBorder();
        WorldBorder.Settings before = border.createSettings();
        ServerPlayer player = traveller(helper);
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        try {
            border.setCenter(5000, 5000);
            border.setSize(2000);
            helper.assertTrue(DiagonAlley.enter(player, WayBack.of(player)), "The player could not go in");
            helper.assertTrue(alley.getWorldBorder().getDistanceToBorder(player) > 1000,
                    "The street is " + alley.getWorldBorder().getDistanceToBorder(player) + " inside the border");
            helper.assertTrue(alley.mayInteract(player, layout(alley).arrival()),
                    "The border stops the player using things");
            border.applySettings(border.createSettings());
            helper.assertTrue(alley.getWorldBorder().isWithinBounds(layout(alley).arrivalSpot()),
                    "Loading the border again moved it in the street");
        } finally {
            border.applySettings(before);
        }
        sendAway(player);
    }

    public static void diagonAlleyKeepsWizardData(GameTestHelper helper) {
        ServerPlayer player = traveller(helper);
        fill(player);

        helper.assertTrue(DiagonAlley.enter(player, WayBack.of(player)), "The player could not go in");
        assertCommonData(helper, player);
        assertManaKept(helper, player);

        helper.assertTrue(DiagonAlley.leave(player), "The player could not leave");
        assertCommonData(helper, player);
        assertManaKept(helper, player);
        sendAway(player);
    }

    public static void diagonAlleyIsSavedBeforeItIsMarked(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        rebuild(alley);
        MinecraftServer server = alley.getServer();
        Path file = DimensionType.getStorageFolder(DiagonAlley.LEVEL, server.getWorldPath(LevelResource.ROOT))
                .resolve("data").resolve(DiagonAlleySite.NAME + ".dat");
        BlockPos gold = new BlockPos(0, 75, 0);
        DiagonAlleySite.of(alley).setBuiltVersion(0);
        alley.setBlockAndUpdate(gold, Blocks.GOLD_BLOCK.defaultBlockState());
        alley.save(null, true, false);
        helper.assertTrue(isOnDisk(alley, gold, "minecraft:gold_block"), "The gold block was not saved");

        List<Integer> marks = new ArrayList<>();
        DiagonAlley.build(alley, () -> {
            marks.add(DiagonAlleySite.of(alley).builtVersion());
            alley.save(null, true, false);
        });

        helper.assertValueEqual(marks, List.of(0), "mark while the chunks are saved");
        helper.assertFalse(isOnDisk(alley, gold, "minecraft:gold_block"), "The chunks on disk are from before the build");
        helper.startSequence()
                .thenIdle(5)
                .thenWaitUntil(() -> helper.assertValueEqual(markOnDisk(file), DiagonAlley.BUILD_VERSION,
                        "mark on disk"))
                .thenSucceed();
    }

    public static void diagonAlleyStopsPlayersChangingBlocks(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        stage(alley);
        List<String> broken = new ArrayList<>();
        ServerPlayer player = visitor(helper);
        BlockPos spot = new BlockPos(2, 75, 0);

        for (GameType type : List.of(GameType.SURVIVAL, GameType.ADVENTURE, GameType.CREATIVE)) {
            player.gameMode.changeGameModeForPlayer(type);
            alley.setBlockAndUpdate(spot, Blocks.DIRT.defaultBlockState());
            player.gameMode.destroyBlock(spot);
            expect(broken, alley.getBlockState(spot).is(Blocks.DIRT), type + " broke a block");
        }

        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        for (Click click : clicks()) {
            expect(broken, !changes(alley, player, click), "Survival used " + click.item() + " on " + click.block());
        }

        BlockPos water = new BlockPos(0, 74, 0);
        lookDown(player);
        alley.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
        useItem(player, Items.BUCKET);
        expect(broken, alley.getBlockState(water).is(Blocks.WATER), "Survival filled a bucket");
        alley.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
        lookFromTheSide(player, new Vec3(0.5, 74.8, 0.5));
        useItem(player, Items.LILY_PAD);
        expect(broken, alley.getBlockState(water.above()).isAir(), "Survival placed a lily pad");
        alley.setBlockAndUpdate(water.above(), Blocks.AIR.defaultBlockState());
        alley.setBlockAndUpdate(water, Blocks.STONE.defaultBlockState());
        lookDown(player);
        useItem(player, Items.WATER_BUCKET);
        expect(broken, alley.getBlockState(water.above()).isAir(), "Survival emptied a bucket");
        alley.setBlockAndUpdate(water.above(), Blocks.AIR.defaultBlockState());
        lookFromTheSide(player, new Vec3(0.5, 75, 0.5));
        useItem(player, Items.OAK_BOAT);
        expect(broken, stageEntities(alley).isEmpty(), "Survival placed a boat");
        stageEntities(alley).forEach(Entity::discard);
        useItem(player, Items.FISHING_ROD);
        expect(broken, player.fishing == null, "Survival cast a fishing rod");
        if (player.fishing != null) {
            player.fishing.discard();
        }

        BlockPos chest = new BlockPos(2, 75, 2);
        alley.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        click(player, alley, chest, Direction.UP);
        expect(broken, player.containerMenu == player.inventoryMenu, "Survival opened a chest");
        player.closeContainer();

        BlockPos door = new BlockPos(-2, 75, 0);
        BlockPos button = new BlockPos(-2, 75, 2);
        BlockPos gate = new BlockPos(-2, 75, -2);
        BlockState doorState = Blocks.OAK_DOOR.defaultBlockState();
        alley.setBlock(door, doorState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        alley.setBlock(door.above(), doorState.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
        alley.setBlockAndUpdate(button, Blocks.STONE_BUTTON.defaultBlockState()
                .setValue(ButtonBlock.FACE, AttachFace.FLOOR));
        alley.setBlockAndUpdate(gate, Blocks.OAK_FENCE_GATE.defaultBlockState());
        click(player, alley, door, Direction.UP);
        click(player, alley, button, Direction.UP);
        click(player, alley, gate, Direction.UP);
        expect(broken, alley.getBlockState(door).getValue(DoorBlock.OPEN), "A door did not open");
        expect(broken, alley.getBlockState(button).getValue(ButtonBlock.POWERED), "A button did not press");
        expect(broken, alley.getBlockState(gate).getValue(FenceGateBlock.OPEN), "A gate did not open");
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
        click(player, alley, door, Direction.EAST);
        expect(broken, alley.getBlockState(door.east()).isAir(), "Survival placed a block against a door");
        player.setShiftKeyDown(false);
        alley.setBlockAndUpdate(door.east(), Blocks.AIR.defaultBlockState());

        BlockPos farm = new BlockPos(-2, 74, -4);
        BlockState farmland = Blocks.FARMLAND.defaultBlockState();
        alley.setBlockAndUpdate(farm, farmland);
        farmland.getBlock().fallOn(alley, farmland, farm, player, 5);
        expect(broken, alley.getBlockState(farm).is(Blocks.FARMLAND), "Survival trampled farmland");

        BlockPos eggs = new BlockPos(2, 75, -4);
        BlockState egg = Blocks.TURTLE_EGG.defaultBlockState();
        alley.setBlockAndUpdate(eggs, egg);
        for (int i = 0; i < 200; i++) {
            egg.getBlock().fallOn(alley, egg, eggs, player, 0);
        }
        expect(broken, alley.getBlockState(eggs).is(Blocks.TURTLE_EGG), "Survival trampled turtle eggs");

        BlockPos pool = new BlockPos(1, 74, 0);
        alley.setBlockAndUpdate(pool, Blocks.WATER.defaultBlockState());
        frostWalk(alley, player, new Vec3(0.5, 75, 0.5));
        expect(broken, alley.getBlockState(pool).is(Blocks.WATER), "Frost Walker froze water");
        alley.setBlockAndUpdate(pool, Blocks.STONE.defaultBlockState());

        BlockPos outside = new BlockPos(3, 2, 3);
        helper.setBlock(outside, Blocks.DIRT);
        ServerPlayer elsewhere = traveller(helper);
        elsewhere.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        elsewhere.gameMode.destroyBlock(helper.absolutePos(outside));
        expect(broken, helper.getBlockState(outside).isAir(), "Survival cannot break blocks outside the street");
        helper.setBlock(new BlockPos(4, 1, 3), Blocks.WATER);
        frostWalk(helper.getLevel(), elsewhere, helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
        expect(broken, helper.getBlockState(new BlockPos(4, 1, 3)).is(Blocks.FROSTED_ICE),
                "Frost Walker did not work outside the street");
        helper.setBlock(new BlockPos(4, 1, 3), Blocks.AIR);

        MinecraftServer server = alley.getServer();
        player.gameMode.changeGameModeForPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        alley.setBlockAndUpdate(spot, Blocks.DIRT.defaultBlockState());
        player.gameMode.destroyBlock(spot);
        expect(broken, alley.getBlockState(spot).is(Blocks.DIRT), "Creative without permission broke a block");
        server.getPlayerList().getOps().add(new ServerOpListEntry(player.getGameProfile(), 2, false));
        player.gameMode.destroyBlock(spot);
        expect(broken, alley.getBlockState(spot).isAir(), "The builder could not break a block");
        for (Click click : clicks()) {
            expect(broken, changes(alley, player, click), "The builder's " + click.item() + " did nothing");
        }
        lookDown(player);
        alley.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
        useItem(player, Items.BUCKET);
        expect(broken, !alley.getBlockState(water).is(Blocks.WATER), "The builder could not fill a bucket");
        alley.setBlockAndUpdate(water, Blocks.STONE.defaultBlockState());
        useItem(player, Items.WATER_BUCKET);
        expect(broken, alley.getBlockState(water.above()).is(Blocks.WATER), "The builder could not empty a bucket");
        alley.setBlockAndUpdate(water.above(), Blocks.AIR.defaultBlockState());
        alley.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
        lookFromTheSide(player, new Vec3(0.5, 74.8, 0.5));
        useItem(player, Items.LILY_PAD);
        expect(broken, alley.getBlockState(water.above()).is(Blocks.LILY_PAD), "The builder could not place a lily pad");
        alley.setBlockAndUpdate(water.above(), Blocks.AIR.defaultBlockState());
        alley.setBlockAndUpdate(water, Blocks.STONE.defaultBlockState());
        lookFromTheSide(player, new Vec3(0.5, 75, 0.5));
        useItem(player, Items.OAK_BOAT);
        expect(broken, !stageEntities(alley).isEmpty(), "The builder could not place a boat");
        stageEntities(alley).forEach(Entity::discard);
        useItem(player, Items.FISHING_ROD);
        expect(broken, player.fishing != null, "The builder could not cast a fishing rod");
        if (player.fishing != null) {
            player.fishing.discard();
        }
        server.getPlayerList().getOps().remove(player.getGameProfile());

        sendAway(player, elsewhere);
        clearArea(helper);
        rebuild(alley);
        report(helper, broken);
    }

    public static void diagonAlleyStopsTheWorldChangingBlocks(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        stage(alley);
        List<String> broken = new ArrayList<>();
        ServerPlayer player = visitor(helper);
        player.moveTo(-4.5, 75, -4.5);

        BlockPos piston = new BlockPos(0, 75, -3);
        alley.setBlock(piston.west(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
        alley.setBlock(piston, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST),
                Block.UPDATE_CLIENTS);
        alley.setBlock(piston.east(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
        alley.getBlockState(piston).triggerEvent(alley, piston, 0, Direction.EAST.get3DDataValue());
        expect(broken, alley.getBlockState(piston.east()).is(Blocks.STONE)
                && alley.getBlockState(piston.east(2)).isAir(), "A piston moved a block");

        GameRules.BooleanValue fireTicks = alley.getGameRules().getRule(GameRules.RULE_DOFIRETICK);
        boolean fireTicked = fireTicks.get();
        fireTicks.set(true, alley.getServer());
        BlockPos fire = new BlockPos(0, 75, 3);
        BlockState burntOut = Blocks.FIRE.defaultBlockState().setValue(FireBlock.AGE, 15);
        alley.setBlock(fire, burntOut, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        alley.getBlockState(fire).tick(alley, fire, alley.random);
        expect(broken, alley.getBlockState(fire).is(Blocks.FIRE), "Fire burned on");
        alley.setBlock(fire, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        BlockPos outside = new BlockPos(3, 4, 3);
        helper.setBlock(outside.below(), Blocks.STONE);
        helper.getLevel().setBlock(helper.absolutePos(outside), burntOut,
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        helper.getBlockState(outside).tick(helper.getLevel(), helper.absolutePos(outside), alley.random);
        expect(broken, helper.getBlockState(outside).isAir(), "Fire does not tick outside the street");
        fireTicks.set(fireTicked, alley.getServer());

        BlockPos dispenser = new BlockPos(3, 75, -3);
        alley.setBlockAndUpdate(dispenser, Blocks.DISPENSER.defaultBlockState()
                .setValue(DispenserBlock.FACING, Direction.UP));
        ((DispenserBlockEntity) alley.getBlockEntity(dispenser)).setItem(0, new ItemStack(Items.WATER_BUCKET));
        alley.getBlockState(dispenser).tick(alley, dispenser, alley.random);
        expect(broken, alley.getBlockState(dispenser.above()).isAir(), "A dispenser emptied a bucket");
        alley.setBlockAndUpdate(dispenser.above(), Blocks.AIR.defaultBlockState());

        SnowGolem golem = EntityType.SNOW_GOLEM.create(alley);
        golem.moveTo(3.5, 75, 3.5, 0, 0);
        alley.addFreshEntity(golem);
        alley.tickNonPassenger(golem);
        expect(broken, alley.getBlockState(golem.blockPosition()).isAir(), "A snow golem laid snow");
        golem.discard();

        BlockPos candle = new BlockPos(-3, 75, 3);
        alley.setBlockAndUpdate(candle, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
        ThrownPotion splash = new ThrownPotion(alley, player);
        splash.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.WATER));
        splash.moveTo(-2.5, 76.2, 3.5, 0, 0);
        splash.setDeltaMovement(0, -0.5, 0);
        alley.addFreshEntity(splash);
        for (int i = 0; i < 10 && !splash.isRemoved(); i++) {
            alley.tickNonPassenger(splash);
        }
        helper.assertTrue(splash.isRemoved(), "The splash potion did not land");
        expect(broken, alley.getBlockState(candle).is(Blocks.CANDLE)
                && alley.getBlockState(candle).getValue(CandleBlock.LIT), "A splash potion put a candle out");

        expect(broken, !alley.addFreshEntity(EntityType.ZOMBIE.create(alley)), "A monster came");
        expect(broken, !alley.addFreshEntity(EntityType.CREEPER.create(alley)), "A creeper came");
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(alley);
        lightning.moveTo(3.5, 75, 0.5);
        expect(broken, !alley.addFreshEntity(lightning), "Lightning struck");

        BlockPos dirt = new BlockPos(1, 75, 1);
        alley.setBlockAndUpdate(dirt, Blocks.DIRT.defaultBlockState());
        alley.explode(null, 0.5, 75.5, 0.5, 4, true, Level.ExplosionInteraction.TNT);
        expect(broken, alley.getBlockState(dirt).is(Blocks.DIRT)
                && alley.getBlockState(new BlockPos(0, 74, 0)).is(Blocks.STONE), "An explosion broke blocks");

        sendAway(player);
        clearArea(helper);
        rebuild(alley);
        report(helper, broken);
    }

    public static void diagonAlleyKeepsThingsInPlace(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        stage(alley);
        List<String> broken = new ArrayList<>();
        ServerPlayer player = visitor(helper);
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        ArmorStand stand = EntityType.ARMOR_STAND.create(alley);
        stand.moveTo(2.5, 75, 0.5, 0, 0);
        stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        alley.addFreshEntity(stand);
        stand.interactAt(player, new Vec3(0, 1, 0), InteractionHand.MAIN_HAND);
        expect(broken, stand.getMainHandItem().is(Items.DIAMOND_SWORD)
                || stand.getOffhandItem().is(Items.DIAMOND_SWORD), "Survival took from an armour stand");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.attack(stand);
        player.attack(stand);
        stand.hurt(alley.damageSources().generic(), 40);
        expect(broken, stand.isAlive(), "An armour stand broke");

        alley.setBlockAndUpdate(new BlockPos(2, 75, 3), Blocks.STONE.defaultBlockState());
        ItemFrame frame = new ItemFrame(alley, new BlockPos(2, 75, 2), Direction.NORTH);
        frame.setItem(new ItemStack(Items.CLOCK));
        alley.addFreshEntity(frame);
        player.interactOn(frame, InteractionHand.MAIN_HAND);
        expect(broken, frame.getRotation() == 0, "Survival turned an item in a frame");
        player.attack(frame);
        expect(broken, frame.getItem().is(Items.CLOCK), "Survival took from a frame");

        alley.setBlockAndUpdate(new BlockPos(-2, 75, 3), Blocks.STONE.defaultBlockState());
        Painting painting = Painting.create(alley, new BlockPos(-2, 75, 2), Direction.NORTH).orElseThrow();
        alley.addFreshEntity(painting);
        player.attack(painting);
        expect(broken, painting.isAlive(), "Survival took a painting down");

        Minecart cart = EntityType.MINECART.create(alley);
        cart.moveTo(-2.5, 75, 0.5, 0, 0);
        alley.addFreshEntity(cart);
        player.interactOn(cart, InteractionHand.MAIN_HAND);
        expect(broken, player.getVehicle() == null, "Survival got into a minecart");
        player.stopRiding();
        cart.hurt(alley.damageSources().playerAttack(player), 100);
        expect(broken, cart.isAlive(), "Survival broke a minecart");

        WanderingTrader trader = EntityType.WANDERING_TRADER.create(alley);
        trader.moveTo(0.5, 75, 2.5, 0, 0);
        alley.addFreshEntity(trader);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NAME_TAG));
        player.getMainHandItem().set(DataComponents.CUSTOM_NAME, Component.literal("Bob"));
        player.interactOn(trader, InteractionHand.MAIN_HAND);
        expect(broken, !trader.hasCustomName(), "Survival renamed a trader");
        player.closeContainer();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.interactOn(trader, InteractionHand.MAIN_HAND);
        expect(broken, trader.getTradingPlayer() == player, "Survival cannot trade");
        player.closeContainer();

        MinecraftServer server = alley.getServer();
        server.getPlayerList().getOps().add(new ServerOpListEntry(player.getGameProfile(), 2, false));
        player.gameMode.changeGameModeForPlayer(GameType.CREATIVE);
        player.attack(stand);
        expect(broken, !stand.isAlive(), "The builder could not break an armour stand");
        server.getPlayerList().getOps().remove(player.getGameProfile());
        painting.kill();
        expect(broken, !painting.isAlive(), "/kill did not remove a painting");

        sendAway(player);
        rebuild(alley);
        report(helper, broken);
    }

    public static void diagonAlleyStopsSpellsThatChangeBlocks(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        stage(alley);
        List<String> broken = new ArrayList<>();
        BlockPos floor = new BlockPos(0, 74, 0);
        List<Component> heard = new ArrayList<>();
        ServerPlayer player = visitor(helper, new Visitor(helper.getLevel(), heard));
        player.moveTo(-4.5, 75, -4.5);
        MinecraftServer server = alley.getServer();

        Map<String, BlockState> spells = new LinkedHashMap<>();
        spells.put("aguamenti", Blocks.STONE.defaultBlockState());
        spells.put("incendio", Blocks.STONE.defaultBlockState());
        spells.put("reducto", Blocks.COBBLESTONE.defaultBlockState());
        spells.put("reparo", Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        spells.put("alohomora", Blocks.IRON_TRAPDOOR.defaultBlockState());
        spells.forEach((spell, block) -> {
            ServerPlayer caster = visitor(helper, new Visitor(helper.getLevel(), heard));
            heard.clear();
            boolean changed = castAtFeet(alley, caster, floor, block, spell);
            expect(broken, !changed, spell + " changed a block");
            ManaCapability mana = WizardData.get(caster).getMana();
            expect(broken, mana.getMana() == mana.getMaxMana(), spell + " cost mana when stopped");
            expect(broken, heard.stream().anyMatch(message -> message.getContents()
                            instanceof TranslatableContents words && words.getKey().equals(AlleyProtection.STOPPED)),
                    spell + " did not say why");
            sendAway(caster);

            ServerPlayer builder = visitor(helper, new Visitor(helper.getLevel(), heard));
            server.getPlayerList().getOps().add(new ServerOpListEntry(builder.getGameProfile(), 2, false));
            builder.gameMode.changeGameModeForPlayer(GameType.CREATIVE);
            expect(broken, castAtFeet(alley, builder, floor, block, spell), "The builder's " + spell + " did nothing");
            server.getPlayerList().getOps().remove(builder.getGameProfile());
            sendAway(builder);
        });

        expect(broken, castAtFeet(alley, player, floor, Blocks.OAK_TRAPDOOR.defaultBlockState(), "alohomora"),
                "Alohomora did not open a wooden trapdoor");

        alley.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        alley.setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
        ArmorStand stand = EntityType.ARMOR_STAND.create(alley);
        stand.moveTo(0.5, 75, 3.5, 0, 0);
        stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        alley.addFreshEntity(stand);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, stand.getBoundingBox().getCenter());
        cast(player, "expelliarmus");
        expect(broken, stand.getMainHandItem().is(Items.DIAMOND_SWORD), "Expelliarmus emptied an armour stand");
        cast(player, "wingardium_leviosa");
        expect(broken, !stand.hasEffect(MobEffects.LEVITATION)
                && stand.getDeltaMovement().y <= 0, "Wingardium Leviosa lifted an armour stand");

        sendAway(player);
        rebuild(alley);
        report(helper, broken);
    }

    public static void diagonAlleyKeepsMrOllivander(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ServerPlayer player = visitor(helper);
        onceTheStreetIsLoaded(helper, alley)
                .thenExecute(() -> assertMrOllivanderCannotBeLost(helper, alley, player))
                .thenIdle(5)
                .thenExecute(() -> {
                    Entity there = alley.getEntity(DiagonAlley.OLLIVANDER);
                    if (there != null) {
                        there.discard();
                    }
                    DiagonAlley.enter(player, WayBack.of(player));
                })
                .thenWaitUntil(() -> helper.assertTrue(alley.getEntity(DiagonAlley.OLLIVANDER) != null,
                        "Going in did not bring him back"))
                .thenExecute(() -> sendAway(player))
                .thenSucceed();
    }

    private static void assertMrOllivanderCannotBeLost(GameTestHelper helper, ServerLevel alley,
                                                       ServerPlayer player) {
        List<String> broken = new ArrayList<>();
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        Villager ollivander = (Villager) alley.getEntity(DiagonAlley.OLLIVANDER);
        Vec3 home = Vec3.atBottomCenterOf(layout(alley).ollivander().cell());
        ollivander.teleportTo(home.x, home.y, home.z);
        float health = ollivander.getHealth();
        player.moveTo(home.x, home.y, home.z - 2);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, ollivander.getBoundingBox().getCenter());

        expect(broken, SpellTargets.findLiving(player, 8, 0.7) != ollivander, "A spell can aim at him");
        DamageSources sources = alley.damageSources();
        for (DamageSource source : List.of(sources.generic(), sources.inFire(), sources.magic(),
                sources.playerAttack(player), sources.inWall())) {
            ollivander.invulnerableTime = 0;
            ollivander.hurt(source, 5);
        }
        expect(broken, ollivander.getHealth() == health, "He can be hurt");
        ollivander.setHealth(health);
        AvadaKedavraEntity curse = new AvadaKedavraEntity(alley, player);
        curse.setPos(home.x, home.y + 0.6, home.z - 0.75);
        curse.shoot(0, 0, 1, 1, 0);
        alley.addFreshEntity(curse);
        for (int i = 0; i < 10 && !curse.isRemoved(); i++) {
            alley.tickNonPassenger(curse);
        }
        Vec3 middle = ollivander.getBoundingBox().getCenter();
        helper.assertTrue(curse.struckAt().map(middle::equals).orElse(false), "The curse did not hit him");
        expect(broken, ollivander.isAlive(), "The killing curse killed him");
        ollivander.setHealth(health);
        expect(broken, !ollivander.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100)), "He can be lifted");
        ollivander.removeAllEffects();

        Boat boat = EntityType.BOAT.create(alley);
        boat.moveTo(home.x, home.y, home.z + 1, 0, 0);
        alley.addFreshEntity(boat);
        expect(broken, !ollivander.startRiding(boat, true), "He got into a boat");
        ollivander.stopRiding();
        boat.discard();
        expect(broken, !ollivander.canBeLeashed(), "He can be led");
        ServerLevel overworld = alley.getServer().overworld();
        expect(broken, !ollivander.teleportTo(overworld, 0.5, 100, 0.5, Set.of(), 0, 0), "He was sent away");
        helper.assertTrue(!ollivander.isRemoved(), "He left the street");
        expect(broken, ollivander.changeDimension(new DimensionTransition(overworld, new Vec3(0.5, 100, 0.5),
                Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING)) == null, "He changed dimension");
        report(helper, broken);

        ollivander.setVillagerXp(77);
        DiagonAlley.enter(player, WayBack.of(player));
        DiagonAlley.tick(alley.getServer());
        expect(broken, alley.getEntity(DiagonAlley.OLLIVANDER) == ollivander && ollivander.getVillagerXp() == 77,
                "He was replaced while he was there");
        assertOneOllivander(helper, alley);

        ollivander.teleportTo(40.5, 70, 0.5);
        DiagonAlley.enter(player, WayBack.of(player));
        DiagonAlley.tick(alley.getServer());
        expect(broken, ollivander.position().distanceTo(home) < 0.5, "He was not brought back into the street");

        ollivander.kill();
        expect(broken, ollivander.isDeadOrDying(), "/kill did not work on him");
        ollivander.discard();
        DiagonAlley.enter(player, WayBack.of(player));
        DiagonAlley.tick(alley.getServer());
        DiagonAlley.enter(player, WayBack.of(player));
        DiagonAlley.tick(alley.getServer());
        Villager again = (Villager) alley.getEntity(DiagonAlley.OLLIVANDER);
        expect(broken, again != null && again.position().distanceTo(home) < 0.5
                && again.getVillagerData().getLevel() == DiagonAlleyStructure.OLLIVANDER_LEVEL
                && again.getVillagerData().getProfession() == HarryPotterVillagers.WANDMAKER.get(),
                "He was not put back");
        report(helper, broken);
        assertOneOllivander(helper, alley);
        again.hurt(sources.fellOutOfWorld(), 4);
        helper.assertTrue(again.getHealth() < again.getMaxHealth(), "The void does not hurt him");

        again.discard();
        PlayerJoinHandler.onPlayerLogin(player);
        DiagonAlley.tick(alley.getServer());
        assertOneOllivander(helper, alley);
    }

    public static void diagonAlleyKeepsMrOllivanderInHisShop(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ServerPlayer player = visitor(helper);
        onceTheStreetIsLoaded(helper, alley).thenExecute(() -> {
            Villager ollivander = (Villager) alley.getEntity(DiagonAlley.OLLIVANDER);
            Vec3 home = Vec3.atBottomCenterOf(layout(alley).ollivander().cell());
            ollivander.teleportTo(home.x, home.y, home.z);
            Brain<Villager> brain = ollivander.getBrain();

            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(home.add(0, 0, -3), 0.5F, 1));
            DiagonAlley.tick(alley.getServer());
            helper.assertTrue(brain.hasMemoryValue(MemoryModuleType.WALK_TARGET), "He can't walk about in his shop");

            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(home.add(0, 0, -7), 0.5F, 1));
            DiagonAlley.tick(alley.getServer());
            helper.assertFalse(brain.hasMemoryValue(MemoryModuleType.WALK_TARGET), "He can walk out to the street");

            ollivander.teleportTo(home.x + 6, home.y, home.z + 6);
            DiagonAlley.tick(alley.getServer());
            assertAtHome(helper, ollivander);
            assertOneOllivander(helper, alley);

            MerchantOffer offer = ollivander.getOffers().get(0);
            offer.increaseUses();
            DiagonAlley.tick(alley.getServer());
            helper.assertValueEqual(offer.getUses(), 0, "uses of a trade after restocking");
            sendAway(player);
        }).thenSucceed();
    }

    public static void wandmakersHaveClothes(GameTestHelper helper) {
        for (String kind : List.of("villager", "zombie_villager")) {
            assertAsset(helper, "textures/entity/" + kind + "/profession/"
                    + BuiltInRegistries.VILLAGER_PROFESSION.getKey(HarryPotterVillagers.WANDMAKER.get()).getPath()
                    + ".png");
        }
    }

    public static void diagonAlleyGetsYouOutWhenTheFloorIsGone(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        rebuild(alley);
        ServerPlayer player = visitor(helper);
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        BlockPos arrival = layout(alley).arrival();

        alley.setBlock(arrival.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        player.moveTo(0.5, 20, 0.5);
        PlayerTickHandler.onPlayerTick(player);
        helper.assertTrue(DiagonAlley.isInside(player), "Sent away with a safe spot close by");
        helper.assertTrue(player.position().distanceTo(layout(alley).arrivalSpot()) < 6, "Not put near the arch");
        assertStandsSafely(helper, player);

        BlockPos.betweenClosed(arrival.offset(-7, -15, -7), arrival.offset(7, 8, 7))
                .forEach(pos -> alley.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS
                        | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS));
        player.moveTo(0.5, 20, 0.5);
        PlayerTickHandler.onPlayerTick(player);
        helper.assertFalse(DiagonAlley.isInside(player), "Left falling over a floor that is gone");

        sendAway(player);
        rebuild(alley);
    }

    private record Click(Block block, Item item, Direction face) {
    }

    private static final class Visitor extends ServerPlayer {
        private final List<Component> heard;

        private Visitor(ServerLevel level, List<Component> heard) {
            super(level.getServer(), level, new GameProfile(UUID.randomUUID(), "visitor"),
                    ClientInformation.createDefault());
            this.heard = heard;
        }

        @Override
        public void displayClientMessage(Component message, boolean actionBar) {
            heard.add(message);
        }
    }

    private static void expect(List<String> broken, boolean kept, String what) {
        if (!kept) {
            broken.add(what);
        }
    }

    private static void report(GameTestHelper helper, List<String> broken) {
        helper.assertTrue(broken.isEmpty(), String.join("; ", broken));
    }

    private static void stage(ServerLevel alley) {
        rebuild(alley);
        BlockPos.betweenClosed(-5, 74, -5, 5, 79, 5).forEach(pos -> alley.setBlock(pos,
                (pos.getY() == 74 ? Blocks.STONE : Blocks.AIR).defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS));
    }

    private static List<Entity> stageEntities(ServerLevel alley) {
        return alley.getEntities((Entity) null, new AABB(-6, 73, -6, 6, 80, 6),
                entity -> !(entity instanceof Player));
    }

    private static ServerPlayer visitor(GameTestHelper helper) {
        return visitor(helper, traveller(helper));
    }

    private static ServerPlayer visitor(GameTestHelper helper, ServerPlayer player) {
        if (player instanceof Visitor) {
            connect(helper, player);
        }
        DiagonAlley.enter(player, WayBack.of(player));
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        player.moveTo(0.5, 75, 0.5, 0, 0);
        return player;
    }

    private static InteractionResult click(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face) {
        return player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false));
    }

    private static void useItem(ServerPlayer player, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    private static void lookDown(ServerPlayer player) {
        player.moveTo(0.5, 75, 0.5, 0, 90);
    }

    private static void lookFromTheSide(ServerPlayer player, Vec3 target) {
        player.moveTo(0.5, 75, 2.8, 180, 0);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, target);
    }

    private static List<Click> clicks() {
        return List.of(
                new Click(Blocks.STONE, Items.COBBLESTONE, Direction.UP),
                new Click(Blocks.STONE, Items.FLINT_AND_STEEL, Direction.UP),
                new Click(Blocks.STONE, Items.FIRE_CHARGE, Direction.UP),
                new Click(Blocks.DIRT, Items.IRON_HOE, Direction.UP),
                new Click(Blocks.OAK_LOG, Items.IRON_AXE, Direction.UP),
                new Click(Blocks.COMPOSTER, Items.PUMPKIN_PIE, Direction.UP),
                new Click(Blocks.WATER_CAULDRON, Items.BUCKET, Direction.UP),
                new Click(Blocks.FLOWER_POT, Items.POPPY, Direction.UP),
                new Click(Blocks.CANDLE, Items.FLINT_AND_STEEL, Direction.UP),
                new Click(Blocks.CAKE, Items.AIR, Direction.UP),
                new Click(Blocks.JUKEBOX, Items.MUSIC_DISC_CAT, Direction.UP),
                new Click(Blocks.LECTERN, Items.WRITABLE_BOOK, Direction.UP),
                new Click(Blocks.RESPAWN_ANCHOR, Items.GLOWSTONE, Direction.UP),
                new Click(Blocks.STONE, Items.ARMOR_STAND, Direction.UP),
                new Click(Blocks.STONE, Items.ITEM_FRAME, Direction.NORTH),
                new Click(Blocks.STONE, Items.PAINTING, Direction.NORTH),
                new Click(Blocks.OBSIDIAN, Items.END_CRYSTAL, Direction.UP),
                new Click(Blocks.RAIL, Items.MINECART, Direction.UP),
                new Click(Blocks.STONE, Items.VILLAGER_SPAWN_EGG, Direction.UP));
    }

    private static boolean changes(ServerLevel alley, ServerPlayer player, Click click) {
        BlockPos pos = new BlockPos(2, 75, 0);
        BlockState state = click.block() == Blocks.WATER_CAULDRON
                ? click.block().defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)
                : click.block().defaultBlockState();
        alley.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        player.getFoodData().setFoodLevel(10);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(click.item()));
        BlockPos beside = pos.relative(click.face());
        click(player, alley, pos, click.face());
        boolean changed = alley.getBlockState(pos) != state || !alley.getBlockState(beside).isAir()
                || !stageEntities(alley).isEmpty();
        stageEntities(alley).forEach(Entity::discard);
        for (BlockPos clear : List.of(pos.above(), beside, pos)) {
            alley.setBlock(clear, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE
                    | Block.UPDATE_SUPPRESS_DROPS);
        }
        return changed;
    }

    private static void frostWalk(ServerLevel level, ServerPlayer player, Vec3 at) {
        player.moveTo(at.x, at.y, at.z);
        player.setOnGround(true);
        ItemStack boots = new ItemStack(Items.DIAMOND_BOOTS);
        boots.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FROST_WALKER), 2);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        EnchantmentHelper.runLocationChangedEffects(level, player);
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
    }

    private static InteractionResult cast(ServerPlayer player, String spell) {
        WizardData data = WizardData.get(player);
        data.getSpellKnowledge().learnSpell(spell);
        data.getSelectedSpell().setSelectedSpell(spell);
        data.getMana().setMana(data.getMana().getMaxMana());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
        return player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    private static boolean castAtFeet(ServerLevel alley, ServerPlayer player, BlockPos floor, BlockState block,
                                      String spell) {
        alley.setBlock(floor, block, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        alley.setBlock(floor.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS
                | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        lookDown(player);
        cast(player, spell);
        boolean changed = alley.getBlockState(floor) != block || !alley.getBlockState(floor.above()).isAir();
        alley.setBlock(floor.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS
                | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        alley.setBlock(floor, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return changed;
    }

    private static int markOnDisk(Path file) {
        try {
            return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("data")
                    .getInt("BuiltVersion");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static boolean isOnDisk(ServerLevel level, BlockPos pos, String block) {
        CompoundTag chunk = level.getChunkSource().chunkMap.read(new ChunkPos(pos)).join().orElseThrow();
        return chunk.getList("sections", Tag.TAG_COMPOUND).stream()
                .flatMap(section -> ((CompoundTag) section).getCompound("block_states")
                        .getList("palette", Tag.TAG_COMPOUND).stream())
                .anyMatch(entry -> ((CompoundTag) entry).getString("Name").equals(block));
    }

    public static void diagonAlleyHasAShopkeeperBehindEveryCounter(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsPeopled(helper, alley)
                .thenIdle(40)
                .thenExecute(() -> {
                    assertKeepers(helper, alley);
                    JsonObject lang = readLang();
                    for (AlleyLayout.Shop shop : Shopkeepers.shops(layout(alley))) {
                        Wizard keeper = keeper(alley, shop.id());
                        helper.assertTrue(keeper.getUUID().equals(Shopkeepers.uuid(shop.id())),
                                shop.name() + " has a keeper of its own making");
                        helper.assertTrue(keeper.isPersistenceRequired() && keeper.shouldBeSaved(),
                                "The keeper of " + shop.name() + " would be lost");
                        helper.assertTrue(lang.has("entity.harrypottermod.wizard." + shop.id().getSerializedName()),
                                "The keeper of " + shop.name() + " has no name");
                        List<ShopTrades.Goods> goods = ShopTrades.of(shop.id());
                        helper.assertValueEqual(keeper.getOffers().size(), goods.size(), "offers at " + shop.name());
                        for (int i = 0; i < goods.size(); i++) {
                            MerchantOffer offer = keeper.getOffers().get(i);
                            helper.assertTrue(ItemStack.matches(offer.getResult(), goods.get(i).stack())
                                            && offer.getBaseCostA().is(Items.EMERALD)
                                            && offer.getBaseCostA().getCount() == goods.get(i).price(),
                                    shop.name() + " does not sell what the table says: " + offer.getResult());
                        }
                        helper.assertValueEqual(keeper.getLook(), Shopkeepers.look(shop.id()), "look at " + shop.name());
                        for (AlleyLayout.Shop other : Shopkeepers.shops(layout(alley))) {
                            helper.assertTrue(other == shop || !other.door().closerThan(shop.door(), 18)
                                            || Shopkeepers.look(other.id()) != Shopkeepers.look(shop.id()),
                                    shop.name() + " and " + other.name() + " next door look the same");
                        }
                    }
                })
                .thenSucceed();
    }

    public static void diagonAlleyKeepsItsShopkeepersThroughAReload(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        ChunkPos middle = DiagonAlley.middleChunk(server);
        int radius = DiagonAlley.chunkRadius(server);
        Wizard[] before = new Wizard[1];
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> {
                    Wizard keeper = keeper(alley, ShopName.SCRIBBULUS);
                    long now = alley.getGameTime();
                    long day = alley.getDayTime() / 24000;
                    keeper.getOffers().get(0).increaseUses();
                    helper.assertTrue(keeper.restockIfDue(now - Wizard.RESTOCK_GAP, day), "No first restock");
                    keeper.getOffers().get(0).increaseUses();
                    helper.assertTrue(keeper.restockIfDue(now, day), "No second restock");
                    keeper.getOffers().get(0).increaseUses();
                    before[0] = keeper;
                    letTheStreetGo(alley);
                })
                .thenWaitUntil(() -> helper.assertTrue(Shopkeepers.shops(layout(alley)).stream()
                        .noneMatch(shop -> alley.areEntitiesLoaded(ChunkPos.asLong(shop.counter().cell()))
                                || alley.getEntity(Shopkeepers.uuid(shop.id())) != null), "The shops are still loaded"))
                .thenIdle(40)
                .thenExecute(() -> {
                    helper.assertTrue(alley.getEntities(HarryPotterEntities.WIZARD.get(), wizard -> true).isEmpty(),
                            "Someone was made for a street that is not loaded");
                    keepLoaded(alley, middle, radius + 2);
                })
                .thenWaitUntil(() -> assertKeepers(helper, alley))
                .thenIdle(40)
                .thenExecute(() -> {
                    assertKeepers(helper, alley);
                    Wizard keeper = keeper(alley, ShopName.SCRIBBULUS);
                    helper.assertTrue(keeper != before[0], "The keeper was never unloaded");
                    helper.assertValueEqual(keeper.getOffers().get(0).getUses(), 1, "uses after a reload");
                    helper.assertFalse(keeper.restockIfDue(alley.getGameTime() + Wizard.RESTOCK_GAP,
                            alley.getDayTime() / 24000), "A third restock after a reload");
                })
                .thenSucceed();
    }

    public static void diagonAlleyBringsBackALostShopkeeper(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        ServerPlayer[] visitor = new ServerPlayer[1];
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> {
                    visitor[0] = visitor(helper);
                    keeper(alley, ShopName.SCRIBBULUS).discard();
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                            "kill " + Shopkeepers.uuid(ShopName.POTAGES_CAULDRONS));
                    Vec3 away = layout(alley).arrivalSpot();
                    keeper(alley, ShopName.WISEACRES).teleportTo(away.x, away.y, away.z);
                })
                .thenWaitUntil(() -> assertKeepers(helper, alley))
                .thenIdle(60)
                .thenExecute(() -> {
                    assertKeepers(helper, alley);
                    sendAway(visitor[0]);
                })
                .thenSucceed();
    }

    public static void diagonAlleyKeepsItsPeopleSafeAndTrading(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        onceTheStreetIsPeopled(helper, alley).thenExecute(() -> {
            ServerPlayer player = visitor(helper);
            ServerPlayer other = visitor(helper);
            Wizard keeper = keeper(alley, ShopName.SCRIBBULUS);
            player.moveTo(keeper.position());
            other.moveTo(keeper.position());
            float health = keeper.getHealth();
            for (DamageSource source : List.of(alley.damageSources().playerAttack(player),
                    alley.damageSources().mobAttack(EntityType.HUSK.create(alley)), alley.damageSources().magic())) {
                helper.assertFalse(keeper.hurt(source, 100), "A keeper was hurt by " + source.getMsgId());
            }
            helper.assertValueEqual(keeper.getHealth(), health, "the keeper's health");
            helper.assertFalse(keeper.addEffect(new MobEffectInstance(MobEffects.POISON, 100), player),
                    "A keeper was poisoned");
            helper.assertFalse(keeper.startRiding(new Boat(alley, keeper.getX(), keeper.getY(), keeper.getZ()), true),
                    "A keeper got in a boat");
            helper.assertTrue(keeper.changeDimension(new DimensionTransition(server.overworld(), Vec3.ZERO,
                    Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING)) == null, "A keeper left the alley");
            helper.assertFalse(keeper.canBeLeashed() || keeper.isPushable(), "A keeper can be led or pushed away");
            Component name = keeper.getCustomName();
            ItemStack tag = new ItemStack(Items.NAME_TAG);
            tag.set(DataComponents.CUSTOM_NAME, Component.literal("Dudley"));
            player.setItemInHand(InteractionHand.MAIN_HAND, tag);
            player.interactOn(keeper, InteractionHand.MAIN_HAND);
            helper.assertValueEqual(keeper.getCustomName(), name, "the keeper's name after a name tag");

            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.interactOn(keeper, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.containerMenu instanceof MerchantMenu, "The keeper does not trade");
            other.interactOn(keeper, InteractionHand.MAIN_HAND);
            helper.assertTrue(other.containerMenu == other.inventoryMenu, "Two people trade with one keeper");
            MerchantMenu menu = (MerchantMenu) player.containerMenu;
            menu.getSlot(0).set(new ItemStack(Items.EMERALD, 64));
            helper.assertFalse(menu.quickMoveStack(player, 2).isEmpty(), "Nothing could be bought");
            helper.assertTrue(keeper.getOffers().get(0).getUses() > 0, "A sale was not counted");
            player.closeContainer();
            helper.assertTrue(keeper.getTradingPlayer() == null, "The keeper is still trading");

            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    "kill " + keeper.getUUID());
            helper.assertFalse(keeper.isAlive(), "/kill does not work on a keeper");
            keeper.discard();
            sendAway(player, other);
        }).thenWaitUntil(() -> assertKeepers(helper, alley)).thenSucceed();
    }

    public static void shopkeeperRestocksTwiceADay(GameTestHelper helper) {
        layFloor(helper);
        Wizard keeper = helper.spawn(HarryPotterEntities.WIZARD.get(), new BlockPos(3, 2, 3));
        keeper.keepShop(ShopName.SCRIBBULUS);
        MerchantOffer offer = keeper.getOffers().get(0);
        helper.assertFalse(keeper.restockIfDue(1000, 0), "Restocked with nothing sold");
        offer.increaseUses();
        helper.assertTrue(keeper.restockIfDue(1000, 0), "No first restock");
        offer.increaseUses();
        helper.assertFalse(keeper.restockIfDue(999 + Wizard.RESTOCK_GAP, 0), "Restocked again too soon");
        helper.assertTrue(keeper.restockIfDue(1000 + Wizard.RESTOCK_GAP, 0), "No second restock");
        offer.increaseUses();

        Wizard loaded = HarryPotterEntities.WIZARD.get().create(helper.getLevel());
        loaded.load(keeper.saveWithoutId(new CompoundTag()));
        keeper.discard();
        helper.assertTrue(loaded.isShopkeeper() && loaded.getShop() == ShopName.SCRIBBULUS,
                "A keeper forgot who they are");
        helper.assertValueEqual(loaded.getOffers().get(0).getUses(), 1, "uses that were saved");
        helper.assertFalse(loaded.restockIfDue(1000 + 2 * Wizard.RESTOCK_GAP, 0), "A third restock in one day");
        helper.assertTrue(loaded.restockIfDue(1000 + 2 * Wizard.RESTOCK_GAP, 1), "No restock the next day");
        helper.assertValueEqual(loaded.getOffers().get(0).getUses(), 0, "uses after restocking");
        helper.succeed();
    }

    public static void shopGoodsNeverPayForThemselves(GameTestHelper helper) {
        for (ShopName shop : ShopName.values()) {
            List<String> keys = ShopTrades.of(shop).stream().map(ShopTrades.Goods::key).toList();
            helper.assertTrue(Set.copyOf(keys).size() == keys.size(), shop + " sells the same thing twice");
        }
        Map<Item, Double> villagersPay = new HashMap<>();
        for (Int2ObjectMap<VillagerTrades.ItemListing[]> levels : VillagerTrades.TRADES.values()) {
            for (VillagerTrades.ItemListing[] listings : levels.values()) {
                for (VillagerTrades.ItemListing listing : listings) {
                    MerchantOffer offer;
                    try {
                        offer = listing.getOffer(null, RandomSource.create(0));
                    } catch (NullPointerException needsAVillager) {
                        continue;
                    }
                    if (offer != null && offer.getResult().is(Items.EMERALD)) {
                        int asked = offer.getBaseCostA().getCount();
                        int curedAndHeroic = Math.max(1, asked - Mth.floor(150 * offer.getPriceMultiplier())
                                - Math.max(1, (int) (0.55 * asked)));
                        villagersPay.merge(offer.getBaseCostA().getItem(),
                                (double) offer.getResult().getCount() / curedAndHeroic, Math::max);
                    }
                }
            }
        }
        helper.assertTrue(villagersPay.containsKey(Items.PAPER), "No villager trades were read");
        Map<Item, Double> cost = new HashMap<>();
        for (ShopName shop : ShopName.values()) {
            List<ShopTrades.Goods> goods = ShopTrades.of(shop);
            if (goods.isEmpty()) {
                continue;
            }
            helper.assertTrue(goods.size() >= 4 && goods.size() <= 6, shop + " has " + goods.size() + " offers");
            for (ShopTrades.Goods sold : goods) {
                helper.assertTrue(sold.item() != Items.AIR && sold.item() != Items.EMERALD && !sold.stack().isEmpty()
                        && sold.stack().getCount() == sold.count(), shop + " sells a bad item: " + sold);
                helper.assertTrue(sold.price() >= 1 && sold.price() <= 64 && sold.maxUses() > 0,
                        shop + " has a bad price: " + sold);
                cost.merge(sold.item(), (double) sold.price() / sold.count(), Math::min);
            }
        }
        addWhatCanBeMadeFrom(helper.getLevel(), cost);
        helper.assertTrue(cost.containsKey(Items.BONE_MEAL), "No recipes were read");
        List<String> broken = new ArrayList<>();
        cost.forEach((item, emeralds) -> expect(broken, villagersPay.getOrDefault(item, 0.0) <= emeralds + 1.0E-9,
                "A villager pays " + villagersPay.getOrDefault(item, 0.0) + " for " + item + " that costs " + emeralds));
        report(helper, broken);
        helper.succeed();
    }

    private static void addWhatCanBeMadeFrom(ServerLevel level, Map<Item, Double> cost) {
        for (int step = 0; step < 8; step++) {
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
                Recipe<?> recipe = holder.value();
                ItemStack result = recipe.getResultItem(level.registryAccess());
                List<Ingredient> needed = recipe.getIngredients().stream()
                        .filter(ingredient -> !ingredient.isEmpty())
                        .toList();
                List<OptionalDouble> prices = needed.stream()
                        .map(ingredient -> Arrays.stream(ingredient.getItems())
                                .map(ItemStack::getItem)
                                .filter(cost::containsKey)
                                .mapToDouble(cost::get)
                                .min())
                        .toList();
                if (!result.isEmpty() && !needed.isEmpty() && prices.stream().allMatch(OptionalDouble::isPresent)) {
                    cost.merge(result.getItem(),
                            prices.stream().mapToDouble(OptionalDouble::getAsDouble).sum() / result.getCount(),
                            Math::min);
                }
            }
        }
    }

    public static void diagonAlleyKeepsItsPeopleFromSpells(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsPeopled(helper, alley).thenExecute(() -> {
            ServerPlayer player = visitor(helper);
            Wizard shopper = HarryPotterEntities.WIZARD.get().create(alley);
            Vec3 open = layout(alley).arrivalSpot();
            shopper.moveTo(open.x, open.y, open.z, 0, 0);
            alley.addFreshEntity(shopper);
            List<String> broken = new ArrayList<>();
            assertSpellsCannotTouch(helper, broken, player, keeper(alley, ShopName.SCRIBBULUS), "a keeper");
            assertSpellsCannotTouch(helper, broken, player, shopper, "a shopper");
            sendAway(player);
            report(helper, broken);
        }).thenSucceed();
    }

    private static void assertSpellsCannotTouch(GameTestHelper helper, List<String> broken, ServerPlayer player,
                                                Wizard wizard, String who) {
        ServerLevel alley = (ServerLevel) wizard.level();
        Vec3 spot = wizard.position();
        float health = wizard.getHealth();
        Vec3 front = Vec3.directionFromRotation(0, wizard.getYRot());
        Vec3 stand = spot.add(front.scale(2));
        BlockHitResult nothing = BlockHitResult.miss(spot, Direction.UP, BlockPos.containing(spot));
        player.moveTo(stand.x, stand.y, stand.z);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, wizard.getBoundingBox().getCenter());
        expect(broken, SpellTargets.findLiving(player, 8, 0.7) != wizard, "A spell can aim at " + who);
        SpellRegistry.getAllSpells().forEach((id, spell) -> {
            if (id.equals("avada_kedavra")) {
                return;
            }
            player.moveTo(stand.x, stand.y, stand.z);
            player.lookAt(EntityAnchorArgument.Anchor.EYES, wizard.getBoundingBox().getCenter());
            spell.cast(player, alley, nothing, 1);
            Vec3 pushed = wizard.getDeltaMovement();
            expect(broken, wizard.getHealth() == health && wizard.getRemainingFireTicks() <= 0
                            && wizard.getActiveEffects().isEmpty() && wizard.position().equals(spot)
                            && pushed.horizontalDistance() < 0.01 && pushed.y < 0.01,
                    id + " touched " + who);
            wizard.clearFire();
            wizard.removeAllEffects();
            wizard.setDeltaMovement(Vec3.ZERO);
            wizard.setPos(spot);
            wizard.setHealth(health);
        });
        AvadaKedavraEntity curse = new AvadaKedavraEntity(alley, player);
        Vec3 start = spot.add(front.scale(0.75));
        curse.setPos(start.x, spot.y + 1.2, start.z);
        curse.shoot(-front.x, 0, -front.z, 1, 0);
        alley.addFreshEntity(curse);
        for (int i = 0; i < 10 && !curse.isRemoved(); i++) {
            alley.tickNonPassenger(curse);
        }
        helper.assertTrue(curse.struckAt().isPresent(), "The curse did not reach " + who);
        expect(broken, wizard.isAlive(), "The killing curse killed " + who);
    }

    public static void shopkeeperTakesItsGoodsFromTheTable(GameTestHelper helper) {
        layFloor(helper);
        Wizard keeper = helper.spawn(HarryPotterEntities.WIZARD.get(), new BlockPos(3, 2, 3));
        keeper.keepShop(ShopName.SCRIBBULUS);
        keeper.getOffers().get(0).increaseUses();
        keeper.getOffers().get(0).increaseUses();
        keeper.getOffers().get(2).increaseUses();
        CompoundTag saved = keeper.saveWithoutId(new CompoundTag());
        keeper.discard();

        MerchantOffers old = new MerchantOffers();
        old.add(new MerchantOffer(new ItemCost(Items.EMERALD, 40), new ItemStack(Items.DIRT), 99, 1, 0));
        saved.put("Offers", MerchantOffers.CODEC.encodeStart(
                helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE), old).getOrThrow());
        saved.getCompound("Uses").remove("minecraft:paper");
        saved.getCompound("Uses").putInt("minecraft:dirt", 5);
        saved.putInt("Look", 5);
        saved.putString("CustomName", "\"Dudley\"");
        Wizard loaded = HarryPotterEntities.WIZARD.get().create(helper.getLevel());
        loaded.load(saved);

        List<ShopTrades.Goods> goods = ShopTrades.of(ShopName.SCRIBBULUS);
        helper.assertValueEqual(loaded.getOffers().size(), goods.size(), "offers after loading");
        for (int i = 0; i < goods.size(); i++) {
            MerchantOffer offer = loaded.getOffers().get(i);
            helper.assertTrue(ItemStack.matches(offer.getResult(), goods.get(i).stack())
                    && offer.getBaseCostA().getCount() == goods.get(i).price(), "An old offer is left: "
                    + offer.getResult() + " for " + offer.getBaseCostA());
            helper.assertValueEqual(offer.getUses(), i == 0 ? 2 : 0, "uses of offer " + i);
        }
        helper.assertValueEqual(loaded.getLook(), Shopkeepers.look(ShopName.SCRIBBULUS), "look after loading");
        helper.assertValueEqual(loaded.getCustomName(),
                Component.translatable("entity.harrypottermod.wizard.scribbulus"), "name after loading");
        helper.succeed();
    }

    public static void diagonAlleyGivesAStrayKeeperItsShopBack(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        Wizard[] stray = new Wizard[2];
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> {
                    stray[0] = keeper(alley, ShopName.SCRIBBULUS);
                    stray[1] = keeper(alley, ShopName.OWL_POST);
                    CompoundTag unknown = stray[0].saveWithoutId(new CompoundTag());
                    unknown.putString("Shop", "a_shop_that_closed");
                    stray[0].load(unknown);
                    CompoundTag missing = stray[1].saveWithoutId(new CompoundTag());
                    missing.remove("Shop");
                    stray[1].load(missing);
                    helper.assertTrue(stray[0].getShop() == null && stray[1].getShop() == null, "They have a shop");
                })
                .thenWaitUntil(() -> assertKeepers(helper, alley))
                .thenExecute(() -> helper.assertTrue(keeper(alley, ShopName.SCRIBBULUS) == stray[0]
                        && keeper(alley, ShopName.OWL_POST) == stray[1], "A keeper was replaced"))
                .thenSucceed();
    }

    public static void diagonAlleyShutsItsDoorsForAVisit(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsPeopled(helper, alley).thenExecute(() -> {
            AlleyCrowd.tick(alley);
            List<BlockPos> doors = layout(alley).shops().stream()
                    .map(AlleyLayout.Shop::door)
                    .filter(door -> alley.getBlockState(door).getBlock() instanceof DoorBlock)
                    .toList();
            helper.assertTrue(doors.size() > 10, "Only " + doors.size() + " shop doors");
            for (BlockPos door : doors) {
                BlockState state = alley.getBlockState(door);
                ((DoorBlock) state.getBlock()).setOpen(null, alley, state, door, true);
                helper.assertTrue(isOpenDoor(alley, door), "A door could not be opened");
            }
            ServerPlayer player = visitor(helper);
            AlleyCrowd.sendOneMore(alley);
            helper.assertTrue(doors.stream().noneMatch(door -> isOpenDoor(alley, door)), "A door was left open");
            sendAway(player);
        }).thenSucceed();
    }

    public static void diagonAlleyIsAlreadyBusyWhenSomeoneArrives(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsPeopled(helper, alley).thenExecute(() -> {
            AlleyCrowd.tick(alley);
            ServerPlayer player = visitor(helper);
            Vec3 arrival = layout(alley).arrivalSpot();
            player.moveTo(arrival.x, arrival.y, arrival.z);
            AlleyCrowd.sendOneMore(alley);
            List<? extends Wizard> shoppers = shoppers(alley);
            helper.assertTrue(shoppers.size() >= 12, "Only " + shoppers.size() + " shoppers when someone arrives");
            for (Wizard shopper : shoppers) {
                helper.assertTrue(shopper.distanceTo(player) > 12, "A shopper appeared at " + shopper.position());
            }
            double length = shoppers.stream().mapToDouble(Wizard::getZ).max().orElseThrow()
                    - shoppers.stream().mapToDouble(Wizard::getZ).min().orElseThrow();
            helper.assertTrue(length > 70, "The shoppers only fill " + length + " blocks of the street");
            Map<Integer, Long> looks = shoppers.stream()
                    .collect(Collectors.groupingBy(Wizard::getLook, Collectors.counting()));
            helper.assertTrue(looks.values().stream().allMatch(same -> same <= 2), "Too many look the same: " + looks);
            sendAway(player);
        }).thenSucceed();
    }

    public static void shoppersShareADoor(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ServerPlayer[] visitor = new ServerPlayer[1];
        Wizard[] walkers = new Wizard[2];
        AlleyLayout.Shop shop = layout(alley).shops().get(3);
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> {
                    visitor[0] = visitor(helper);
                    Vec3 watching = Vec3.atBottomCenterOf(shop.doorstep().relative(shop.counter().facing(), 3));
                    visitor[0].moveTo(watching.x, watching.y, watching.z);
                    shoppers(alley).forEach(Entity::discard);
                    walkers[0] = comingOut(alley, shop, Vec3.atBottomCenterOf(shop.door()));
                })
                .thenWaitUntil(() -> helper.assertTrue(isOpenDoor(alley, shop.door()), "The door stays shut"))
                .thenExecute(() -> walkers[1] = comingOut(alley, shop, Vec3.atBottomCenterOf(shop.doorstep())))
                .thenWaitUntil(() -> helper.assertTrue(walkers[1].route().isEmpty(), "The second is not out"))
                .thenExecute(() -> {
                    helper.assertFalse(walkers[0].route().isEmpty(), "The first was out already");
                    helper.assertTrue(isOpenDoor(alley, shop.door()), "The door was shut on someone coming out");
                })
                .thenWaitUntil(() -> helper.assertTrue(walkers[0].route().isEmpty(), "The first is not out"))
                .thenExecute(() -> {
                    helper.assertFalse(isOpenDoor(alley, shop.door()), "The door was left open");
                    sendAway(visitor[0]);
                })
                .thenSucceed();
    }

    private static Wizard comingOut(ServerLevel alley, AlleyLayout.Shop shop, Vec3 from) {
        Wizard walker = HarryPotterEntities.WIZARD.get().create(alley);
        walker.moveTo(from);
        walker.route().add(new ShoppingGoal.Stop(Vec3.atBottomCenterOf(shop.doorstep()), ShoppingGoal.Kind.OUT,
                shop.door(), 0));
        alley.addFreshEntity(walker);
        return walker;
    }

    private static boolean isOpenDoor(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN);
    }

    public static void diagonAlleyFillsWithShoppers(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ServerPlayer[] visitor = new ServerPlayer[1];
        Map<UUID, Integer> atTheArch = new HashMap<>();
        boolean[] looked = new boolean[1];
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> visitor[0] = visitor(helper))
                .thenWaitUntil(() -> helper.assertTrue(shoppers(alley).size() >= 5, "Too few shoppers"))
                .thenExecuteFor(600, () -> {
                    AlleyLayout layout = layout(alley);
                    List<? extends Wizard> shoppers = shoppers(alley);
                    helper.assertTrue(shoppers.size() <= AlleyCrowd.LIMIT, shoppers.size() + " shoppers");
                    for (Wizard shopper : shoppers) {
                        helper.assertTrue(AABB.of(layout.bounds()).contains(shopper.position()),
                                "A shopper left the street: " + shopper.position());
                        helper.assertFalse(shopper.shouldBeSaved(), "A shopper would be saved");
                        helper.assertFalse(shopper.isInWater(), "A shopper is in the water: " + shopper.position());
                        if (shopper.position().distanceTo(layout.arrivalSpot()) < 1) {
                            helper.assertTrue(atTheArch.merge(shopper.getUUID(), 1, Integer::sum) < 100,
                                    "A shopper is standing where people arrive");
                        }
                        looked[0] |= layout.shops().stream().anyMatch(shop ->
                                shopper.position().distanceTo(Vec3.atBottomCenterOf(shop.window())) < 1);
                    }
                })
                .thenExecute(() -> {
                    helper.assertTrue(looked[0], "Nobody looked in a window");
                    sendAway(visitor[0]);
                })
                .thenWaitUntil(() -> helper.assertTrue(shoppers(alley).isEmpty()
                        && DiagonAlleySite.of(alley).crowd().isEmpty(), "Shoppers stayed with nobody there"))
                .thenSucceed();
    }

    public static void shopperWalksFromDoorToDoor(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        ServerPlayer[] visitor = new ServerPlayer[1];
        List<Wizard> walkers = new ArrayList<>();
        List<BlockPos> doors = new ArrayList<>();
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> {
                    visitor[0] = visitor(helper);
                    AlleyLayout layout = layout(alley);
                    RandomSource random = RandomSource.create(7);
                    for (int i = 0; i < 3; i++) {
                        AlleyLayout.Shop from = layout.shops().get(3 + i * 4);
                        List<ShoppingGoal.Stop> route = AlleyCrowd.route(layout, random, from);
                        Wizard walker = HarryPotterEntities.WIZARD.get().create(alley);
                        walker.moveTo(Vec3.atBottomCenterOf(from.door()));
                        walker.route().addAll(route);
                        helper.assertTrue(alley.addFreshEntity(walker), "A shopper could not be added");
                        walkers.add(walker);
                        doors.add(from.door());
                    }
                })
                .thenWaitUntil(() -> helper.assertTrue(doors.stream()
                        .allMatch(door -> alley.getBlockState(door).getValue(DoorBlock.OPEN)), "The doors stay shut"))
                .thenWaitUntil(() -> helper.assertTrue(walkers.stream().allMatch(Wizard::isRemoved),
                        "A shopper is still out"))
                .thenExecute(() -> {
                    for (Wizard walker : walkers) {
                        ShoppingGoal.Stop last = walker.route().peek();
                        helper.assertTrue(last != null && last.kind() == ShoppingGoal.Kind.IN,
                                "A shopper gave up at " + walker.position() + " on the way to " + last);
                    }
                    for (AlleyLayout.Shop shop : layout(alley).shops()) {
                        Vec3 door = Vec3.atBottomCenterOf(shop.door());
                        helper.assertTrue(!isOpenDoor(alley, shop.door()) || shoppers(alley).stream()
                                        .anyMatch(someone -> someone.position().distanceTo(door) < 2.5),
                                "The door of " + shop.name() + " was left open");
                    }
                    sendAway(visitor[0]);
                })
                .thenSucceed();
    }

    public static void diagonAlleyCanBeWalkedByItsPeople(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        onceTheStreetIsPeopled(helper, alley).thenExecute(() -> {
            AlleyLayout layout = layout(alley);
            RandomSource random = RandomSource.create(1);
            Set<List<BlockPos>> legs = new LinkedHashSet<>();
            for (int i = 0; i < 400; i++) {
                int pick = i % (layout.shops().size() + 1);
                AlleyLayout.Shop from = pick == layout.shops().size() ? null : layout.shops().get(pick);
                BlockPos at = from == null
                        ? layout.entrances().get(i % layout.entrances().size())
                        : from.doorstep();
                for (ShoppingGoal.Stop stop : AlleyCrowd.route(layout, random, from)) {
                    if (stop.kind() == ShoppingGoal.Kind.OUT || stop.kind() == ShoppingGoal.Kind.IN) {
                        continue;
                    }
                    BlockPos to = BlockPos.containing(stop.pos());
                    if (!to.equals(at)) {
                        legs.add(List.of(at, to));
                    }
                    at = to;
                }
            }
            Wizard probe = HarryPotterEntities.WIZARD.get().create(alley);
            for (List<BlockPos> leg : legs) {
                probe.moveTo(Vec3.atBottomCenterOf(leg.get(0)));
                probe.setOnGround(true);
                var path = probe.getNavigation().createPath(leg.get(1), 0);
                helper.assertTrue(path != null && path.canReach(),
                        "No way from " + leg.get(0).toShortString() + " to " + leg.get(1).toShortString());
            }
        }).thenSucceed();
    }

    public static void diagonAlleyPeopleAreCheapToRun(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        ServerPlayer[] visitor = new ServerPlayer[1];
        long[] spent = new long[2];
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> visitor[0] = visitor(helper))
                .thenWaitUntil(() -> {
                    AlleyCrowd.sendOneMore(alley);
                    helper.assertValueEqual(shoppers(alley).size(), AlleyCrowd.LIMIT, "shoppers");
                })
                .thenExecuteFor(400, () -> {
                    AlleyCrowd.sendOneMore(alley);
                    List<? extends Wizard> people = alley.getEntities(HarryPotterEntities.WIZARD.get(), w -> true);
                    long started = System.nanoTime();
                    people.forEach(alley::tickNonPassenger);
                    DiagonAlley.tick(server);
                    spent[0] += System.nanoTime() - started;
                    spent[1] += people.size();
                })
                .thenExecute(() -> {
                    double millis = spent[0] / 400 / 1_000_000.0;
                    HarryPotterMod.LOGGER.info("{} witches and wizards cost {} ms a tick", spent[1] / 400.0, millis);
                    sendAway(visitor[0]);
                    int expected = 15 + AlleyCrowd.LIMIT;
                    helper.assertTrue(spent[1] >= 400L * (expected - 3),
                            "Only " + spent[1] / 400.0 + " of " + expected + " people were measured");
                    helper.assertTrue(millis < 2, "The people of Diagon Alley cost " + millis + " ms a tick");
                })
                .thenSucceed();
    }

    public static void diagonAlleyGivesAReplacedStreetShopkeepers(GameTestHelper helper) {
        ServerLevel alley = alley(helper);
        MinecraftServer server = alley.getServer();
        onceTheStreetIsPeopled(helper, alley)
                .thenExecute(() -> {
                    DiagonAlleySite site = DiagonAlleySite.of(alley);
                    Wizard keeper = keeper(alley, ShopName.SCRIBBULUS);
                    site.setBuiltVersion(1);
                    DiagonAlley.replaceOldStreet(server);
                    helper.assertTrue(keeper(alley, ShopName.SCRIBBULUS) == keeper, "A keeper was replaced");
                    assertKeepers(helper, alley);

                    alley.getEntities(HarryPotterEntities.WIZARD.get(), w -> true).forEach(Entity::discard);
                    site.setBuiltVersion(0);
                    var old = DiagonAlleyStructure.DiagonAlleyPiece.hidden(new BlockPos(0, 64, 0),
                            DiagonAlley.OLLIVANDER);
                    old.postProcess(alley, alley.structureManager(), alley.getChunkSource().getGenerator(),
                            RandomSource.create(0), old.getBoundingBox(), new ChunkPos(0, 0), new BlockPos(0, 64, 0));
                    site.setBuiltVersion(1);
                    DiagonAlley.replaceOldStreet(server);
                })
                .thenWaitUntil(() -> assertKeepers(helper, alley))
                .thenSucceed();
    }

    private static GameTestSequence onceTheStreetIsPeopled(GameTestHelper helper, ServerLevel alley) {
        MinecraftServer server = alley.getServer();
        keepSpawnLoaded(helper.getLevel());
        return onceTheStreetIsLoaded(helper, alley)
                .thenExecute(() -> {
                    keepLoaded(alley, DiagonAlley.middleChunk(server), DiagonAlley.chunkRadius(server) + 2);
                    rebuild(alley);
                })
                .thenWaitUntil(() -> assertKeepers(helper, alley));
    }

    private static Wizard keeper(ServerLevel alley, ShopName shop) {
        return keepers(alley, shop).get(0);
    }

    private static List<? extends Wizard> keepers(ServerLevel alley, ShopName shop) {
        return alley.getEntities(HarryPotterEntities.WIZARD.get(),
                wizard -> wizard.isAlive() && wizard.isShopkeeper() && wizard.getShop() == shop);
    }

    private static List<? extends Wizard> shoppers(ServerLevel alley) {
        return alley.getEntities(HarryPotterEntities.WIZARD.get(),
                wizard -> wizard.isAlive() && !wizard.isShopkeeper());
    }

    private static void assertKeepers(GameTestHelper helper, ServerLevel alley) {
        helper.assertValueEqual(Shopkeepers.shops(layout(alley)).size(), 15, "shops with a keeper");
        for (AlleyLayout.Shop shop : layout(alley).shops()) {
            List<? extends Wizard> keepers = keepers(alley, shop.id());
            helper.assertValueEqual(keepers.size(), shop.id() == ShopName.OLLIVANDERS ? 0 : 1,
                    "keepers at " + shop.name());
            keepers.forEach(keeper -> helper.assertTrue(Shopkeepers.counter(shop).contains(keeper.position()),
                    "The keeper of " + shop.name() + " is at " + keeper.position()));
        }
    }

    private static ServerLevel alley(GameTestHelper helper) {
        ServerLevel alley = helper.getLevel().getServer().getLevel(DiagonAlley.LEVEL);
        helper.assertTrue(alley != null, "There is no Diagon Alley dimension");
        return alley;
    }

    private static void rebuild(ServerLevel alley) {
        alley.getEntities((Entity) null, AABB.of(layout(alley).bounds()).inflate(16),
                        entity -> !(entity instanceof Player) && !DiagonAlley.OLLIVANDER.equals(entity.getUUID()))
                .forEach(Entity::discard);
        DiagonAlleySite.of(alley).setBuiltVersion(0);
        DiagonAlley.build(alley);
    }

    private static AlleyLayout layout(ServerLevel level) {
        return AlleyLayout.of(level.getServer());
    }

    private static GameTestSequence onceTheStreetIsLoaded(GameTestHelper helper, ServerLevel alley) {
        DiagonAlley.build(alley);
        DiagonAlley.expectOllivander(alley);
        MinecraftServer server = alley.getServer();
        return helper.startSequence().thenWaitUntil(() -> {
            ChunkPos.rangeClosed(DiagonAlley.middleChunk(server), DiagonAlley.chunkRadius(server))
                    .forEach(chunk -> helper.assertTrue(alley.areEntitiesLoaded(chunk.toLong()),
                            "The street is not loaded at " + chunk));
            helper.assertTrue(alley.getEntity(DiagonAlley.OLLIVANDER) != null, "There is no Mr. Ollivander");
        });
    }

    private static List<BlockState> streetBlocks(ServerLevel alley) {
        return BlockPos.betweenClosedStream(layout(alley).bounds().inflatedBy(1))
                .map(alley::getBlockState)
                .toList();
    }

    private static boolean isOpenSpace(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static void assertStreetAsDesigned(GameTestHelper helper, ServerLevel alley) {
        HolderGetter<Block> blocks = alley.registryAccess().lookupOrThrow(Registries.BLOCK);
        for (AlleyLayout.Template part : layout(alley).templates()) {
            CompoundTag template = alley.getStructureManager().get(part.id()).orElseThrow().save(new CompoundTag());
            ListTag palette = template.getList("palette", Tag.TAG_COMPOUND);
            ListTag placed = template.getList("blocks", Tag.TAG_COMPOUND);
            helper.assertFalse(placed.isEmpty(), part.id() + " is empty");
            for (int i = 0; i < placed.size(); i++) {
                CompoundTag block = placed.getCompound(i);
                ListTag at = block.getList("pos", Tag.TAG_INT);
                BlockPos pos = part.pos().offset(at.getInt(0), at.getInt(1), at.getInt(2));
                BlockState expected = NbtUtils.readBlockState(blocks, palette.getCompound(block.getInt("state")));
                BlockState actual = alley.getBlockState(pos);
                helper.assertTrue(actual == expected || actual.is(arch()) && expected.isAir(),
                        "The street has " + actual + " instead of " + expected + " at " + pos.toShortString());
            }
        }
    }

    private static void assertOneOllivander(GameTestHelper helper, ServerLevel alley) {
        List<? extends Villager> villagers = alley.getEntities(EntityType.VILLAGER, villager -> true);
        helper.assertValueEqual(villagers.size(), 1, "villagers in Diagon Alley");
        helper.assertTrue(villagers.get(0).getUUID().equals(DiagonAlley.OLLIVANDER), "He is not Mr. Ollivander");
    }

    private static void assertAtHome(GameTestHelper helper, Villager ollivander) {
        AlleyLayout layout = layout((ServerLevel) ollivander.level());
        helper.assertTrue(ollivander.position().distanceTo(Vec3.atBottomCenterOf(layout.ollivander().cell())) < 0.5,
                "Mr. Ollivander is not in his shop: " + ollivander.position());
    }

    private static final class Crash extends RuntimeException {
    }

    private static ServerPlayer traveller(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "traveller");
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), profile, ClientInformation.createDefault());
        connect(helper, player);
        return player;
    }

    private static void connect(GameTestHelper helper, ServerPlayer player) {
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(helper.getLevel().getServer(), connection, player,
                CommonListenerCookie.createInitial(player.getGameProfile(), false));
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
    }

    private static ServerPlayer travellerAt(GameTestHelper helper, Vec3 relative) {
        ServerPlayer player = traveller(helper);
        player.moveTo(helper.absoluteVec(relative));
        return player;
    }

    private static void sendAway(ServerPlayer... players) {
        for (ServerPlayer player : players) {
            player.serverLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
        }
    }

    private static void assertStandsSafely(GameTestHelper helper, ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos feet = player.blockPosition();
        AABB body = player.getBoundingBox();
        helper.assertTrue(level.noCollision(player, body), "Inside a wall at " + player.position());
        helper.assertFalse(level.noBlockCollision(player, body.move(0, -0.6, 0)), "Over a drop at " + feet);
        for (BlockPos pos : List.of(feet, feet.above(), BlockPos.containing(player.position().add(0, -0.1, 0)))) {
            BlockState state = level.getBlockState(pos);
            helper.assertFalse(state.is(Blocks.LAVA) || state.is(Blocks.FIRE) || state.is(Blocks.MAGMA_BLOCK),
                    "Put in " + state + " at " + pos.toShortString());
        }
    }

    public static void handbookCoversContent(GameTestHelper helper) {
        List<HandbookEntry> entries = HandbookContent.entries();
        Map<String, HandbookEntry> byId = new HashMap<>();
        entries.forEach(entry -> helper.assertTrue(byId.put(entry.id(), entry) == null, "Two entries " + entry.id()));
        helper.assertValueEqual(entries.getFirst().id(), HandbookContent.NEXT_STEPS, "first handbook entry");
        for (HandbookTab tab : HandbookTab.values()) {
            helper.assertTrue(entries.stream().anyMatch(entry -> entry.tab() == tab), "Nothing under " + tab);
        }
        for (String spell : SpellRegistry.getAllSpells().keySet()) {
            helper.assertValueEqual(entries.stream().filter(entry -> spell.equals(entry.spell())).count(), 1L,
                    "entries for " + spell);
        }
        int shownKinds = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof WandItem || item instanceof ManaPotionItem) {
                shownKinds++;
                helper.assertValueEqual(entries.stream()
                        .filter(entry -> entry.title().equals(item.getDescription())).count(), 1L,
                        "entries for " + BuiltInRegistries.ITEM.getKey(item));
            }
        }
        helper.assertTrue(shownKinds > 0, "No wands or potions are registered");
        for (ShopName shop : WizardProgress.shops()) {
            HandbookEntry entry = byId.get("shop/" + shop.getSerializedName());
            helper.assertTrue(entry != null, "No entry for " + shop);
            long goods = entry.blocks().stream().filter(block -> block instanceof HandbookEntry.Block.Goods).count();
            if (shop == ShopName.OLLIVANDERS) {
                helper.assertTrue(goods > 0, "Mr. Ollivander sells nothing");
                for (HandbookEntry.Block block : entry.blocks()) {
                    if (block instanceof HandbookEntry.Block.Goods sold) {
                        helper.assertTrue(HandbookStock.sellLevels(sold.stack().getItem())
                                .contains(DiagonAlleyStructure.OLLIVANDER_LEVEL),
                                "Mr. Ollivander never sells " + sold.stack());
                    }
                }
            } else {
                helper.assertValueEqual(goods, (long) ShopTrades.of(shop).size(), "goods in " + shop);
            }
        }
        helper.assertValueEqual(entries.stream().filter(entry -> entry.id().startsWith("shop/")).count(),
                (long) WizardProgress.shops().size(), "shop entries");
        for (HandbookEntry entry : entries) {
            for (HandbookEntry.Block block : entry.blocks()) {
                for (String target : handbookTargets(block)) {
                    helper.assertTrue(byId.containsKey(target), entry.id() + " leads nowhere: " + target);
                }
            }
        }
    }

    public static void handbookKeysAreTranslated(GameTestHelper helper) {
        JsonObject lang = readLang();
        List<Component> components = new ArrayList<>();
        for (HandbookTab tab : HandbookTab.values()) {
            components.add(tab.title());
        }
        for (HandbookEntry entry : HandbookContent.entries()) {
            helper.assertFalse(entry.blocks().isEmpty(), entry.id() + " is empty");
            helper.assertFalse(handbookWords(lang, entry.title()).isBlank(), entry.id() + " has no title");
            components.add(entry.title());
            entry.blocks().forEach(block -> components.addAll(handbookComponents(block)));
        }
        for (WizardAdvancement step : WizardAdvancement.values()) {
            helper.assertTrue(lang.has(step.titleKey()) && lang.has(step.descriptionKey()), "No words for " + step);
        }
        for (String key : List.of("hud.harrypottermod.cast", "hud.harrypottermod.put_out",
                "hud.harrypottermod.change", "hud.harrypottermod.choose", "hud.harrypottermod.no_spell",
                "hud.harrypottermod.no_mana", "hud.harrypottermod.cost", "gui.harrypottermod.wand_window",
                "gui.harrypottermod.wand_window.short", "gui.harrypottermod.wand_window.on",
                "gui.harrypottermod.wand_window.off", "handbook.harrypottermod.known.yes",
                "handbook.harrypottermod.known.no", "handbook.harrypottermod.fact.known",
                "handbook.harrypottermod.next.all_done")) {
            helper.assertTrue(lang.has(key), "Missing lang key " + key);
        }
        components.forEach(component -> assertTranslated(helper, lang, component));
    }

    public static void handbookBlocksFitThreeLines(GameTestHelper helper) {
        JsonObject lang = readLang();
        List<String> over = new ArrayList<>();
        int width = HandbookLayout.TEXT_WIDTH;
        for (HandbookEntry entry : HandbookContent.entries()) {
            measure(over, entry, handbookWords(lang, entry.title()),
                    width - HandbookLayout.TITLE_INDENT, true, 2);
            for (HandbookEntry.Block block : entry.blocks()) {
                switch (block) {
                    case HandbookEntry.Block.Text text ->
                            measure(over, entry, handbookWords(lang, text.text()), width, false);
                    case HandbookEntry.Block.Fact fact -> {
                        measure(over, entry, handbookWords(lang, fact.label()), width, false);
                        measure(over, entry, handbookWords(lang, fact.value()),
                                width - HandbookLayout.FACT_INDENT, false);
                    }
                    case HandbookEntry.Block.Link link -> measure(over, entry, handbookWords(lang, link.name()),
                            width - HandbookLayout.LINK_INDENT, false);
                    case HandbookEntry.Block.Goods goods -> {
                        int across = width - HandbookLayout.GOODS_INDENT;
                        measure(over, entry, handbookWords(lang, goods.name()), across, false);
                        measure(over, entry, handbookWords(lang, goods.price()), across, false);
                    }
                    case HandbookEntry.Block.Pictures pictures ->
                            measure(over, entry, handbookWords(lang, pictures.label()), width, false);
                    case HandbookEntry.Block.Step step -> {
                        int across = width - HandbookLayout.STEP_INDENT;
                        measure(over, entry, lang.get(step.advancement().titleKey()).getAsString(), across, true);
                        measure(over, entry, lang.get(step.advancement().descriptionKey()).getAsString(), across,
                                false);
                    }
                    case HandbookEntry.Block.Known known -> {
                    }
                    case HandbookEntry.Block.Showcase showcase -> {
                    }
                }
            }
        }
        helper.assertTrue(over.isEmpty(), "Too long: " + String.join("; ", over));
    }

    public static void handbookNextStepsFollowTheAdvancements(GameTestHelper helper) {
        List<WizardAdvancement> steps = HandbookContent.entries().getFirst().blocks().stream()
                .filter(block -> block instanceof HandbookEntry.Block.Step)
                .map(block -> ((HandbookEntry.Block.Step) block).advancement())
                .toList();
        helper.assertValueEqual(steps, List.of(WizardAdvancement.values()), "next steps");
        for (WizardAdvancement step : steps) {
            AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(step.id());
            helper.assertTrue(holder != null, "No advancement for " + step);
            helper.assertValueEqual(step.hidden(), holder.value().display().orElseThrow().isHidden(),
                    "hidden " + step);
        }
        Set<WizardAdvancement> none = EnumSet.noneOf(WizardAdvancement.class);
        helper.assertValueEqual(NextSteps.next(none), WizardAdvancement.ROOT, "first step");
        helper.assertFalse(NextSteps.shown(none).contains(WizardAdvancement.KILLING_CURSE), "A secret is shown");
        helper.assertTrue(NextSteps.shown(EnumSet.of(WizardAdvancement.KILLING_CURSE))
                .contains(WizardAdvancement.KILLING_CURSE), "A secret found is not shown");
        helper.assertValueEqual(NextSteps.next(EnumSet.of(WizardAdvancement.ROOT, WizardAdvancement.LUMOS)),
                WizardAdvancement.FIRST_SPELL, "step after a gap");
        helper.assertTrue(NextSteps.next(EnumSet.allOf(WizardAdvancement.class)) == null, "A step is left");
    }

    public static void handbookDoesNotSellTheElderWand(GameTestHelper helper) {
        Item elder = HarryPotterItemsInit.ELDER_WAND.get();
        helper.assertTrue(HandbookStock.sellLevels(elder).isEmpty(), "A wandmaker sells the Elder Wand");
        List<HandbookEntry> entries = HandbookContent.entries();
        HandbookEntry wand = entries.stream().filter(entry -> entry.title().equals(elder.getDescription()))
                .findFirst().orElseThrow();
        List<String> keys = new ArrayList<>();
        wand.blocks().forEach(block -> handbookComponents(block).forEach(component -> collectKeys(component, keys)));
        helper.assertTrue(keys.contains("handbook.harrypottermod.source.creative"),
                "The Elder Wand is not described as Creative only");
        helper.assertFalse(keys.contains("handbook.harrypottermod.source.sold"),
                "The Elder Wand is described as sold");
        helper.assertTrue(entries.stream().flatMap(entry -> entry.blocks().stream())
                .noneMatch(block -> block instanceof HandbookEntry.Block.Goods goods && goods.stack().is(elder)
                        || block instanceof HandbookEntry.Block.Pictures pictures && pictures.pictures().stream()
                        .anyMatch(picture -> picture.stack().is(elder))), "The Elder Wand is shown as a trade");
    }

    public static void handbookRecipesMatchTheRecipes(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (RegistryObject<Item> entry : HarryPotterItemsInit.ITEMS.getEntries()) {
            Item item = entry.get();
            boolean hasRecipe = server.getRecipeManager().getRecipes().stream()
                    .anyMatch(recipe -> recipe.value().getResultItem(server.registryAccess()).is(item));
            helper.assertValueEqual(HandbookStock.craftable(item), hasRecipe, "craftable " + entry.getId());
        }
    }

    public static void handbookCommandChecksThePage(GameTestHelper helper, ServerPlayer player) {
        var dispatcher = player.server.getCommands().getDispatcher();
        var source = player.createCommandSourceStack();
        int last = HandbookContent.entries().size() - 1;
        try {
            dispatcher.execute("handbook " + last, source);
        } catch (CommandSyntaxException e) {
            throw new GameTestAssertException("The last entry was refused: " + e.getMessage());
        }
        for (int page : new int[]{last + 1, -1}) {
            try {
                dispatcher.execute("handbook " + page, source);
                throw new GameTestAssertException("Entry " + page + " was accepted");
            } catch (CommandSyntaxException expected) {
            }
        }
    }

    public static void wandWindowSettingKeepsTheLightSetting(GameTestHelper helper) {
        try {
            Path folder = Files.createTempDirectory("harrypottermod");
            Path file = folder.resolve("harrypottermod-client.properties");
            helper.assertTrue(ClientSettings.loadWandWindow(file), "The window is off without a file");

            LightMode.save(file, LightMode.OFF);
            ClientSettings.saveWandWindow(file, false);
            helper.assertValueEqual(LightMode.load(file), LightMode.OFF, "light after saving the window");
            LightMode.save(file, LightMode.FAST);
            helper.assertFalse(ClientSettings.loadWandWindow(file), "Saving the light turned the window on");
            ClientSettings.saveWandWindow(file, true);
            helper.assertTrue(ClientSettings.loadWandWindow(file), "The window did not turn on");

            Files.delete(file);
            Files.delete(folder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void manaBarKeepsItsSizeAndPlace(GameTestHelper helper) {
        for (int max : List.of(100, 140, 200, 1000)) {
            helper.assertValueEqual(ManaBar.of(max, max, 0), new ManaBar(ManaBar.WIDTH, 0, false), "full at " + max);
            helper.assertValueEqual(ManaBar.of(max / 2, max, 0).filled(), ManaBar.WIDTH / 2, "half at " + max);
            helper.assertValueEqual(ManaBar.of(1, max, 0).filled(), 1, "the last mana at " + max);
            helper.assertTrue(ManaBar.of(max - 1, max, 0).filled() < ManaBar.WIDTH, "Looks full just below " + max);
        }
        helper.assertValueEqual(ManaBar.of(100, 100, 20), new ManaBar(50, 10, false), "a spell you can cast");
        helper.assertValueEqual(ManaBar.of(20, 100, 20), new ManaBar(10, 10, false), "a spell that takes it all");
        helper.assertValueEqual(ManaBar.of(19, 100, 20), new ManaBar(9, 0, true), "a spell you can't cast");
        helper.assertValueEqual(ManaBar.of(0, 100, 0), new ManaBar(0, 0, false), "no mana and no spell");
        helper.assertValueEqual(ManaBar.of(0, 0, 5), new ManaBar(0, 0, true), "no maximum");

        helper.assertValueEqual(ManaBar.heightAboveFood(0, false), 10, "above the food");
        helper.assertValueEqual(ManaBar.heightAboveFood(0, true), 20, "above the air bubbles");
        helper.assertValueEqual(ManaBar.heightAboveFood(10, false), 10, "above one row of mount hearts");
        helper.assertValueEqual(ManaBar.heightAboveFood(15, false), 20, "above two rows of mount hearts");
        helper.assertValueEqual(ManaBar.heightAboveFood(30, true), 40, "above three rows and the air");
    }

    public static void wandHintShowsTheRightRows(GameTestHelper helper) {
        WandHint.State normal = hintState(true, true, false, false, false, false, "stupefy", true, false, 100, false);
        WandHint shown = WandHint.of(normal).orElseThrow();
        helper.assertValueEqual(shown.spell(), SpellRegistry.STUPEFY, "spell");
        helper.assertFalse(shown.putsOut() || shown.tooLittleMana(), "A normal cast is marked");

        for (WandHint.State hidden : List.of(
                hintState(false, true, false, false, false, false, "stupefy", true, false, 100, false),
                hintState(true, false, false, false, false, false, "stupefy", true, false, 100, false),
                hintState(true, true, true, false, false, false, "stupefy", true, false, 100, false),
                hintState(true, true, false, true, false, false, "stupefy", true, false, 100, false),
                hintState(true, true, false, false, true, false, "stupefy", true, false, 100, false),
                hintState(true, true, false, false, false, true, "stupefy", true, false, 100, false))) {
            helper.assertTrue(WandHint.of(hidden).isEmpty(), "Shown for " + hidden);
        }

        int cost = SpellRegistry.STUPEFY.getManaCost();
        helper.assertTrue(WandHint.of(hintState(true, true, false, false, false, false, "stupefy", true, false,
                cost - 1, false)).orElseThrow().tooLittleMana(), "No warning with too little mana");
        helper.assertFalse(WandHint.of(hintState(true, true, false, false, false, false, "stupefy", true, false,
                cost, false)).orElseThrow().tooLittleMana(), "Warning with just enough mana");
        helper.assertFalse(WandHint.of(hintState(true, true, false, false, false, false, "stupefy", true, false,
                0, true)).orElseThrow().tooLittleMana(), "Warning in Creative");

        WandHint lit = WandHint.of(hintState(true, true, false, false, false, false, "lumos", true, true, 0, false))
                .orElseThrow();
        helper.assertTrue(lit.putsOut() && !lit.tooLittleMana(), "Lit Lumos does not put the light out for free");
        helper.assertFalse(WandHint.of(hintState(true, true, false, false, false, false, "stupefy", true, true,
                100, false)).orElseThrow().putsOut(), "Another spell puts the light out");

        for (WandHint.State none : List.of(
                hintState(true, true, false, false, false, false, "", true, false, 100, false),
                hintState(true, true, false, false, false, false, "no_such_spell", true, false, 100, false),
                hintState(true, true, false, false, false, false, "stupefy", false, false, 100, false))) {
            helper.assertTrue(WandHint.of(none).orElseThrow().spell() == null, "A spell is shown for " + none);
        }
    }

    private static WandHint.State hintState(boolean enabled, boolean wand, boolean hideGui, boolean debug,
                                            boolean spectator, boolean screen, String selected, boolean known,
                                            boolean lit, int mana, boolean creative) {
        return new WandHint.State(enabled, wand, hideGui, debug, spectator, screen, selected, known, lit, mana,
                creative);
    }

    private static List<String> handbookTargets(HandbookEntry.Block block) {
        List<String> targets = new ArrayList<>();
        switch (block) {
            case HandbookEntry.Block.Fact fact -> targets.add(fact.target());
            case HandbookEntry.Block.Link link -> targets.add(link.target());
            case HandbookEntry.Block.Goods goods -> targets.add(goods.target());
            case HandbookEntry.Block.Step step -> targets.add(step.target());
            case HandbookEntry.Block.Pictures pictures ->
                    pictures.pictures().forEach(picture -> targets.add(picture.target()));
            default -> {
            }
        }
        targets.removeIf(Objects::isNull);
        return targets;
    }

    private static List<Component> handbookComponents(HandbookEntry.Block block) {
        return switch (block) {
            case HandbookEntry.Block.Text text -> List.of(text.text());
            case HandbookEntry.Block.Fact fact -> List.of(fact.label(), fact.value());
            case HandbookEntry.Block.Link link -> List.of(link.name());
            case HandbookEntry.Block.Goods goods -> List.of(goods.name(), goods.price());
            case HandbookEntry.Block.Pictures pictures -> List.of(pictures.label());
            case HandbookEntry.Block.Step step -> List.of();
            case HandbookEntry.Block.Known known -> List.of();
            case HandbookEntry.Block.Showcase showcase -> List.of();
        };
    }

    private static String handbookWords(JsonObject lang, Component component) {
        StringBuilder words = new StringBuilder();
        if (component.getContents() instanceof TranslatableContents translatable) {
            String key = translatable.getKey();
            String[] parts = (lang.has(key) ? lang.get(key).getAsString()
                    : Language.getInstance().getOrDefault(key)).split("%s", -1);
            for (int i = 0; i < parts.length; i++) {
                words.append(parts[i].replace("%%", "%"));
                if (i < parts.length - 1) {
                    Object arg = translatable.getArgs()[i];
                    words.append(arg instanceof Component inner ? handbookWords(lang, inner) : String.valueOf(arg));
                }
            }
        } else if (component.getContents() instanceof KeybindContents) {
            words.append("Right Button");
        } else if (component.getContents() instanceof PlainTextContents plain) {
            words.append(plain.text());
        }
        component.getSiblings().forEach(sibling -> words.append(handbookWords(lang, sibling)));
        return words.toString();
    }

    private static void measure(List<String> over, HandbookEntry entry, String words, int width, boolean bold) {
        measure(over, entry, words, width, bold, HandbookLayout.MAX_LINES);
    }

    private static void measure(List<String> over, HandbookEntry entry, String words, int width, boolean bold,
                                int most) {
        int lines = 1;
        int used = 0;
        for (String word : words.split(" ")) {
            int wide = word.chars().map(letter -> letterWidth(letter) + (bold ? 1 : 0)).sum();
            int with = used == 0 ? wide : used + letterWidth(' ') + (bold ? 1 : 0) + wide;
            if (with > width && used > 0) {
                lines++;
                used = wide;
            } else {
                used = with;
            }
            if (used > width) {
                over.add(entry.id() + " has a word wider than the page: " + word);
            }
        }
        if (lines > most) {
            over.add(entry.id() + " takes " + lines + " lines: " + words);
        }
    }

    private static int letterWidth(int letter) {
        return switch (letter) {
            case '!', '\'', ',', '.', ':', ';', 'i', '|' -> 2;
            case 'l', '`' -> 3;
            case ' ', '"', '(', ')', '*', 'I', '[', ']', 't', '{', '}' -> 4;
            case '<', '>', 'f', 'k' -> 5;
            case '@', '~' -> 7;
            default -> 6;
        };
    }

    private static void collectKeys(Component component, List<String> keys) {
        if (component.getContents() instanceof TranslatableContents translatable) {
            keys.add(translatable.getKey());
            for (Object arg : translatable.getArgs()) {
                if (arg instanceof Component inner) {
                    collectKeys(inner, keys);
                }
            }
        }
        component.getSiblings().forEach(sibling -> collectKeys(sibling, keys));
    }

    private static void assertTranslated(GameTestHelper helper, JsonObject lang, Component component) {
        if (component.getContents() instanceof TranslatableContents translatable) {
            String key = translatable.getKey();
            if (key.contains(HarryPotterMod.MODID)) {
                helper.assertTrue(lang.has(key), "Missing lang key " + key);
                long places = lang.get(key).getAsString().replace("%%", "").chars().filter(c -> c == '%').count();
                helper.assertValueEqual((long) translatable.getArgs().length, places, "values for " + key);
            }
            for (Object arg : translatable.getArgs()) {
                if (arg instanceof Component inner) {
                    assertTranslated(helper, lang, inner);
                }
            }
        }
        component.getSiblings().forEach(sibling -> assertTranslated(helper, lang, sibling));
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

    public static void lightStopsAtAWall(GameTestHelper helper) {
        MadeUpSpace space = new MadeUpSpace(pos -> pos.getX() == 3);
        LightEngine engine = new LightEngine(space);
        lamp(engine, 0.5, 0.5, 0.5, 12, 15);
        engine.update(0);

        helper.assertTrue(engine.level(2, 0, 0) > 0, "The near side of the wall is dark");
        helper.assertTrue(engine.level(4, 0, 0) == 0 && engine.level(6, 2, 1) == 0, "Light went through the wall");

        space.closed = pos -> pos.getX() == 3 && !pos.equals(new BlockPos(3, 0, 3));
        engine.blockChanged(3, 0, 3);
        engine.update(100);

        helper.assertTrue(engine.level(5, 0, 0) > 0, "Light did not come through the gap");
        helper.assertTrue(engine.level(5, 0, 0) < engine.level(-5, 0, 0),
                "Light through the gap is not weaker than in the open");
    }

    public static void lightDoesNotSqueezeBetweenEdges(GameTestHelper helper) {
        for (BlockPos across : List.of(new BlockPos(1, 0, 1), new BlockPos(1, 1, 0), new BlockPos(0, 1, 1),
                new BlockPos(-1, 0, -1), new BlockPos(1, 1, 1), new BlockPos(-1, -1, -1))) {
            helper.assertTrue(levelAcross(Set.of(BlockPos.ZERO, across), across) == 0,
                    "Light leaked diagonally to " + across.toShortString());
        }
        BlockPos across = new BlockPos(1, 0, 1);
        float roundTheCorner = levelAcross(Set.of(BlockPos.ZERO, new BlockPos(1, 0, 0), across), across);
        float inTheOpen = levelAcross(Set.of(BlockPos.ZERO, new BlockPos(1, 0, 0), new BlockPos(0, 0, 1), across), across);
        helper.assertTrue(roundTheCorner > 0 && roundTheCorner < inTheOpen,
                "Light cut the corner of a closed block: " + roundTheCorner + " and " + inTheOpen);
    }

    public static void lightFollowsVanillaBlocks(GameTestHelper helper) {
        List<BlockState> blocks = List.of(Blocks.AIR.defaultBlockState(), Blocks.GLASS.defaultBlockState(),
                Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true),
                Blocks.STONE_SLAB.defaultBlockState(),
                Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP),
                Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE),
                Blocks.STONE_STAIRS.defaultBlockState(), Blocks.TINTED_GLASS.defaultBlockState(),
                Blocks.STONE.defaultBlockState());
        BlockPos.betweenClosed(0, 1, 0, 6, 6, 6).forEach(pos -> helper.setBlock(pos.immutable(), Blocks.STONE));
        List<BlockPos> shafts = new ArrayList<>();
        LightEngine engine = new LightEngine(new LevelLightSpace(helper.getLevel()));
        for (int i = 0; i < blocks.size(); i++) {
            BlockPos shaft = new BlockPos(1 + i % 3 * 2, 0, 1 + i / 3 * 2);
            helper.setBlock(shaft.atY(5), Blocks.LIGHT);
            helper.setBlock(shaft.atY(4), Blocks.AIR);
            helper.setBlock(shaft.atY(3), blocks.get(i));
            helper.setBlock(shaft.atY(2), Blocks.AIR);
            BlockPos source = helper.absolutePos(shaft.atY(5));
            lamp(engine, source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5, 14, 15);
            shafts.add(helper.absolutePos(shaft));
        }
        engine.update(0);

        LevelLightSpace space = new LevelLightSpace(helper.getLevel());
        BlockPos far = helper.absolutePos(BlockPos.ZERO).offset(100000, 0, 0);
        helper.assertValueEqual(space.block(far.getX(), far.getY(), far.getZ()), LightSpace.CLOSED,
                "a block in an unloaded chunk");
        helper.assertTrue(space.facesBlock(far.getX(), far.getY(), far.getZ(), 1, 0, 0),
                "Light passes between unloaded blocks");
        helper.assertTrue(helper.getLevel().getChunkSource().getChunkNow(far.getX() >> 4, far.getZ() >> 4) == null,
                "Asking about a block loaded its chunk");

        int bottom = helper.absolutePos(new BlockPos(0, 2, 0)).getY();
        helper.assertValueEqual(engine.level(shafts.get(2).getX(), bottom, shafts.get(2).getZ()),
                engine.level(shafts.get(0).getX(), bottom, shafts.get(0).getZ()), "level under leaves and under air");
        helper.succeedWhen(() -> {
            for (int i = 0; i < blocks.size(); i++) {
                for (int y = bottom; y <= bottom + 1; y++) {
                    BlockPos pos = shafts.get(i).atY(y);
                    boolean vanilla = helper.getLevel().getBrightness(LightLayer.BLOCK, pos) > 0;
                    helper.assertTrue(engine.level(pos.getX(), y, pos.getZ()) > 0 == vanilla,
                            blocks.get(i) + " at " + (y - bottom) + " should be " + (vanilla ? "lit" : "dark"));
                }
            }
        });
    }

    public static void lightWeakensWithDistance(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        BlockPos middle = new BlockPos(-16, -1, -16);
        lamp(engine, -15.5, -0.5, -15.5, 10, 12);
        engine.update(0);

        helper.assertValueEqual(engine.level(middle.getX(), middle.getY(), middle.getZ()), 12f, "level at the light");
        float last = 12;
        for (int distance = 1; distance <= 12; distance++) {
            Set<Float> levels = new HashSet<>();
            for (Direction direction : Direction.values()) {
                BlockPos pos = middle.relative(direction, distance);
                levels.add(engine.level(pos.getX(), pos.getY(), pos.getZ()));
            }
            helper.assertValueEqual(levels.size(), 1, "different levels at distance " + distance);
            float level = levels.iterator().next();
            helper.assertTrue(distance < 10 ? level < last && level > 0 : level == 0,
                    "Level " + level + " at distance " + distance);
            last = level;
        }
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-12, -12, -12), middle.offset(12, 12, 12))) {
            float level = engine.level(pos.getX(), pos.getY(), pos.getZ());
            helper.assertTrue(level <= 12 && (level == 0 || pos.distSqr(middle) < 100),
                    "Level " + level + " at " + pos.toShortString());
        }
    }

    public static void lightFadesInAndOut(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = new LightSource(8, 14, 0xFFFFFF, 200, 400);
        source.move(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
        engine.start(source);

        assertLevelAt(helper, engine, 1000, 0);
        assertLevelAt(helper, engine, 1100, 7);
        assertLevelAt(helper, engine, 1200, 14);
        assertLevelAt(helper, engine, 1300, 14);
        source.stop();
        assertLevelAt(helper, engine, 1400, 14);
        assertLevelAt(helper, engine, 1600, 7);
        helper.assertValueEqual(engine.sources(), 1, "lights while fading out");

        Set<LightEngine.Section> changed = engine.update(1800);

        helper.assertValueEqual(engine.sources(), 0, "lights after fading out");
        helper.assertTrue(engine.level(0, 0, 0) == 0, "The faded light still shines");
        helper.assertTrue(changed.contains(new LightEngine.Section(0, 0, 0)), "The darkened section was not reported");

        lamp(engine, 0.5, 0.5, 0.5, 8, 14);
        engine.update(2000);
        engine.clear();
        helper.assertTrue(engine.sources() == 0 && engine.level(0, 0, 0) == 0, "clear() left a light behind");
    }

    public static void unmovedLightDoesNoWork(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = lamp(engine, 0.5, 0.5, 0.5, 14, 15);
        helper.assertFalse(engine.update(0).isEmpty(), "A new light changed nothing");
        int floods = engine.floods();
        int distancePasses = engine.distancePasses();

        for (int time = 100; time <= 1000; time += 100) {
            source.move(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
            source.strength(15);
            helper.assertTrue(engine.update(time).isEmpty(), "An unmoved light reported changes");
        }

        helper.assertValueEqual(engine.floods(), floods, "floods");
        helper.assertValueEqual(engine.distancePasses(), distancePasses, "distance passes");
    }

    public static void movedLightFloodsOnlyInANewBlock(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = lamp(engine, 0.5, 0.5, 0.5, 10, 15);
        engine.update(0);
        float start = engine.level(5, 0, 0);

        source.move(0.6, 0.5, 0.5, 0.6, 0.5, 0.5);
        engine.update(100);

        float moved = engine.level(5, 0, 0);
        helper.assertValueEqual(engine.floods(), 1, "floods after moving within a block");
        helper.assertValueEqual(engine.distancePasses(), 2, "distance passes after moving within a block");
        helper.assertTrue(moved > start && moved - start < 0.5f, "The level went from " + start + " to " + moved);

        source.move(1.5, 0.5, 0.5, 1.5, 0.5, 0.5);
        engine.update(200);
        helper.assertValueEqual(engine.floods(), 2, "floods after moving to a new block");

        for (int i = 1; i <= 50; i++) {
            double x = 1.5 + i * 0.05;
            source.move(x, 0.5, 0.5, x, 0.5, 0.5);
            engine.update(200 + Math.min(i, 49));
        }
        helper.assertValueEqual(engine.distancePasses(), 3, "distance passes inside 50 ms");
        engine.update(250);
        helper.assertValueEqual(engine.distancePasses(), 4, "distance passes after 50 ms");

        LightEngine fresh = new LightEngine(new MadeUpSpace(pos -> false));
        lamp(fresh, 4.0, 0.5, 0.5, 10, 15);
        fresh.update(0);
        helper.assertValueEqual(engine.level(8, 0, 0), fresh.level(8, 0, 0), "level at the final position");
    }

    public static void changedBlockUpdatesNearbyLights(GameTestHelper helper) {
        MadeUpSpace space = new MadeUpSpace(pos -> false);
        LightEngine engine = new LightEngine(space);
        lamp(engine, 0.5, 0.5, 0.5, 8, 15);
        engine.update(0);
        float open = engine.level(4, 0, 0);
        space.closed = pos -> pos.getX() == 2;

        engine.blockChanged(100, 0, 0);
        helper.assertTrue(engine.update(100).isEmpty(), "A change far away updated the light");
        helper.assertValueEqual(engine.floods(), 1, "floods after a change far away");
        helper.assertValueEqual(engine.level(4, 0, 0), open, "level after a change far away");

        engine.blockChanged(2, 0, 0);
        helper.assertFalse(engine.update(200).isEmpty(), "A new wall changed nothing");
        helper.assertValueEqual(engine.floods(), 2, "floods after a change nearby");
        helper.assertValueEqual(engine.level(4, 0, 0), 0f, "level behind the new wall");
    }

    public static void loadedChunkUpdatesNearbyLights(GameTestHelper helper) {
        MadeUpSpace space = new MadeUpSpace(pos -> pos.getX() >= 16);
        LightEngine engine = new LightEngine(space);
        lamp(engine, 14.5, 100.5, 8.5, 8, 15);
        engine.update(0);
        space.closed = pos -> false;

        engine.chunkChanged(3, 0);
        engine.chunkChanged(1, 2);
        helper.assertTrue(engine.update(100).isEmpty(), "A chunk out of reach updated the light");
        engine.chunkChanged(1, 0);
        helper.assertFalse(engine.update(120).isEmpty(), "The loaded chunk stayed dark");
        helper.assertTrue(engine.level(18, 100, 8) > 0, "No light in the loaded chunk");
        helper.assertValueEqual(engine.floods(), 2, "floods after a loaded chunk");

        space.closed = pos -> pos.getX() == 16;
        engine.blockChanged(16, 100, 8);
        helper.assertTrue(engine.update(140).isEmpty(), "The light updated twice within 50 ms");
        helper.assertFalse(engine.update(170).isEmpty(), "A change within 50 ms was lost");
        helper.assertTrue(engine.level(18, 100, 8) == 0, "The light goes through the new wall");

        MadeUpSpace corridor = new MadeUpSpace(pos -> false);
        LightEngine far = new LightEngine(corridor);
        LightSource wand = new LightSource(3, 15, 0xFFFFFF, 0, 0);
        wand.move(8.5, 0.5, 0.5, 0.5, 0.5, 0.5);
        far.start(wand);
        far.update(0);
        corridor.closed = pos -> pos.getX() == 3;
        far.blockChanged(3, 0, 0);
        far.update(100);
        helper.assertTrue(far.level(8, 0, 0) == 0 && far.level(2, 0, 0) > 12, "A new wall didn't pull the light back");
    }

    public static void lightCanBeStartedAgain(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = new LightSource(8, 14, 0xFFFFFF, 200, 200);
        source.move(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
        engine.start(source);
        engine.update(0);
        assertLevelAt(helper, engine, 200, 14);

        source.stop();
        engine.update(300);
        assertLevelAt(helper, engine, 400, 7);
        engine.start(source);
        engine.update(500);
        helper.assertValueEqual(engine.level(0, 0, 0), 7f, "level when started again half way through the fade");
        helper.assertValueEqual(engine.sources(), 1, "lights after starting one again");
        assertLevelAt(helper, engine, 600, 14);

        source.stop();
        engine.update(700);
        engine.update(900);
        helper.assertValueEqual(engine.sources(), 0, "lights after fading out");
        engine.start(source);
        assertLevelAt(helper, engine, 1000, 0);
        assertLevelAt(helper, engine, 1200, 14);

        engine.clear();
        engine.start(source);
        engine.update(1300);
        assertLevelAt(helper, engine, 1500, 14);
    }

    public static void lightStaysOnTheNearSideOfAWall(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> pos.getX() == 3));
        LightSource source = new LightSource(8, 15, 0xFFFFFF, 0, 0);
        engine.start(source);
        int time = 0;
        for (double tip : new double[]{3.5, 5.5}) {
            source.move(tip, 0.5, 0.5, 1.5, 0.5, 0.5);
            engine.update(time += 100);
            helper.assertTrue(engine.level(2, 0, 0) >= 14, "The near side is dim with the tip at " + tip);
            helper.assertTrue(engine.level(4, 0, 0) == 0 && engine.level(5, 0, 0) == 0,
                    "The far side is lit with the tip at " + tip);
        }

        MadeUpSpace space = new MadeUpSpace(pos -> false);
        space.sealedBelow = 0;
        LightEngine above = new LightEngine(space);
        LightSource wand = new LightSource(8, 15, 0xFFFFFF, 0, 0);
        wand.move(0.5, -1.5, 0.5, 0.5, 1.5, 0.5);
        above.start(wand);
        above.update(0);
        helper.assertTrue(above.level(0, 0, 0) > 0 && above.level(0, -1, 0) == 0,
                "The light went through a closed face");
    }

    public static void lightReportsTheSectionsThatChanged(GameTestHelper helper) {
        MadeUpSpace space = new MadeUpSpace(pos -> pos.getX() == 3 && pos.getY() < 3);
        LightEngine engine = new LightEngine(space);
        LightSource big = lamp(engine, 0.5, 0.5, 0.5, 10, 15);
        LightSource other = lamp(engine, -14.5, -2.5, 1.5, 9, 12);
        LightSource small = new LightSource(2, 3, 0xFFFFFF, 0, 0);
        small.move(1.5, 0.5, 0.5, 1.5, 0.5, 0.5);

        assertChangedSections(helper, engine, 0, "new lights");
        big.move(0.55, 0.5, 0.5, 0.55, 0.5, 0.5);
        assertChangedSections(helper, engine, 100, "a small move");
        big.move(1.5, 1.5, 0.5, 1.5, 1.5, 0.5);
        assertChangedSections(helper, engine, 200, "a move to a new block");
        engine.start(small);
        helper.assertTrue(assertChangedSections(helper, engine, 300, "a hidden light").isEmpty(),
                "A light hidden by a brighter one reported changes");
        other.strength(5);
        assertChangedSections(helper, engine, 400, "a dimmer light");
        space.closed = pos -> pos.getY() == 2;
        engine.blockChanged(0, 2, 0);
        assertChangedSections(helper, engine, 500, "a new floor");
        big.move(40.5, 1.5, 0.5, 40.5, 1.5, 0.5);
        other.stop();
        assertChangedSections(helper, engine, 600, "a far move and a removed light");

        LightEngine border = new LightEngine(new MadeUpSpace(pos -> pos.getX() == 16));
        LightSource fading = new LightSource(6, 15, 0xFFFFFF, 200, 0);
        fading.move(14.5, 8.5, 8.5, 14.5, 8.5, 8.5);
        border.start(fading);
        border.update(0);
        for (int time = 50; time <= 200; time += 50) {
            helper.assertTrue(assertChangedSections(helper, border, time, "a fade step")
                    .contains(new LightEngine.Section(1, 0, 0)), "A wall across a section border was not reported");
        }
        helper.assertValueEqual(border.clear(),
                Set.of(new LightEngine.Section(0, 0, 0), new LightEngine.Section(1, 0, 0)), "sections to redraw after clearing");
    }

    public static void lightLevelsCanBeReadDuringUpdates(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = lamp(engine, 0.2, 0.5, 0.5, 8, 15);
        engine.update(0);
        List<BlockPos> probes = new ArrayList<>();
        BlockPos.betweenClosed(-4, -1, -4, 4, 1, 4).forEach(pos -> probes.add(pos.immutable()));
        float[] first = levels(engine, probes);
        source.move(0.8, 0.5, 0.5, 0.8, 0.5, 0.5);
        engine.update(50);
        float[] second = levels(engine, probes);
        helper.assertFalse(Arrays.equals(first, second), "Both positions look the same");

        AtomicInteger passes = new AtomicInteger();
        AtomicBoolean finished = new AtomicBoolean();
        AtomicReference<String> torn = new AtomicReference<>();
        Thread reader = new Thread(() -> {
            while (!finished.get() && torn.get() == null) {
                for (int i = 0; i < probes.size(); i++) {
                    BlockPos pos = probes.get(i);
                    float level = engine.level(pos.getX(), pos.getY(), pos.getZ());
                    if (level != first[i] && level != second[i]) {
                        torn.set(level + " at " + pos.toShortString() + ", not " + first[i] + " or " + second[i]);
                    }
                }
                passes.incrementAndGet();
            }
        });
        reader.start();
        long deadline = System.nanoTime() + 2_000_000_000L;
        int updates = 0;
        while ((updates < 500 || passes.get() < 500) && torn.get() == null && System.nanoTime() < deadline) {
            double x = updates++ % 2 == 0 ? 0.2 : 0.8;
            source.move(x, 0.5, 0.5, x, 0.5, 0.5);
            engine.update(50L * updates + 50);
        }
        finished.set(true);
        try {
            reader.join(1000);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }

        helper.assertTrue(torn.get() == null, "Read a half finished level: " + torn.get());
        helper.assertTrue(passes.get() > 0 && !reader.isAlive(), "The reader did not run");
    }

    private static void assertOnePub(GameTestHelper helper, StructureTemplatePool pool,
                                     StructureTemplatePool vanilla) {
        StructureTemplatePoolAccessor access = (StructureTemplatePoolAccessor) pool;
        var entries = access.harrypottermod$getRawTemplates();
        var pubs = entries.stream().filter(entry -> entry.getFirst() == VillagePubs.PUB).toList();
        helper.assertValueEqual(pubs.size(), 1, "pub entries in a pool");
        helper.assertValueEqual(pubs.get(0).getSecond(), VillagePubs.WEIGHT, "pub weight");
        helper.assertValueEqual(Collections.frequency(access.harrypottermod$getTemplates(), VillagePubs.PUB),
                VillagePubs.WEIGHT, "pubs to pick from");

        List<String> kept = entries.stream().filter(entry -> entry.getFirst() != VillagePubs.PUB)
                .map(entry -> entry.getFirst() + " x" + entry.getSecond()).toList();
        List<String> original = ((StructureTemplatePoolAccessor) vanilla).harrypottermod$getRawTemplates().stream()
                .map(entry -> entry.getFirst() + " x" + entry.getSecond()).toList();
        helper.assertValueEqual(kept, original, "vanilla entries");
        helper.assertValueEqual(access.harrypottermod$getTemplates().size(), vanilla.size() + VillagePubs.WEIGHT,
                "pool size");
    }

    private static StructureTemplatePool readPool(GameTestHelper helper, ResourceLocation id) {
        MinecraftServer server = helper.getLevel().getServer();
        ResourceLocation file = ResourceLocation.withDefaultNamespace("worldgen/template_pool/" + id.getPath() + ".json");
        try (var reader = server.getResourceManager().openAsReader(file)) {
            return StructureTemplatePool.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE,
                    server.registryAccess()), JsonParser.parseReader(reader)).getOrThrow();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void warmVillageTemplates(ServerLevel level) {
        RandomSource random = RandomSource.create(1);
        for (Rotation rotation : Rotation.values()) {
            for (Direction direction : Direction.values()) {
                rotation.rotate(direction);
                rotation.rotation().rotate(direction);
            }
        }
        level.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL).holders()
                .filter(pool -> pool.key().location().getPath().startsWith("village/"))
                .forEach(pool -> pool.value().getShuffledTemplates(random).forEach(element -> {
                    for (Rotation rotation : Rotation.values()) {
                        element.getShuffledJigsawBlocks(level.getStructureManager(), BlockPos.ZERO, rotation, random);
                    }
                }));
    }

    private static List<PoolElementStructurePiece> shortVillage(ServerLevel level,
                                                                Holder<StructureTemplatePool> centre, int seed,
                                                                int cutFromSky) {
        var generator = level.getChunkSource().getGenerator();
        var context = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), 1000L + seed,
                new ChunkPos(seed * 37, seed * -53), level, biome -> true);
        return JigsawPlacement.addPieces(context, centre, Optional.empty(), 1, context.chunkPos().getWorldPosition(),
                        false, Optional.of(Heightmap.Types.WORLD_SURFACE_WG), 80, PoolAliasLookup.EMPTY,
                        new DimensionPadding(0, cutFromSky), LiquidSettings.APPLY_WATERLOGGING)
                .orElseThrow().getPiecesBuilder().build().pieces().stream()
                .map(PoolElementStructurePiece.class::cast).toList();
    }

    private static void assertSavedPub(GameTestHelper helper, PoolElementStructurePiece pub) {
        var context = StructurePieceSerializationContext.fromLevel(helper.getLevel());
        var loaded = new PoolElementStructurePiece(context, pub.createTag(context));
        helper.assertValueEqual(loaded.getElement().toString(), pub.getElement().toString(), "saved pub");
        helper.assertValueEqual(loaded.getBoundingBox(), pub.getBoundingBox(), "saved pub's place");
        helper.assertValueEqual(loaded.getRotation(), pub.getRotation(), "saved pub's rotation");
    }

    private static long pubsIn(List<PoolElementStructurePiece> pieces) {
        return pieces.stream().filter(piece -> piece.getElement() == VillagePubs.PUB).count();
    }

    private static void assertStreetsEnded(GameTestHelper helper, List<PoolElementStructurePiece> pieces) {
        var templates = helper.getLevel().getStructureManager();
        for (PoolElementStructurePiece piece : pieces) {
            for (var jigsaw : piece.getElement().getShuffledJigsawBlocks(templates, piece.getPosition(),
                    piece.getRotation(), RandomSource.create(1))) {
                if (jigsaw.nbt().getString("pool").endsWith("/streets")) {
                    BlockPos next = jigsaw.pos().relative(JigsawBlock.getFrontFacing(jigsaw.state()));
                    helper.assertTrue(pieces.stream().anyMatch(other -> other.getBoundingBox()
                                    .intersects(next.getX(), next.getZ(), next.getX(), next.getZ())),
                            "A street of " + piece.getElement() + " has no end");
                }
            }
        }
    }

    private static long pubsIn(ServerLevel level, Structure village, int seed) {
        var generator = level.getChunkSource().getGenerator();
        var start = village.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), 1000L + seed,
                new ChunkPos(seed * 37, seed * -53), 0, level, biome -> true);
        if (!start.isValid()) {
            return -1;
        }
        return start.getPieces().stream().filter(piece -> piece instanceof PoolElementStructurePiece house
                && house.getElement() == VillagePubs.PUB).count();
    }

    private static ArchBricksBlock arch() {
        return HarryPotterBlocksInit.ARCH_BRICKS.get();
    }

    private static BlockPos buildArch(ServerLevel level, BlockPos origin, Direction facing) {
        Direction across = facing.getClockWise();
        for (int side = -3; side <= 3; side++) {
            for (int up = -1; up <= 4; up++) {
                BlockPos wall = origin.relative(across, side).above(up);
                level.setBlock(wall, Blocks.BRICKS.defaultBlockState(), Block.UPDATE_CLIENTS);
                for (int out = 1; out <= 3; out++) {
                    level.setBlock(wall.relative(facing, out), (up < 0 ? Blocks.STONE : Blocks.AIR)
                            .defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        for (ArchBricksBlock.Cell cell : ArchBricksBlock.Cell.values()) {
            if (cell != ArchBricksBlock.Cell.KEY_LEFT) {
                level.setBlock(ArchBricksBlock.cellPos(origin, facing, cell), arch().defaultBlockState()
                        .setValue(ArchBricksBlock.FACING, facing)
                        .setValue(ArchBricksBlock.CELL, cell), Block.UPDATE_CLIENTS);
            }
        }
        return ArchBricksBlock.cellPos(origin, facing, ArchBricksBlock.Cell.KEY_RIGHT);
    }

    private static BlockPos buildYard(GameTestHelper helper, BlockPos home) {
        ServerLevel level = helper.getLevel();
        keepLoaded(level, new ChunkPos(home), 2);
        BlockPos key = home.offset(Tom.KEY_FROM_BAR);
        BlockPos origin = key.relative(Direction.EAST, 2).below(3);
        BlockPos.betweenClosed(home.offset(-1, -1, -1), home.offset(6, -1, 10))
                .forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        BlockPos.betweenClosed(home.offset(-1, 0, -1), home.offset(6, 3, 6))
                .forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        buildArch(level, origin, Direction.NORTH);
        return origin;
    }

    private static int folded(ServerLevel level, BlockPos origin, Direction facing, ArchBricksBlock.Cell cell) {
        BlockState state = level.getBlockState(ArchBricksBlock.cellPos(origin, facing, cell));
        return state.is(arch()) ? state.getValue(ArchBricksBlock.FOLDED) : -1;
    }

    private static boolean isArch(ServerLevel level, BlockPos origin, Direction facing, int folded) {
        return Arrays.stream(ArchBricksBlock.Cell.values()).filter(cell -> !cell.isKey())
                .allMatch(cell -> folded(level, origin, facing, cell) == folded);
    }

    private static void assertArch(GameTestHelper helper, BlockPos origin, Direction facing, int folded,
                                   String when) {
        for (ArchBricksBlock.Cell cell : ArchBricksBlock.Cell.values()) {
            if (!cell.isKey()) {
                helper.assertValueEqual(folded(helper.getLevel(), origin, facing, cell), folded, cell + " " + when);
            }
        }
    }

    private static void drive(ServerLevel level, BlockPos origin, Direction facing, int folded) {
        BlockPos key = ArchBricksBlock.cellPos(origin, facing, ArchBricksBlock.Cell.KEY_RIGHT);
        for (int i = 0; i < 40 && !isArch(level, origin, facing, folded); i++) {
            level.getBlockState(key).tick(level, key, level.getRandom());
        }
    }

    private static ServerPlayer wandHolder(GameTestHelper helper) {
        ServerPlayer player = traveller(helper);
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
        return player;
    }

    private static void walk(ServerPlayer player, Direction direction, double distance) {
        player.move(MoverType.SELF, Vec3.atLowerCornerOf(direction.getNormal()).scale(distance));
        player.baseTick();
    }

    private static void settle(ServerPlayer player) {
        player.hasChangedDimension();
        for (int i = 0; i < 20; i++) {
            player.baseTick();
        }
    }

    private static LevelChunk reloaded(ServerLevel level, BlockPos pos) {
        ChunkPos chunk = new ChunkPos(pos);
        CompoundTag saved = ChunkSerializer.write(level, level.getChunkAt(pos));
        ProtoChunk loaded = ChunkSerializer.read(level, level.getPoiManager(),
                new RegionStorageInfo("gametest", level.dimension(), "chunk"), chunk, saved);
        return ((ImposterProtoChunk) loaded).getWrapped();
    }

    private static Tom spawnTom(GameTestHelper helper, BlockPos pos) {
        Tom tom = helper.spawn(HarryPotterEntities.TOM.get(), pos);
        tom.setHome(GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(pos)));
        return tom;
    }

    private static List<? extends Tom> tomsAt(ServerLevel level, BlockPos home) {
        return level.getEntities(HarryPotterEntities.TOM.get(), tom -> tom.isAlive() && tom.getHome() != null
                && tom.getHome().pos().closerThan(home, 8));
    }

    private static void removeToms(GameTestHelper helper, BlockPos home) {
        tomsAt(helper.getLevel(), home).forEach(tom -> {
            BlockPos his = tom.getHome().pos();
            tom.discard();
            TomReturns.of(helper.getLevel()).cancel(his);
        });
        TomReturns.of(helper.getLevel()).cancel(home);
    }

    private static DimensionDataStorage savedData(GameTestHelper helper, Path folder) {
        return new DimensionDataStorage(folder.toFile(), helper.getLevel().getServer().getFixerUpper(),
                helper.getLevel().registryAccess());
    }

    private static void assertTomSays(GameTestHelper helper, JsonObject lang, Listener player, Tom tom,
                                      String... lines) {
        player.heard.clear();
        player.interactOn(tom, InteractionHand.MAIN_HAND);
        List<String> keys = new ArrayList<>();
        for (Component message : player.heard) {
            assertTranslated(helper, lang, message);
            List<String> found = new ArrayList<>();
            collectKeys(message, found);
            keys.add(found.get(found.size() - 1).replace("dialogue.harrypottermod.tom.", ""));
        }
        helper.assertValueEqual(keys, List.of(lines), "what Tom said");
    }

    private static final class Listener extends ServerPlayer {
        private final List<Component> heard = new ArrayList<>();

        private Listener(ServerLevel level) {
            super(level.getServer(), level, new GameProfile(UUID.randomUUID(), "listener"),
                    ClientInformation.createDefault());
        }

        @Override
        public void sendSystemMessage(Component message) {
            heard.add(message);
        }
    }

    private static void layFloor(GameTestHelper helper) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> helper.setBlock(pos.immutable(), Blocks.STONE));
    }

    private static LightSource lamp(LightEngine engine, double x, double y, double z, float radius, int strength) {
        LightSource source = new LightSource(radius, strength, 0xFFFFFF, 0, 0);
        source.move(x, y, z, x, y, z);
        engine.start(source);
        return source;
    }

    private static float levelAcross(Set<BlockPos> open, BlockPos target) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> !open.contains(pos)));
        lamp(engine, 0.5, 0.5, 0.5, 8, 15);
        engine.update(0);
        return engine.level(target.getX(), target.getY(), target.getZ());
    }

    private static void assertLevelAt(GameTestHelper helper, LightEngine engine, long time, float expected) {
        engine.update(time);
        helper.assertValueEqual(engine.level(0, 0, 0), expected, "level at " + time + " ms");
    }

    private static float[] levels(LightEngine engine, List<BlockPos> positions) {
        float[] levels = new float[positions.size()];
        for (int i = 0; i < levels.length; i++) {
            BlockPos pos = positions.get(i);
            levels[i] = engine.level(pos.getX(), pos.getY(), pos.getZ());
        }
        return levels;
    }

    private static Set<LightEngine.Section> assertChangedSections(GameTestHelper helper, LightEngine engine,
                                                                  long time, String step) {
        List<BlockPos> positions = new ArrayList<>();
        BlockPos.betweenClosed(-32, -16, -16, 63, 15, 15).forEach(pos -> positions.add(pos.immutable()));
        int[] before = positions.stream().mapToInt(pos -> engine.blockLevel(pos.getX(), pos.getY(), pos.getZ())).toArray();
        Set<LightEngine.Section> changed = engine.update(time);

        Set<LightEngine.Section> expected = new HashSet<>();
        for (int i = 0; i < positions.size(); i++) {
            BlockPos pos = positions.get(i);
            if (before[i] != engine.blockLevel(pos.getX(), pos.getY(), pos.getZ())) {
                BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).forEach(near ->
                        expected.add(new LightEngine.Section(near.getX() >> 4, near.getY() >> 4, near.getZ() >> 4)));
            }
        }
        helper.assertValueEqual(changed, expected, "changed sections after " + step);
        return changed;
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

    public static void packetsAreRegistered(GameTestHelper helper, Predicate<CustomPacketPayload> registered) {
        for (CustomPacketPayload packet : List.of(new SyncManaPacket(1, 1), new SyncSelectedSpellPacket("lumos"),
                new SyncSpellKnowledgePacket(Set.of()), new LumosPacket(List.of()),
                effect(1, "stupefy", List.of(), 0, 0), new OpenHandbookPacket(0))) {
            helper.assertTrue(registered.test(packet), packet.type().id() + " is not registered");
        }
    }

    public static void lumosIsSentToEveryone(GameTestHelper helper) {
        try (LumosPackets packets = new LumosPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            ServerPlayer observer = helper.makeMockServerPlayerInLevel();
            WizardData data = aimWand(helper, caster, HarryPotterItemsInit.BASIC_WAND.get(), "lumos");
            data.getSpellKnowledge().learnSpell("nox");

            useWand(helper, caster);
            packets.assertLit(helper, observer, caster, true, "casting Lumos");
            packets.assertLit(helper, caster, caster, true, "casting Lumos");
            helper.assertTrue(data.getMana().hasLumosActive(), "Lumos was not saved");

            useWand(helper, caster);
            helper.assertTrue(LumosSpell.hasActiveLumos(caster), "Holding right click turned Lumos off");

            SpellCooldowns.clear(caster.getUUID());
            useWand(helper, caster);
            packets.assertLit(helper, observer, caster, false, "casting Lumos again");
            helper.assertFalse(data.getMana().hasLumosActive(), "Lumos stayed saved after toggling off");
            useWand(helper, caster);
            helper.assertFalse(LumosSpell.hasActiveLumos(caster), "Holding right click turned Lumos on again");

            SpellCooldowns.clear(caster.getUUID());
            useWand(helper, caster);
            packets.assertLit(helper, observer, caster, true, "casting Lumos a third time");

            data.getSelectedSpell().setSelectedSpell("nox");
            useWand(helper, caster);
            packets.assertLit(helper, observer, caster, false, "casting Nox");
            helper.assertFalse(data.getMana().hasLumosActive(), "Lumos stayed saved after Nox");

            disconnect(caster);
            disconnect(observer);
        }
    }

    public static void lumosIsSentToAJoiner(GameTestHelper helper) {
        try (LumosPackets packets = new LumosPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            ServerPlayer first = helper.makeMockServerPlayerInLevel();
            packets.assertLit(helper, first, caster, false, "joining with nobody lit");

            turnOnLumos(helper, caster);
            ServerPlayer second = helper.makeMockServerPlayerInLevel();
            packets.assertLit(helper, second, caster, true, "joining after Lumos was cast");

            disconnect(caster);
            disconnect(first);
            disconnect(second);
        }
    }

    public static void savedLumosComesBackOnJoin(GameTestHelper helper) {
        try (LumosPackets packets = new LumosPackets(helper)) {
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            ServerPlayer observer = helper.makeMockServerPlayerInLevel();
            WizardData data = WizardData.get(player);

            data.getMana().setLumosActive(true);
            PlayerJoinHandler.onPlayerLogin(player);
            helper.assertTrue(LumosSpell.hasActiveLumos(player), "The saved Lumos did not come back");
            packets.assertLit(helper, observer, player, true, "joining with Lumos saved");
            packets.assertLit(helper, player, player, true, "joining with Lumos saved");

            data.getMana().setLumosActive(false);
            PlayerJoinHandler.onPlayerLogin(player);
            helper.assertFalse(LumosSpell.hasActiveLumos(player), "Lumos stayed on for a player saved without it");
            packets.assertLit(helper, observer, player, false, "joining without Lumos saved");

            disconnect(player);
            disconnect(observer);
        }
    }

    public static void lumosEndsAtDeath(GameTestHelper helper) {
        try (LumosPackets packets = new LumosPackets(helper)) {
            PlayerList players = helper.getLevel().getServer().getPlayerList();
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            ServerPlayer observer = helper.makeMockServerPlayerInLevel();

            turnOnLumos(helper, player);
            ServerPlayer returned = players.respawn(player, true, Entity.RemovalReason.CHANGED_DIMENSION);
            returned.connection.player = returned;
            helper.assertTrue(LumosSpell.hasActiveLumos(returned), "Lumos was lost on returning from the End");

            ServerPlayer respawned = players.respawn(returned, false, Entity.RemovalReason.KILLED);
            respawned.connection.player = respawned;
            helper.assertFalse(LumosSpell.hasActiveLumos(respawned), "Lumos stayed on after death");
            helper.assertFalse(WizardData.get(respawned).getMana().hasLumosActive(), "Lumos stayed saved after death");
            packets.assertLit(helper, observer, respawned, false, "death");

            disconnect(respawned);
            disconnect(observer);
        }
    }

    public static void lumosEndsAtLogout(GameTestHelper helper) {
        LumosPackets packets = new LumosPackets(helper);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ServerPlayer observer = helper.makeMockServerPlayerInLevel();

        turnOnLumos(helper, player);
        disconnect(player);

        helper.runAfterDelay(2, () -> {
            try (packets) {
                helper.assertFalse(LumosSpell.hasActiveLumos(player), "Lumos stayed on after logout");
                helper.assertTrue(WizardData.get(player).getMana().hasLumosActive(), "Logging out forgot Lumos");
                packets.assertLit(helper, observer, player, false, "logout");
            }
            disconnect(observer);
            helper.succeed();
        });
    }

    public static void lumosSurvivesADimensionChange(GameTestHelper helper) {
        try (LumosPackets packets = new LumosPackets(helper)) {
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);

            turnOnLumos(helper, player);
            player.changeDimension(new DimensionTransition(nether, player.position(), Vec3.ZERO, 0, 0,
                    DimensionTransition.DO_NOTHING));
            helper.assertTrue(LumosSpell.hasActiveLumos(player), "Lumos was lost in another dimension");
            ServerPlayer joiner = helper.makeMockServerPlayerInLevel();
            packets.assertLit(helper, joiner, player, true, "joining after a dimension change");

            disconnect(player);
            disconnect(joiner);
        }
    }

    public static void unloadingALevelKeepsLumos(GameTestHelper helper, ServerPlayer player, Runnable unload) {
        turnOnLumos(helper, player);
        unload.run();
        helper.assertTrue(LumosSpell.hasActiveLumos(player), "Unloading one level turned Lumos off");
        LumosSpell.removeLumos(player, helper.getLevel());
    }

    public static void stoppingTheServerTurnsLumosOff(GameTestHelper helper, ServerPlayer player, Runnable stop) {
        turnOnLumos(helper, player);
        stop.run();
        helper.assertFalse(LumosSpell.hasActiveLumos(player), "Lumos was still on after the server stopped");
    }

    public static void lumosPacketKeepsItsList(GameTestHelper helper) {
        resend(helper, LumosPacket.CODEC, new LumosPacket(List.of()));
        resend(helper, LumosPacket.CODEC, new LumosPacket(List.of(UUID.randomUUID(), UUID.randomUUID())));

        RegistryFriendlyByteBuf buffer =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        buffer.writeVarInt(LumosPacket.MAX_LIT + 1);
        for (int i = 0; i <= LumosPacket.MAX_LIT; i++) {
            buffer.writeUUID(UUID.randomUUID());
        }
        boolean refused = false;
        try {
            LumosPacket.CODEC.decode(buffer);
        } catch (DecoderException e) {
            refused = true;
        }
        helper.assertTrue(refused, "A list longer than the limit was read");
    }

    public static void wandTipSitsAtTheHand(GameTestHelper helper) {
        Vec3 feet = new Vec3(10, 64, 20);
        assertNear(helper, WandTip.thirdPerson("phoenix_wand", feet, 0, false, false), new Vec3(9.65, 64.97, 20.8), "facing south");
        assertNear(helper, WandTip.thirdPerson("phoenix_wand", feet, 0, true, false), new Vec3(10.35, 64.97, 20.8), "left arm");
        assertNear(helper, WandTip.thirdPerson("phoenix_wand", feet, 90, false, false), new Vec3(9.2, 64.97, 19.65), "facing west");
        helper.assertTrue(WandTip.thirdPerson("phoenix_wand", feet, 0, false, true).y < 64.97, "The tip did not drop when crouching");

        Vec3 camera = new Vec3(1, 2, 3);
        Quaternionf south = new Quaternionf().rotationYXZ((float) Math.PI, 0, 0);
        assertNear(helper, WandTip.firstPerson("phoenix_wand", camera, new Quaternionf(), false), new Vec3(1.36, 1.94, 1.82),
                "first person facing north");
        assertNear(helper, WandTip.firstPerson("phoenix_wand", camera, south, false), new Vec3(0.64, 1.94, 4.18),
                "first person facing south");
        assertNear(helper, WandTip.firstPerson("phoenix_wand", camera, south, true), new Vec3(1.36, 1.94, 4.18),
                "first person left arm");
        assertNear(helper, WandTip.firstPerson("phoenix_wand", camera, 0, 0, false), new Vec3(0.64, 1.94, 4.18), "looking south");
        assertNear(helper, WandTip.firstPerson("phoenix_wand", camera, 90, 0, false), new Vec3(-0.18, 1.94, 2.64), "looking west");
        assertNear(helper, WandTip.firstPerson("phoenix_wand", camera, 0, 90, false), new Vec3(0.64, 0.82, 2.94), "looking down");

        assertNear(helper, WandTip.thirdPerson("elder_wand", feet, 0, false, false), new Vec3(9.648, 65.013, 21.033),
                "Elder Wand, third person");
        assertNear(helper, WandTip.thirdPerson("elder_wand", feet, 0, true, true), new Vec3(10.352, 64.32, 20.843),
                "Elder Wand, left arm, crouching");
        assertNear(helper, WandTip.firstPerson("elder_wand", camera, south, false), new Vec3(0.731, 2.094, 4.33),
                "Elder Wand, first person");
        assertNear(helper, WandTip.firstPerson("elder_wand", camera, south, true), new Vec3(1.269, 2.094, 4.33),
                "Elder Wand, first person left arm");
        assertNear(helper, WandTip.thirdPerson("stick", feet, 0, false, false), new Vec3(9.65, 64.97, 20.8),
                "no wand in the hand");
    }

    public static void wandLightSettingIsKept(GameTestHelper helper) {
        try {
            Path folder = Files.createTempDirectory("harrypottermod");
            Path file = folder.resolve("config").resolve("harrypottermod-client.properties");
            helper.assertValueEqual(LightMode.load(file), LightMode.SMOOTH, "mode without a file");

            for (LightMode mode : LightMode.values()) {
                LightMode.save(file, mode);
                helper.assertValueEqual(LightMode.load(file), mode, "mode after saving " + mode);
            }
            Files.writeString(file, "wandLight=sparkly");
            helper.assertValueEqual(LightMode.load(file), LightMode.SMOOTH, "mode from a file with a wrong word");
            Files.writeString(file, "wandLight=\\uZZZZ");
            helper.assertValueEqual(LightMode.load(file), LightMode.SMOOTH, "mode from a broken file");

            helper.assertValueEqual(LightMode.SMOOTH.next(), LightMode.FAST, "after smooth");
            helper.assertValueEqual(LightMode.FAST.next(), LightMode.OFF, "after fast");
            helper.assertValueEqual(LightMode.OFF.next(), LightMode.SMOOTH, "after off");

            Files.delete(file);
            Files.delete(file.getParent());
            Files.delete(folder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void lumosSolemBurnsUndeadInSight(GameTestHelper helper, ServerPlayer player) {
        WizardData data = aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "lumos_solem");
        Zombie open = helper.spawn(EntityType.ZOMBIE, new Vec3(2.5, 2, 2.5));
        Cow cow = helper.spawn(EntityType.COW, new Vec3(6.5, 2, 2.5));
        Zombie hidden = helper.spawn(EntityType.ZOMBIE, new Vec3(4.5, 2, 5.5));
        Zombie burning = helper.spawn(EntityType.ZOMBIE, new Vec3(1.5, 2, 1.5));
        SkeletonHorse tamed = helper.spawn(EntityType.SKELETON_HORSE, new Vec3(6.5, 2, 1.5));
        tamed.setTamed(true);
        burning.setRemainingFireTicks(500);
        List.of(open, cow, hidden, burning, tamed).forEach(mob -> mob.setNoAi(true));
        BlockPos.betweenClosed(0, 1, 4, 7, 7, 4).forEach(pos -> helper.setBlock(pos.immutable(), Blocks.STONE));
        int kills = data.getStats().getKillsWithMagic();

        useWand(helper, player);

        helper.assertValueEqual(open.getRemainingFireTicks(), 80, "fire ticks on a zombie in sight");
        helper.assertTrue(cow.getRemainingFireTicks() <= 0, "Lumos Solem burned a cow");
        helper.assertTrue(hidden.getRemainingFireTicks() <= 0, "Lumos Solem burned through a wall");
        helper.assertTrue(tamed.getRemainingFireTicks() <= 0, "Lumos Solem burned a tamed horse");
        burning.hurt(helper.getLevel().damageSources().onFire(), 1000);
        SpellAfterEffects.countKills(player);
        helper.assertValueEqual(data.getStats().getKillsWithMagic(), kills, "kills after a mob burned by something else");
        open.hurt(helper.getLevel().damageSources().onFire(), 1000);
        SpellAfterEffects.countKills(player);
        helper.assertValueEqual(data.getStats().getKillsWithMagic(), kills + 1, "kills after the zombie burned");
        clearArea(helper, open, cow, hidden, burning, tamed);
    }

    public static void lumosMaximaHangsInTheAirAndGoesOut(GameTestHelper helper, ServerPlayer player) {
        aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "lumos_maxima");
        Husk husk = spawnTarget(helper);
        BlockPos.betweenClosed(0, 1, 7, 7, 7, 7).forEach(pos -> helper.setBlock(pos.immutable(), Blocks.STONE));

        useWand(helper, player);

        List<LumosMaximaEntity> balls =
                helper.getLevel().getEntitiesOfClass(LumosMaximaEntity.class, helper.getBounds());
        helper.assertValueEqual(balls.size(), 1, "balls of light");
        LumosMaximaEntity ball = balls.getFirst();
        tick(ball, 40);
        double wall = helper.absoluteVec(new Vec3(0, 0, 7)).z;
        helper.assertFalse(ball.isRemoved(), "The ball vanished at the wall");
        helper.assertTrue(ball.getZ() < wall && ball.getZ() > wall - 0.5, "The ball did not stop at the wall");
        helper.assertValueEqual(ball.getDeltaMovement(), Vec3.ZERO, "speed at the wall");
        helper.assertValueEqual(husk.getHealth(), husk.getMaxHealth(), "health of a mob the ball flew through");
        helper.assertFalse(ball.getType().canSerialize(), "The ball is saved with the world");
        helper.assertFalse(ball.canChangeDimensions(helper.getLevel(), helper.getLevel()), "The ball can use a portal");
        helper.assertTrue(ball.shouldRenderAtSqrDistance(60 * 60), "The ball is not drawn from 60 blocks away");
        ball.tickCount = LumosMaximaEntity.LIFETIME_TICKS - 1;
        ball.tick();
        helper.assertFalse(ball.isRemoved(), "The ball went out early");
        ball.tickCount = LumosMaximaEntity.LIFETIME_TICKS;
        ball.tick();
        helper.assertTrue(ball.isRemoved(), "The ball did not go out");

        LumosMaximaEntity slow = new LumosMaximaEntity(helper.getLevel(), player);
        slow.send(new Vec3(0, 1, 0), 0.2);
        double from = slow.getY();
        tick(slow, 100);
        helper.assertValueEqual(slow.getDeltaMovement(), Vec3.ZERO, "speed of a ball in open air");
        helper.assertTrue(slow.getY() - from > 1.5 && slow.getY() - from < 2.1,
                "A ball did not slow down and hang, it rose " + (slow.getY() - from));
        clearArea(helper, husk);
    }

    public static void spellBoltIsSentToWatchers(GameTestHelper helper) {
        try (SpellEffectPackets packets = new SpellEffectPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            ServerPlayer near = helper.makeMockServerPlayerInLevel();
            ServerPlayer far = helper.makeMockServerPlayerInLevel();
            WizardData data = aimWand(helper, caster, HarryPotterItemsInit.BASIC_WAND.get(), "stupefy");
            data.getSpellKnowledge().learnSpell("expelliarmus");
            moveAndTrack(near, caster.position());
            moveAndTrack(far, caster.position().add(2000, 0, 0));

            for (String spell : List.of("stupefy", "expelliarmus")) {
                data.getSelectedSpell().setSelectedSpell(spell);
                useWand(helper, caster);
                helper.assertValueEqual(packets.take(caster), List.of(), spell + " light to the caster with no target");
                helper.assertValueEqual(packets.take(near), List.of(), spell + " light nearby with no target");

                Husk target = spawnTarget(helper);
                List<SpellEffectPacket> bolt = List.of(effect(caster.getId(), spell,
                        List.of(target.getBoundingBox().getCenter()), target.getId(), 0));
                useWand(helper, caster);
                helper.assertValueEqual(packets.take(caster), bolt, spell + " light to the caster");
                helper.assertValueEqual(packets.take(near), bolt, spell + " light to a player nearby");
                helper.assertValueEqual(packets.take(far), List.of(), spell + " light to a player far away");
                clearArea(helper, target);
            }

            EnderMan enderman = helper.spawn(EntityType.ENDERMAN, new Vec3(4.5, 2, 5.5));
            enderman.setNoAi(true);
            Vec3 hit = enderman.getBoundingBox().getCenter();
            data.getSelectedSpell().setSelectedSpell("stupefy");
            SpellCooldowns.clear(caster.getUUID());
            useWand(helper, caster);
            helper.assertValueEqual(packets.take(caster), List.of(
                    effect(caster.getId(), "stupefy", List.of(hit), enderman.getId(), 0)),
                    "bolt to an Enderman that teleports");
            clearArea(helper, enderman);

            disconnect(caster);
            disconnect(near);
            disconnect(far);
        }
    }

    public static void castsFlashAtTheWand(GameTestHelper helper) {
        try (SpellEffectPackets packets = new SpellEffectPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            WizardData data = aimWand(helper, caster, HarryPotterItemsInit.BASIC_WAND.get(), "protego");
            for (String spell : List.of("stupefy", "lumos_solem", "nox", "lumos")) {
                data.getSpellKnowledge().learnSpell(spell);
            }
            assertCast(helper, packets, caster, "protego", 50);
            assertCast(helper, packets, caster, "lumos", 0);
            SpellCooldowns.clear(caster.getUUID());
            assertCast(helper, packets, caster, "protego", 50);
            assertCast(helper, packets, caster, "lumos_solem", 0);
            Husk target = spawnTarget(helper);
            useSelected(helper, caster, "stupefy");
            helper.assertValueEqual(packets.take(caster).size(), 1, "bolts sent with Lumos lit");
            assertCast(helper, packets, caster, "nox", 0);
            helper.assertFalse(LumosSpell.hasActiveLumos(caster), "Nox did not turn Lumos off");

            clearArea(helper, target);
            disconnect(caster);
        }
        for (CastLight light : CastLight.values()) {
            boolean flashes = light == CastLight.FLASH || light == CastLight.BOLT;
            helper.assertValueEqual(light.flashes(false), flashes, "flash of " + light);
            helper.assertFalse(light.flashes(true), light + " flashed over Lumos");
        }
    }

    public static void spellEffectPacketTurnsAwayNonsense(GameTestHelper helper) {
        Vec3 caster = new Vec3(10, 64, 10);
        Vec3 near = caster.add(12, 0, 0);
        resend(helper, SpellEffectPacket.CODEC, effect(7, "stupefy", List.of(new Vec3(1.5, 2, -3)), 9, 0));
        resend(helper, SpellEffectPacket.CODEC, effect(7, "protego", List.of(), 0, 150));
        for (SpellEffectPacket.Kind kind : SpellEffectPacket.Kind.values()) {
            resend(helper, SpellEffectPacket.CODEC, new SpellEffectPacket(kind, 7, "accio",
                    List.of(near, caster), 0, 0));
        }

        helper.assertTrue(effect(1, "stupefy", List.of(near), 0, 0).isSensible(caster), "A bolt in range was refused");
        helper.assertTrue(new SpellEffectPacket(SpellEffectPacket.Kind.MANA, 1, "", List.of(), 0, 0)
                .isSensible(caster), "A mana swirl was refused");
        helper.assertFalse(effect(1, "sparkle", List.of(), 0, 0).isSensible(caster), "An unknown spell was accepted");
        helper.assertFalse(new SpellEffectPacket(SpellEffectPacket.Kind.LEARN, 1, "sparkle", List.of(), 0, 0)
                .isSensible(caster), "An unknown spell was learned");
        helper.assertFalse(effect(1, "protego", List.of(), 0, -1).isSensible(caster), "A negative time was accepted");
        helper.assertFalse(effect(1, "protego", List.of(), 0, SpellEffectPacket.MAX_TICKS + 1).isSensible(caster),
                "A shield that lasts too long was accepted");
        helper.assertFalse(effect(1, "accio", Collections.nCopies(SpellEffectPacket.MAX_POINTS + 1, near), 0, 0)
                .isSensible(caster), "Too many points were accepted");
        for (Vec3 point : List.of(caster.add(40, 0, 0), new Vec3(Double.NaN, 64, 10),
                new Vec3(10, Double.POSITIVE_INFINITY, 10))) {
            helper.assertFalse(effect(1, "stupefy", List.of(point), 0, 0).isSensible(caster),
                    "A bolt to " + point + " was accepted");
            helper.assertFalse(effect(1, "accio", List.of(near, point), 0, 0).isSensible(caster),
                    "A second point of " + point + " was accepted");
        }
    }

    public static void spellEffectsIgnoreWhatTheyCannotDraw(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), "stupefy");
        Husk husk = spawnTarget(helper);
        AvadaKedavraEntity curse = new AvadaKedavraEntity(helper.getLevel(), player);
        List<Vec3> here = List.of(player.position());

        for (SpellEffectPacket.Kind kind : SpellEffectPacket.Kind.values()) {
            String spell = kind == SpellEffectPacket.Kind.MANA ? "" : "stupefy";
            Entity right = kind == SpellEffectPacket.Kind.IMPACT ? curse : player;
            SpellEffectPacket packet = new SpellEffectPacket(kind, right.getId(), spell, here, 0, 0);
            helper.assertTrue(packet.canBeDrawnFrom(right), "A good " + kind + " was refused");
            helper.assertFalse(packet.canBeDrawnFrom(null), "A " + kind + " from nobody was accepted");
            helper.assertFalse(packet.canBeDrawnFrom(husk), "A " + kind + " from a husk was accepted");
        }
        helper.assertFalse(effect(player.getId(), "sparkle", here, 0, 0).canBeDrawnFrom(player),
                "An unknown spell was accepted");
        helper.assertFalse(effect(player.getId(), "stupefy", List.of(player.position().add(40, 0, 0)), 0, 0)
                .canBeDrawnFrom(player), "A point far away was accepted");
        helper.assertFalse(new SpellEffectPacket(SpellEffectPacket.Kind.IMPACT, curse.getId(), "avada_kedavra",
                List.of(), 0, 0).canBeDrawnFrom(curse), "An impact with no point was accepted");
        helper.assertTrue(effect(player.getId(), "stupefy", here, Integer.MAX_VALUE, 0).canBeDrawnFrom(player),
                "A target the client doesn't know stopped the bolt");

        clearArea(helper, husk);
        disconnect(player);
    }

    public static void everyWorkingCastSendsOnePacket(GameTestHelper helper) {
        try (SpellEffectPackets packets = new SpellEffectPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            ServerPlayer near = helper.makeMockServerPlayerInLevel();
            moveAndTrack(near, helper.absoluteVec(new Vec3(4.5, 2, 0.5)));

            for (String spell : SpellRegistry.getAllSpells().keySet()) {
                aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), spell);
                stage(helper, caster, spell);
                packets.take(near);
                helper.assertTrue(useWand(helper, caster) != InteractionResult.FAIL, spell + " did not cast");
                List<SpellEffectPacket> sent = packets.take(near);
                helper.assertValueEqual(sent.size(), 1, "packets for " + spell);
                helper.assertValueEqual(sent.get(0).kind(), SpellEffectPacket.Kind.CAST, "kind for " + spell);
                helper.assertValueEqual(sent.get(0).id(), spell, "spell in the packet");
                helper.assertValueEqual(sent.get(0).source(), caster.getId(), "caster of " + spell);
                caster.setHealth(caster.getMaxHealth());
                caster.removeAllEffects();
                clearArea(helper);
            }

            for (String spell : List.of("accio", "alohomora", "episkey", "expelliarmus", "incendio", "obliviate",
                    "petrificus_totalus", "reducto", "reparo", "sectumsempra", "stupefy", "wingardium_leviosa")) {
                aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), spell);
                caster.setXRot(-90);
                packets.take(near);
                helper.assertTrue(useWand(helper, caster) == InteractionResult.FAIL, spell + " cast at nothing");
                helper.assertValueEqual(packets.take(near), List.of(), "packets for a failed " + spell);
            }

            aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), "lumos");
            useWand(helper, caster);
            SpellCooldowns.clear(caster.getUUID());
            packets.take(near);
            useWand(helper, caster);
            helper.assertValueEqual(packets.take(near), List.of(), "packets for turning Lumos off with the wand");

            disconnect(caster);
            disconnect(near);
        }
    }

    public static void booksAndPotionsSendASwirl(GameTestHelper helper) {
        try (SpellEffectPackets packets = new SpellEffectPackets(helper)) {
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            ServerPlayer near = helper.makeMockServerPlayerInLevel();
            aimWand(helper, player, HarryPotterItemsInit.BASIC_WAND.get(), "lumos");
            player.setGameMode(GameType.SURVIVAL);
            moveAndTrack(near, player.position());
            WizardData data = WizardData.get(player);
            SpellKnowledgeHelper.clearAllSpells(player);

            SpellEffectPacket learned = new SpellEffectPacket(SpellEffectPacket.Kind.LEARN, player.getId(), "accio",
                    List.of(), 0, 0);
            player.setItemInHand(InteractionHand.MAIN_HAND,
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get(), 2));
            useWand(helper, player);
            helper.assertValueEqual(packets.take(near), List.of(learned), "packets for learning a spell");
            useWand(helper, player);
            helper.assertValueEqual(packets.take(near), List.of(), "packets for a spell already known");

            SpellEffectPacket drunk = new SpellEffectPacket(SpellEffectPacket.Kind.MANA, player.getId(), "",
                    List.of(), 0, 0);
            data.getMana().setMana(10);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HarryPotterItemsInit.MANA_POTION.get(), 3));
            useWand(helper, player);
            helper.assertValueEqual(packets.take(near), List.of(drunk), "packets for a mana potion");
            data.getMana().setMana(data.getMana().getMaxMana());
            useWand(helper, player);
            helper.assertValueEqual(packets.take(near), List.of(), "packets for a potion with full mana");

            helper.getLevel().getServer().getCommands().performPrefixedCommand(
                    player.createCommandSourceStack().withPermission(2).withSuppressedOutput(), "mana restore");
            helper.assertValueEqual(packets.take(near), List.of(drunk), "packets for /mana restore");

            disconnect(player);
            disconnect(near);
        }
    }

    public static void boltsStopWhereTheSpellDid(GameTestHelper helper) {
        try (SpellEffectPackets packets = new SpellEffectPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), "reducto");
            Husk behind = spawnTarget(helper);
            buildWall(helper, 3, Blocks.STONE.defaultBlockState(), 1, 7);
            useWand(helper, caster);
            SpellEffectPacket atWall = packets.take(caster).get(0);
            double face = helper.absoluteVec(new Vec3(0, 0, 3)).z;
            helper.assertTrue(atWall.end().isPresent() && Math.abs(atWall.end().get().z - face) < 1.0E-6,
                    "The bolt at a wall ended at " + atWall.end() + ", not at " + face);
            helper.assertValueEqual(atWall.target(), SpellEffectPacket.NO_TARGET, "target of a bolt at a wall");
            clearArea(helper, behind);

            aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), "stupefy");
            Husk halfHidden = spawnTarget(helper);
            buildWall(helper, 3, Blocks.STONE.defaultBlockState(), 1, 2);
            buildWall(helper, 3, Blocks.STONE_SLAB.defaultBlockState(), 3, 3);
            Vec3 eyes = halfHidden.getEyePosition();
            useWand(helper, caster);
            SpellEffectPacket overWall = packets.take(caster).get(0);
            helper.assertValueEqual(overWall.end(), Optional.of(eyes), "end of a bolt over a low wall");
            clearArea(helper, halfHidden);

            aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), "reducto");
            Husk open = spawnTarget(helper);
            Vec3 centre = open.getBoundingBox().getCenter();
            useWand(helper, caster);
            SpellEffectPacket atCreature = packets.take(caster).get(0);
            helper.assertValueEqual(atCreature.end(), Optional.of(centre), "end of a bolt at a creature");
            helper.assertValueEqual(atCreature.target(), open.getId(), "target of a bolt at a creature");
            clearArea(helper, open);
            disconnect(caster);
        }
    }

    public static void killingCurseImpactIsSent(GameTestHelper helper) {
        try (SpellEffectPackets packets = new SpellEffectPackets(helper)) {
            ServerPlayer caster = helper.makeMockServerPlayerInLevel();
            ServerPlayer near = helper.makeMockServerPlayerInLevel();
            aimWand(helper, caster, HarryPotterItemsInit.PHOENIX_WAND.get(), "avada_kedavra");
            moveAndTrack(near, caster.position());

            buildWall(helper, 5, Blocks.STONE.defaultBlockState(), 1, 7);
            shootKillingCurse(helper, caster);
            List<SpellEffectPacket> sent = packets.take(near);
            helper.assertValueEqual(sent.size(), 1, "packets for a curse that hits a wall");
            helper.assertValueEqual(sent.get(0).kind(), SpellEffectPacket.Kind.IMPACT, "kind at a wall");
            double face = helper.absoluteVec(new Vec3(0, 0, 5)).z;
            helper.assertTrue(Math.abs(sent.get(0).end().orElseThrow().z - face) < 1.0E-6,
                    "The curse hit the wall at " + sent.get(0).end() + ", not at " + face);
            clearArea(helper);

            Husk target = spawnTarget(helper);
            Vec3 centre = target.getBoundingBox().getCenter();
            shootKillingCurse(helper, caster);
            sent = packets.take(near);
            helper.assertValueEqual(sent.size(), 1, "packets for a curse that hits a creature");
            helper.assertValueEqual(sent.get(0).end(), Optional.of(centre), "where the curse hit the creature");
            helper.assertValueEqual(sent.get(0).target(), target.getId(), "what the curse hit");
            clearArea(helper, target);
            disconnect(caster);
            disconnect(near);
        }
    }

    public static void spellsHideTheirSwirls(GameTestHelper helper, ServerPlayer player) {
        for (String spell : List.of("obliviate", "petrificus_totalus", "sectumsempra", "stupefy",
                "wingardium_leviosa", "protego", "episkey")) {
            aimWand(helper, player, HarryPotterItemsInit.PHOENIX_WAND.get(), spell);
            player.removeAllEffects();
            player.setHealth(spell.equals("episkey") ? 4 : player.getMaxHealth());
            Husk target = spawnTarget(helper);
            useWand(helper, player);
            LivingEntity affected = spell.equals("protego") || spell.equals("episkey") ? player : target;
            helper.assertFalse(affected.getActiveEffects().isEmpty(), spell + " gave no effect");
            for (MobEffectInstance effect : affected.getActiveEffects()) {
                helper.assertFalse(effect.isVisible(), spell + " shows swirls for " + effect);
                helper.assertTrue(effect.showIcon(), spell + " hides the icon of " + effect);
            }
            clearArea(helper, target);
        }
        player.removeAllEffects();
    }

    public static void everySpellHasALook(GameTestHelper helper) {
        for (String spell : SpellRegistry.getAllSpells().keySet()) {
            helper.assertTrue(SpellLook.of(spell).isPresent(), spell + " has no look");
        }
        for (SpellLook look : SpellLook.values()) {
            helper.assertTrue(SpellRegistry.getSpell(look.spellId()).isPresent(), look + " is not a spell");
        }
    }

    public static void everyParticleHasItsSprites(GameTestHelper helper) {
        int ours = 0;
        for (ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE) {
            ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            if (!id.getNamespace().equals(HarryPotterMod.MODID)) {
                continue;
            }
            ours++;
            JsonArray textures = readAsset("particles/" + id.getPath() + ".json").getAsJsonArray("textures");
            helper.assertTrue(!textures.isEmpty(), id + " lists no sprites");
            for (JsonElement texture : textures) {
                ResourceLocation sprite = ResourceLocation.parse(texture.getAsString());
                helper.assertValueEqual(sprite.getNamespace(), HarryPotterMod.MODID, "namespace of " + sprite);
                assertAsset(helper, "textures/particle/" + sprite.getPath() + ".png");
            }
        }
        helper.assertTrue(ours > 0, "No particle types are registered");
        helper.assertValueEqual(ours, HarryPotterParticles.ALL.size(), "particle types registered");
    }

    public static void movingLightsKeepToTheLimit(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        MovingLights lights = new MovingLights();
        for (int i = 0; i < 20; i++) {
            lights.put(i, LightStyle.LUMOS, still(new Vec3(i * 40 + 0.5, 0.5, 0.5), now -> true));
        }
        Vec3 farEnd = new Vec3(19 * 40, 0, 0);

        frames(lights, engine, Vec3.ZERO, 0, 400);
        helper.assertValueEqual(engine.sources(), MovingLights.MAX_LIGHTS, "lights drawn of 20");
        helper.assertTrue(engine.blockLevel(15 * 40, 0, 0) > 0, "The 16th nearest light is dark");
        helper.assertValueEqual(engine.blockLevel(16 * 40, 0, 0), 0, "light of the 17th nearest");

        frames(lights, engine, farEnd, 500, 900);
        helper.assertValueEqual(engine.sources(), MovingLights.MAX_LIGHTS, "lights drawn from the other end");
        helper.assertTrue(engine.blockLevel(19 * 40, 0, 0) > 0, "The nearest light is dark");
        helper.assertValueEqual(engine.blockLevel(0, 0, 0), 0, "light of the one now furthest");

        lights.put("flash", LightStyle.flash("stupefy"),
                still(new Vec3(19 * 40 + 0.5, 0.5, 20.5), now -> now < 1100));
        frames(lights, engine, farEnd, 1000);
        helper.assertTrue(engine.blockLevel(19 * 40, 0, 20) > 0, "The flash did not light at once");
        helper.assertValueEqual(engine.sources(), MovingLights.MAX_LIGHTS, "lights drawn with a flash");
        frames(lights, engine, farEnd, 1100, 1500, 1900);
        helper.assertValueEqual(lights.size(), 20, "lights kept after the flash faded");
        helper.assertValueEqual(engine.blockLevel(19 * 40, 0, 20), 0, "light left by the flash");

        lights.put(19, LightStyle.LUMOS, still(new Vec3(19 * 40 + 0.5, 0.5, 40.5), now -> true));
        frames(lights, engine, farEnd, 1910, 1950);
        helper.assertValueEqual(engine.blockLevel(19 * 40, 0, 0), 0, "light left by the one that was replaced");
        helper.assertValueEqual(engine.sources(), MovingLights.MAX_LIGHTS, "lights drawn after replacing one");

        frames(lights, engine, Vec3.ZERO, 2000, 2400);
        helper.assertTrue(engine.blockLevel(0, 0, 0) > 0, "A light did not come back");
        helper.assertValueEqual(engine.sources(), MovingLights.MAX_LIGHTS, "lights drawn after coming back");
    }

    public static void boltFliesToItsTarget(GameTestHelper helper) {
        Vec3 tip = new Vec3(0.5, 1.5, 0.5);
        Vec3 end = tip.add(0, 0, 12);
        AtomicInteger tips = new AtomicInteger();
        Bolt bolt = new Bolt(() -> tip.add(tips.getAndIncrement(), 0, 0), tip, end, 1000);

        helper.assertTrue(bolt.shines(1000), "The bolt never shone");
        helper.assertValueEqual(bolt.spot(1000).light(), tip, "bolt as it leaves the wand");
        helper.assertTrue(bolt.spot(1150).light().distanceTo(tip.add(0, 0, 6)) < 0.001,
                "The bolt is not half way after 150 ms, it is at " + bolt.spot(1150).light());
        helper.assertValueEqual(bolt.spot(2000).light(), end, "bolt after it arrived");
        helper.assertTrue(bolt.shines(1290) && !bolt.shines(1310), "The bolt did not go out on arrival");
        helper.assertValueEqual(tips.get(), 1, "times the wand tip was read");

        Bolt close = new Bolt(() -> tip, tip, tip.add(0, 0, 0.5), 0);
        helper.assertTrue(close.shines(90) && !close.shines(100), "A short bolt is too short to see");
    }

    public static void lightSpellsHaveTheirOwnColours(GameTestHelper helper) {
        Map<Integer, String> colours = new HashMap<>();
        SpellRegistry.getAllSpells().forEach((id, spell) -> {
            if (spell.castLight() != CastLight.NONE) {
                String other = colours.put(LightStyle.flash(id).colour(), id);
                helper.assertTrue(other == null, id + " has the colour of " + other);
            }
        });
        helper.assertValueEqual(LightStyle.flash("sparkle").colour(), LightStyle.LUMOS.colour(),
                "colour of an unknown spell");
        helper.assertValueEqual(LightStyle.MAXIMA.colour(), LightStyle.flash("lumos_maxima").colour(), "Maxima ball");
        helper.assertValueEqual(LightStyle.SOLEM.colour(), LightStyle.flash("lumos_solem").colour(), "Solem burst");
        helper.assertValueEqual(LightStyle.KILLING_CURSE.colour(), LightStyle.flash("avada_kedavra").colour(),
                "killing curse");

        float[] stupefy = LightColour.multiplier(LightStyle.flash("stupefy").colour());
        helper.assertTrue(stupefy[0] > 1.5f && stupefy[0] <= 2 && stupefy[1] < 0.5f && stupefy[2] < 0.5f,
                "Stupefy does not turn a white wall red: " + Arrays.toString(stupefy));
    }

    public static void colouredLightStaysOffWithOtherRenderers(GameTestHelper helper) {
        for (LightMode mode : List.of(LightMode.SMOOTH, LightMode.FAST)) {
            helper.assertTrue(mode.colours(id -> false), "No colour in " + mode);
            for (String mod : List.of("sodium", "embeddium", "rubidium", "iris", "oculus", "canvas", "vulkanmod")) {
                helper.assertFalse(mode.colours(mod::equals), "Colour with " + mod);
            }
        }
        helper.assertFalse(LightMode.OFF.colours(id -> false), "Colour with the light off");
    }

    public static void lightAtlasKeepsEachFieldInItsSlot(GameTestHelper helper) {
        LightEngine walled = new LightEngine(new MadeUpSpace(pos -> pos.getX() == 3));
        LightEngine open = new LightEngine(new MadeUpSpace(pos -> false));
        lamp(walled, 0.5, 0.5, 0.5, 6, 15);
        LightSource wide = lamp(open, 100.5, 0.5, 0.5, 14, 15);
        walled.update(0);
        open.update(0);
        List<LightEngine.View> views = new ArrayList<>(walled.views());
        views.addAll(open.views());

        LightAtlas atlas = new LightAtlas();
        byte[] texture = new byte[LightAtlas.WIDTH * LightAtlas.HEIGHT * LightAtlas.DEPTH * 2];
        int[] slots = atlas.place(views, upload -> write(helper, texture, upload));
        helper.assertTrue(slots.length == 2 && slots[0] >= 0 && slots[1] >= 0 && slots[0] != slots[1],
                "slots " + Arrays.toString(slots));

        for (int w = 0; w < LightAtlas.DEPTH; w++) {
            for (int v = 0; v < LightAtlas.HEIGHT; v++) {
                for (int u = 0; u < LightAtlas.WIDTH; u++) {
                    int texel = 2 * (u + LightAtlas.WIDTH * (v + LightAtlas.HEIGHT * w));
                    int x = u - LightAtlas.u(slots[0]) - 6;
                    int y = w - 6;
                    int z = v - LightAtlas.v(slots[0]) - 6;
                    LightEngine engine = walled;
                    if (Math.max(Math.max(x, y), z) > 6 || Math.min(x, z) < -6) {
                        engine = open;
                        x = u - LightAtlas.u(slots[1]) - 14 + 100;
                        y = w - 14;
                        z = v - LightAtlas.v(slots[1]) - 14;
                        if (x < 86 || x > 114 || Math.abs(y) > 14 || Math.abs(z) > 14) {
                            helper.assertTrue(texture[texel] == 0 && texture[texel + 1] == 0,
                                    "A texel outside every light was written at " + u + " " + v + " " + w);
                            continue;
                        }
                    }
                    int level = Math.round(engine.level(x, y, z) * 16);
                    helper.assertValueEqual(texture[texel] & 0xFF, level, "level at " + x + " " + y + " " + z);
                }
            }
        }
        int near = 2 * (LightAtlas.u(slots[0]) + 8 + LightAtlas.WIDTH * (LightAtlas.v(slots[0]) + 6
                + LightAtlas.HEIGHT * 6));
        helper.assertValueEqual(texture[near + 1] & 0xFF, 255, "open mark in front of the wall");
        helper.assertValueEqual(texture[near + 3] & 0xFF, 0, "open mark of the wall");

        List<LightAtlas.Upload> uploads = new ArrayList<>();
        atlas.place(views, uploads::add);
        helper.assertValueEqual(uploads.size(), 0, "uploads of fields that did not change");
        wide.move(100.8, 0.5, 0.5, 100.8, 0.5, 0.5);
        open.update(100);
        List<LightEngine.View> moved = new ArrayList<>(walled.views());
        moved.addAll(open.views());
        atlas.place(moved, uploads::add);
        helper.assertValueEqual(uploads.size(), 1, "uploads after one light moved");
        helper.assertValueEqual(uploads.getFirst().u(), LightAtlas.u(slots[1]), "slot of the moved light");
        helper.assertValueEqual(atlas.place(open.views(), uploads::add)[0], slots[1], "slot after the other light went");

        LightEngine crowd = new LightEngine(new MadeUpSpace(pos -> false));
        for (int i = 0; i <= MovingLights.MAX_LIGHTS; i++) {
            lamp(crowd, i * 40 + 0.5, 0.5, 0.5, 4, 15);
        }
        crowd.update(0);
        int[] all = new LightAtlas().place(crowd.views(), upload -> {
        });
        helper.assertValueEqual((int) Arrays.stream(all).filter(slot -> slot >= 0).distinct().count(),
                MovingLights.MAX_LIGHTS, "slots given out");
        helper.assertValueEqual(all[MovingLights.MAX_LIGHTS], -1, "slot of one light too many");
    }

    public static void wandTintWeighsTheLights(GameTestHelper helper) {
        float night = LightColour.ambient(0, 15, 0, 0);
        float noon = LightColour.ambient(0, 15, 1, 0);
        float cave = LightColour.ambient(0, 0, 0, 0);
        float torches = LightColour.ambient(12, 0, 0, 0);
        float alone = LightColour.weights(new float[]{12}, new float[]{night})[0];

        helper.assertTrue(alone > 0.6f && alone < 1, "A dark night gives weak colour: " + alone);
        float day = LightColour.weights(new float[]{12}, new float[]{noon})[0];
        helper.assertTrue(day > 0 && day < 0.25f, "Noon gives more than a hint of colour: " + day);
        helper.assertValueEqual(LightColour.ambient(0, 0, 0, 1), noon, "ambient light with Night Vision");
        helper.assertTrue(LightColour.weights(new float[]{12}, new float[]{torches})[0]
                < LightColour.weights(new float[]{12}, new float[]{cave})[0], "Torches do not weaken the colour");

        float[] two = LightColour.weights(new float[]{12, 6}, new float[]{night, night});
        helper.assertTrue(two[0] < alone && two[1] > 0 && two[0] + two[1] < 1
                && Math.abs(two[0] - 2 * two[1]) < 0.001f, "Two lights mix as " + Arrays.toString(two));
        float[] none = LightColour.weights(new float[]{0, 0}, new float[]{cave, cave});
        helper.assertTrue(cave > 0 && none[0] == 0 && none[1] == 0, "No light gives a tint");
    }

    public static void wandTintFollowsAMover(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = lamp(engine, 0.2, 0.5, 0.5, 8, 15);
        engine.update(0);
        LightTint tint = new LightTint();
        List<LightAtlas.Upload> uploads = new ArrayList<>();
        Vec3 camera = new Vec3(0, 0, -4);
        LightEngine.View before = engine.views().getFirst();
        LightTint.Frame first = tint.frame(engine.views(), pos -> 5, camera, 1000, false, uploads::add);

        source.move(0.8, 0.5, 0.5, 0.8, 0.5, 0.5);
        engine.update(10);
        LightEngine.View after = engine.views().getFirst();
        LightTint.Frame second = tint.frame(engine.views(), pos -> 40, camera, 1016, false, uploads::add);

        Object field = before.field();
        helper.assertTrue(field == after.field(), "The light spread again within one update");
        helper.assertValueEqual(before.x(), 0.2, "view before the move");
        helper.assertValueEqual(after.x(), 0.8, "view after the move");
        helper.assertValueEqual(first.count(), 1, "lights in the frame");
        helper.assertValueEqual(first.lights()[0], 0.2f, "tint before the move");
        helper.assertValueEqual(second.lights()[0], 0.8f, "tint after the move");
        helper.assertValueEqual(second.lights()[2], 4.5f, "tint from the camera");
        helper.assertValueEqual(second.spreads()[0], 0.2f, "where the light spread from");
        helper.assertValueEqual(second.corners()[0], -8f, "corner of the field");
        helper.assertValueEqual(uploads.size(), 1, "uploads of one field");

        helper.assertValueEqual(first.tints()[3], 5f, "ambient light at first");
        helper.assertTrue(second.tints()[3] > 5 && second.tints()[3] < 15,
                "The ambient light jumped to " + second.tints()[3]);
        float settled = tint.frame(engine.views(), pos -> 40, camera, 9000, false, uploads::add).tints()[3];
        helper.assertTrue(Math.abs(settled - 40) < 0.1f, "The ambient light settled at " + settled);
    }

    public static void stoppedLightLosesItsTint(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource source = new LightSource(8, 13, 0xFF1E2E, 0, 400);
        source.move(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
        engine.start(source);
        LightTint tint = new LightTint();

        engine.update(0);
        float full = strength(helper, tint, engine, 0);
        helper.assertValueEqual(full, 13f, "strength of the tint");
        source.stop();
        engine.update(100);
        engine.update(300);
        helper.assertValueEqual(strength(helper, tint, engine, 300), 6.5f, "strength half way out");
        engine.update(600);
        helper.assertValueEqual(engine.views().size(), 0, "views of a light that went out");
        helper.assertValueEqual(tint.frame(engine.views(), pos -> 5, Vec3.ZERO, 600, false, upload -> {
        }).count(), 0, "lights in the frame");
    }

    public static void onlySmoothLumosFlickers(GameTestHelper helper) {
        LightEngine engine = new LightEngine(new MadeUpSpace(pos -> false));
        LightSource lumos = LightStyle.LUMOS.source();
        LightSource flash = LightStyle.flash("protego").source();
        for (LightSource source : List.of(lumos, flash)) {
            source.move(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
            engine.start(source);
        }
        engine.update(0);
        engine.update(1000);
        LightTint tint = new LightTint();

        float lowest = 0;
        float highest = 0;
        float previous = 0;
        for (long now = 1000; now < 21000; now += 16) {
            float[] flickers = tint.frame(engine.views(), pos -> 5, Vec3.ZERO, now, true, upload -> {
            }).flickers();
            helper.assertValueEqual(flickers[1], 0f, "flicker of a spell");
            helper.assertTrue(now == 1000 || Math.abs(flickers[0] - previous) < 0.01f,
                    "Lumos flashed at " + now + " ms");
            previous = flickers[0];
            lowest = Math.min(lowest, previous);
            highest = Math.max(highest, previous);
        }
        helper.assertTrue(highest > 0.01f && lowest < -0.01f && highest <= 0.05f && lowest >= -0.05f,
                "Lumos flickers between " + lowest + " and " + highest);
        float still = tint.frame(engine.views(), pos -> 5, Vec3.ZERO, 1500, false, upload -> {
        }).flickers()[0];
        helper.assertValueEqual(still, 0f, "flicker in Fast");
    }

    public static void newSpellBooksCanBeCrafted(GameTestHelper helper) {
        for (Item book : List.of(HarryPotterItemsInit.SPELL_BOOK_LUMOS_MAXIMA.get(),
                HarryPotterItemsInit.SPELL_BOOK_LUMOS_SOLEM.get())) {
            helper.assertTrue(helper.getLevel().getRecipeManager().getRecipes().stream().anyMatch(recipe -> recipe
                            .value().getResultItem(helper.getLevel().registryAccess()).is(book)),
                    BuiltInRegistries.ITEM.getKey(book) + " has no recipe");
        }
    }

    public static void everySpellHasAMark(GameTestHelper helper) {
        for (String spell : SpellRegistry.getAllSpells().keySet()) {
            assertAsset(helper, "textures/gui/sprites/spell/" + spell + ".png");
        }
    }

    public static void spellBooksHaveTheirOwnTextures(GameTestHelper helper) {
        int books = 0;
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof SpellBookItem)) {
                continue;
            }
            books++;
            String name = BuiltInRegistries.ITEM.getKey(item).getPath();
            String texture = readAsset("models/item/" + name + ".json").getAsJsonObject("textures")
                    .get("layer0").getAsString();
            helper.assertValueEqual(texture, HarryPotterMod.MODID + ":item/" + name, "texture of " + name);
            assertAsset(helper, "textures/item/" + name + ".png");
        }
        helper.assertTrue(books > 0, "No spell books are registered");
    }

    public static void karmaLineStartsWithItsIcon(GameTestHelper helper, ServerPlayer player) {
        assertKarmaIcon(helper, player, 100, "\uE000", "good");
        assertKarmaIcon(helper, player, 0, "\uE001", "neutral");
        assertKarmaIcon(helper, player, -100, "\uE002", "evil");
        assertAsset(helper, "font/karma.json");
    }

    private static void assertKarmaIcon(GameTestHelper helper, ServerPlayer player, int karma, String glyph,
                                        String name) {
        KarmaHelper.setKarma(player, karma);
        Component icon = KarmaCommand.karmaLine(player, karma).getSiblings().get(0);
        helper.assertValueEqual(icon.getString(), glyph, name + " icon");
        helper.assertValueEqual(icon.getStyle().getFont(),
                ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "karma"), name + " font");
        assertAsset(helper, "textures/gui/karma_" + name + ".png");
    }

    private static void assertAsset(GameTestHelper helper, String path) {
        helper.assertTrue(GameTestChecks.class.getResource("/assets/" + HarryPotterMod.MODID + "/" + path) != null,
                "Missing " + path);
    }

    private static float strength(GameTestHelper helper, LightTint tint, LightEngine engine, long now) {
        LightTint.Frame frame = tint.frame(engine.views(), pos -> 5, Vec3.ZERO, now, false, upload -> {
        });
        helper.assertValueEqual(frame.count(), 1, "lights in the frame at " + now + " ms");
        return frame.spreads()[3];
    }

    private static void write(GameTestHelper helper, byte[] texture, LightAtlas.Upload upload) {
        int side = upload.side();
        helper.assertValueEqual(upload.texels().length, 2 * side * side * side, "bytes in an upload");
        for (int w = 0; w < side; w++) {
            for (int v = 0; v < side; v++) {
                System.arraycopy(upload.texels(), 2 * side * (v + side * w), texture, 2 * (upload.u()
                        + LightAtlas.WIDTH * (upload.v() + v + LightAtlas.HEIGHT * w)), 2 * side);
            }
        }
    }

    private static void useSelected(GameTestHelper helper, ServerPlayer player, String spell) {
        WizardData data = WizardData.get(player);
        data.getSelectedSpell().setSelectedSpell(spell);
        data.getMana().setMana(100);
        useWand(helper, player);
    }

    private static void assertCast(GameTestHelper helper, SpellEffectPackets packets, ServerPlayer caster,
                                   String spell, int ticks) {
        useSelected(helper, caster, spell);
        helper.assertValueEqual(packets.take(caster), List.of(effect(caster.getId(), spell, List.of(), 0, ticks)),
                "packets after casting " + spell);
    }

    private static SpellEffectPacket effect(int source, String spell, List<Vec3> points, int target, int ticks) {
        return new SpellEffectPacket(SpellEffectPacket.Kind.CAST, source, spell, points, target, ticks);
    }

    private static void stage(GameTestHelper helper, ServerPlayer caster, String spell) {
        BlockPos ahead = new BlockPos(4, 3, 3);
        switch (spell) {
            case "alohomora" -> helper.setBlock(ahead, Blocks.OAK_FENCE_GATE);
            case "reparo" -> helper.setBlock(ahead, Blocks.CRACKED_STONE_BRICKS);
            case "aguamenti" -> helper.setBlock(ahead, Blocks.STONE);
            case "accio" -> dropItem(helper);
            case "episkey" -> caster.setHealth(4);
            case "expelliarmus", "incendio", "obliviate", "petrificus_totalus", "reducto", "sectumsempra",
                 "stupefy", "wingardium_leviosa" -> spawnTarget(helper);
            default -> {
            }
        }
    }

    private static void buildWall(GameTestHelper helper, int z, BlockState state, int from, int to) {
        BlockPos.betweenClosed(0, from, z, 7, to, z).forEach(pos -> helper.setBlock(pos.immutable(), state));
    }

    private static void moveAndTrack(ServerPlayer player, Vec3 position) {
        player.moveTo(position.x, position.y, position.z);
        player.setChunkTrackingView(ChunkTrackingView.of(player.chunkPosition(), 2));
    }

    private static void tick(Entity entity, int ticks) {
        for (int i = 0; i < ticks; i++) {
            entity.tick();
        }
    }

    private static MovingLights.Glow still(Vec3 position, LongPredicate shines) {
        return new MovingLights.Glow() {
            @Override
            public boolean shines(long now) {
                return shines.test(now);
            }

            @Override
            public MovingLights.Spot spot(long now) {
                return new MovingLights.Spot(position, position);
            }
        };
    }

    private static void frames(MovingLights lights, LightEngine engine, Vec3 camera, long... times) {
        for (long now : times) {
            lights.frame(engine, now, camera, false);
            engine.update(now);
        }
    }

    private static void turnOnLumos(GameTestHelper helper, ServerPlayer player) {
        SpellRegistry.LUMOS.cast(player, helper.getLevel(), null, 1);
        helper.assertTrue(LumosSpell.hasActiveLumos(player), "Lumos did not turn on");
    }

    private static void disconnect(ServerPlayer player) {
        player.connection.disconnect(Component.literal("leaving"));
    }

    private static void assertNear(GameTestHelper helper, Vec3 actual, Vec3 expected, double reach, String when) {
        helper.assertTrue(actual.distanceTo(expected) < reach, when + ": " + actual + " is not near " + expected);
    }

    private static void assertNear(GameTestHelper helper, Vec3 actual, Vec3 expected, String when) {
        helper.assertTrue(actual.distanceTo(expected) < 0.001, "Wand tip " + when + " was " + actual);
    }

    private static final class LumosPackets implements AutoCloseable {
        private final BiConsumer<ServerPlayer, LumosPacket> sender = LumosSpell.sender;
        private final Map<UUID, List<UUID>> lastSent = new HashMap<>();

        private LumosPackets(GameTestHelper helper) {
            LumosSpell.sender = (player, packet) ->
                    lastSent.put(player.getUUID(), resend(helper, LumosPacket.CODEC, packet).lit());
        }

        private void assertLit(GameTestHelper helper, ServerPlayer to, ServerPlayer who, boolean lit, String when) {
            List<UUID> list = lastSent.remove(to.getUUID());
            helper.assertTrue(list != null, "No Lumos list was sent after " + when);
            helper.assertValueEqual(list.contains(who.getUUID()), lit, "the player in the Lumos list after " + when);
        }

        @Override
        public void close() {
            LumosSpell.sender = sender;
        }
    }

    private static final class SpellEffectPackets implements AutoCloseable {
        private final BiConsumer<ServerPlayer, SpellEffectPacket> sender = SpellBroadcast.sender;
        private final Map<UUID, List<SpellEffectPacket>> sent = new HashMap<>();

        private SpellEffectPackets(GameTestHelper helper) {
            SpellBroadcast.sender = (player, packet) -> sent.computeIfAbsent(player.getUUID(), key -> new ArrayList<>())
                    .add(resend(helper, SpellEffectPacket.CODEC, packet));
        }

        private List<SpellEffectPacket> take(ServerPlayer player) {
            List<SpellEffectPacket> packets = sent.remove(player.getUUID());
            return packets == null ? List.of() : packets;
        }

        @Override
        public void close() {
            SpellBroadcast.sender = sender;
        }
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
        return readAsset("lang/en_us.json");
    }

    private static JsonObject readAsset(String asset) {
        String path = "/assets/" + HarryPotterMod.MODID + "/" + asset;
        try (InputStream stream = GameTestChecks.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing " + path);
            }
            return GsonHelper.parse(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class MadeUpSpace implements LightSpace {
        private Predicate<BlockPos> closed;
        private int sealedBelow = Integer.MIN_VALUE;

        private MadeUpSpace(Predicate<BlockPos> closed) {
            this.closed = closed;
        }

        @Override
        public int block(int x, int y, int z) {
            if (closed.test(new BlockPos(x, y, z))) {
                return CLOSED;
            }
            return y == sealedBelow ? SHAPED : 0;
        }

        @Override
        public boolean facesBlock(int x, int y, int z, int dx, int dy, int dz) {
            return dy != 0 && Math.min(y, y + dy) == sealedBelow - 1;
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

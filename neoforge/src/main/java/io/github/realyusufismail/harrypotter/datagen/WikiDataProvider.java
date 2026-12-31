package io.github.realyusufismail.harrypotter.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.villager.ShopTrades;
import io.github.realyusufismail.harrypotter.capabilities.KarmaCapability;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsCapability;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.entities.LumosMaximaEntity;
import io.github.realyusufismail.harrypotter.events.CommandRegistrationHandler;
import io.github.realyusufismail.harrypotter.events.ManaRegenHandler;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.events.VillagerTradeHandler;
import io.github.realyusufismail.harrypotter.handbook.HandbookContent;
import io.github.realyusufismail.harrypotter.items.ManaPotionItem;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.impl.AvadaKedavraSpell;
import io.github.realyusufismail.harrypotter.spells.impl.LumosMaximaSpell;
import io.github.realyusufismail.harrypotter.spells.impl.SectumsempraSpell;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

public class WikiDataProvider implements DataProvider {
    private static final int VILLAGER_LEVELS = 5;
    private static final int TICKS_PER_SECOND = 20;

    private final Path outputFolder;

    public WikiDataProvider(PackOutput packOutput) {
        this.outputFolder = packOutput.getOutputFolder();
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        JsonObject root = new JsonObject();
        root.add("spells", spells());
        root.add("items", items());
        root.add("wands", wands());
        root.add("potions", potions());
        root.add("trades", trades());
        root.add("wandmaker", wandmaker());
        root.add("shops", shops());
        root.add("starter", starter());
        root.add("mana", mana());
        root.add("karma", karma());
        root.add("titles", titles());
        root.add("commands", commands());
        root.add("advancements", advancements());
        root.addProperty("handbookEntries", HandbookContent.entries().size());

        String directory = Objects.requireNonNull(System.getProperty("harrypottermod.wikiData"),
                "harrypottermod.wikiData is not set");
        Path file = outputFolder.resolve(outputFolder.relativize(Path.of(directory, "mod.json")));
        return DataProvider.saveStable(output, root, file);
    }

    @Override
    public String getName() {
        return "Wiki data: harrypottermod";
    }

    private static JsonArray spells() {
        JsonArray array = new JsonArray();
        new TreeMap<>(SpellRegistry.getAllSpells()).forEach((id, spell) -> {
            JsonObject json = new JsonObject();
            json.addProperty("id", id);
            json.addProperty("type", spell.getType().name().toLowerCase(Locale.ROOT));
            json.addProperty("mana", spell.getManaCost());
            json.addProperty("cooldownTicks", spell.getCooldownTicks());
            json.addProperty("usesWandPower", spell.usesWandPower());
            json.add("values", values(spell));
            array.add(json);
        });
        return array;
    }

    private static JsonObject values(Spell spell) {
        List<Class<?>> classes = new ArrayList<>();
        classes.add(spell.getClass());
        if (spell instanceof AvadaKedavraSpell) {
            classes.add(AvadaKedavraEntity.class);
        }
        if (spell instanceof LumosMaximaSpell) {
            classes.add(LumosMaximaEntity.class);
        }

        JsonObject json = new JsonObject();
        for (Class<?> type : classes) {
            for (Field field : type.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                Class<?> fieldType = field.getType();
                if (!Modifier.isStatic(modifiers) || !Modifier.isFinal(modifiers) || !fieldType.isPrimitive()
                        || fieldType == boolean.class || fieldType == char.class) {
                    continue;
                }
                if (json.has(field.getName())) {
                    throw new IllegalStateException("Two constants named " + field.getName() + " for " + spell.getName());
                }
                try {
                    field.setAccessible(true);
                    json.addProperty(field.getName(), (Number) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }
        }
        return json;
    }

    private static List<Item> modItems() {
        return HarryPotterItemsInit.ITEMS.getEntries().stream()
                .sorted(Comparator.comparing((RegistryObject<Item> item) -> item.getId().toString()))
                .map(RegistryObject::get)
                .toList();
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static JsonArray items() {
        JsonArray array = new JsonArray();
        for (Item item : modItems()) {
            ItemStack stack = new ItemStack(item);
            JsonObject json = new JsonObject();
            json.addProperty("id", id(item));
            json.addProperty("rarity", stack.getRarity().getSerializedName());
            json.addProperty("maxStackSize", stack.getMaxStackSize());
            if (item instanceof SpellBookItem book) {
                json.addProperty("spell", book.getSpellId());
            }
            array.add(json);
        }
        return array;
    }

    private static JsonArray wands() {
        JsonArray array = new JsonArray();
        for (Item item : modItems()) {
            if (item instanceof WandItem wand) {
                JsonObject json = new JsonObject();
                json.addProperty("id", id(item));
                json.addProperty("power", wand.getPowerMultiplier());
                json.addProperty("durability", new ItemStack(item).getMaxDamage());
                json.addProperty("core", wand.getCoreType());
                array.add(json);
            }
        }
        return array;
    }

    private static JsonArray potions() {
        JsonArray array = new JsonArray();
        for (Item item : modItems()) {
            if (item instanceof ManaPotionItem potion) {
                JsonObject json = new JsonObject();
                json.addProperty("id", id(item));
                json.addProperty("manaRestored", potion.getManaRestored());
                array.add(json);
            }
        }
        return array;
    }

    private static JsonArray trades() {
        Int2ObjectMap<List<VillagerTrades.ItemListing>> listings = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= VILLAGER_LEVELS; level++) {
            listings.put(level, new ArrayList<>());
        }
        VillagerTradeHandler.addTrades(HarryPotterVillagers.WANDMAKER.get(), listings);

        List<JsonObject> trades = new ArrayList<>();
        for (int level = 1; level <= VILLAGER_LEVELS; level++) {
            for (VillagerTrades.ItemListing listing : listings.get(level)) {
                MerchantOffer offer = listing.getOffer(null, RandomSource.create(0));
                JsonArray costs = new JsonArray();
                costs.add(stack(offer.getBaseCostA()));
                if (!offer.getCostB().isEmpty()) {
                    costs.add(stack(offer.getCostB()));
                }
                JsonObject json = new JsonObject();
                json.addProperty("level", level);
                json.add("costs", costs);
                json.add("result", stack(offer.getResult()));
                json.addProperty("maxUses", offer.getMaxUses());
                trades.add(json);
            }
        }
        trades.sort(Comparator.comparingInt((JsonObject trade) -> trade.get("level").getAsInt())
                .thenComparing(trade -> trade.getAsJsonObject("result").get("item").getAsString())
                .thenComparing(JsonObject::toString));

        JsonArray array = new JsonArray();
        trades.forEach(array::add);
        return array;
    }

    private static JsonObject shops() {
        JsonObject json = new JsonObject();
        for (ShopName shop : ShopName.values()) {
            JsonArray offers = new JsonArray();
            for (ShopTrades.Goods goods : ShopTrades.of(shop)) {
                MerchantOffer offer = goods.offer();
                JsonObject trade = new JsonObject();
                trade.add("cost", stack(offer.getBaseCostA()));
                trade.add("result", stack(offer.getResult()));
                if (goods.colour() != null) {
                    trade.addProperty("colour", goods.colour().getSerializedName());
                }
                trade.addProperty("maxUses", offer.getMaxUses());
                offers.add(trade);
            }
            if (!offers.isEmpty()) {
                json.add(shop.getSerializedName(), offers);
            }
        }
        return json;
    }

    private static JsonObject stack(ItemStack stack) {
        JsonObject json = new JsonObject();
        json.addProperty("item", id(stack.getItem()));
        json.addProperty("count", stack.getCount());
        return json;
    }

    private static JsonObject wandmaker() {
        JsonArray jobBlocks = new JsonArray();
        HarryPotterVillagers.WANDMAKER_POI.get().matchingStates().stream()
                .map(state -> BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())
                .distinct()
                .sorted()
                .forEach(jobBlocks::add);
        JsonObject json = new JsonObject();
        json.add("jobBlocks", jobBlocks);
        return json;
    }

    private static JsonObject starter() {
        JsonArray items = new JsonArray();
        items.add(id(PlayerJoinHandler.STARTER_WAND.get()));
        items.add(id(PlayerJoinHandler.STARTER_HANDBOOK.get()));
        JsonArray spells = new JsonArray();
        PlayerJoinHandler.STARTER_SPELLS.forEach(spells::add);
        JsonObject json = new JsonObject();
        json.add("items", items);
        json.add("spells", spells);
        json.addProperty("selectedSpell", PlayerJoinHandler.STARTER_SELECTED_SPELL);
        return json;
    }

    private static float perSecond(float regenRate) {
        return regenRate * TICKS_PER_SECOND / ManaRegenHandler.REGEN_FREQUENCY;
    }

    private static JsonObject mana() {
        JsonObject regen = new JsonObject();
        regen.addProperty("base", perSecond(ManaRegenHandler.BASE_REGEN_RATE));
        regen.addProperty("standingBonus", perSecond(ManaRegenHandler.STANDING_BONUS));
        regen.addProperty("sprintingChange", perSecond(ManaRegenHandler.SPRINTING_PENALTY));
        regen.addProperty("regenerationEffectBonus", perSecond(ManaRegenHandler.REGEN_POTION_BONUS));
        regen.addProperty("wellFedBonus", perSecond(ManaRegenHandler.WELL_FED_BONUS));
        JsonObject json = new JsonObject();
        json.addProperty("max", ManaCapability.DEFAULT_MAX_MANA);
        json.add("regenPerSecond", regen);
        json.addProperty("wellFedAboveFoodLevel", ManaRegenHandler.WELL_FED_FOOD_LEVEL);
        return json;
    }

    private static JsonObject karma() {
        JsonArray changes = new JsonArray();
        changes.add(karmaChange("avada_kedavra", KarmaHelper.UNFORGIVABLE_KARMA_CHANGE));
        changes.add(karmaChange("sectumsempra", SectumsempraSpell.KARMA_PENALTY));
        JsonObject json = new JsonObject();
        json.addProperty("min", KarmaCapability.MIN_KARMA);
        json.addProperty("max", KarmaCapability.MAX_KARMA);
        json.addProperty("darkWizardAtOrBelow", KarmaCapability.DARK_WIZARD_THRESHOLD);
        json.addProperty("lightWizardAtOrAbove", KarmaCapability.LIGHT_WIZARD_THRESHOLD);
        json.add("changes", changes);
        json.addProperty("healthLostPerUnforgivableCurse", KarmaCapability.HEALTH_PENALTY_PER_CURSE);
        json.addProperty("baseMaxHealth", KarmaHelper.BASE_MAX_HEALTH);
        json.addProperty("minMaxHealth", KarmaHelper.MIN_MAX_HEALTH);
        return json;
    }

    private static JsonObject karmaChange(String spell, int change) {
        JsonObject json = new JsonObject();
        json.addProperty("spell", spell);
        json.addProperty("change", change);
        return json;
    }

    private static JsonArray titles() {
        JsonArray array = new JsonArray();
        WizardStatsCapability.TITLES.stream()
                .sorted(Comparator.comparingInt(WizardStatsCapability.Title::spellsCast))
                .forEach(title -> {
                    JsonObject json = new JsonObject();
                    json.addProperty("name", title.name());
                    json.addProperty("duelsWon", title.duelsWon());
                    json.addProperty("spellsCast", title.spellsCast());
                    array.add(json);
                });
        return array;
    }

    private static JsonArray advancements() {
        JsonArray array = new JsonArray();
        for (WizardAdvancement advancement : WizardAdvancement.values()) {
            array.add(advancement.id().toString());
        }
        return array;
    }

    private static JsonArray commands() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        CommandRegistrationHandler.register(dispatcher);

        Map<String, Integer> commands = new TreeMap<>();
        walk(dispatcher.getRoot(), "", 0, commands);

        JsonArray array = new JsonArray();
        commands.forEach((command, permission) -> {
            JsonObject json = new JsonObject();
            json.addProperty("command", command);
            json.addProperty("permissionLevel", permission);
            array.add(json);
        });
        return array;
    }

    private static void walk(CommandNode<CommandSourceStack> node, String path, int permission,
                             Map<String, Integer> commands) {
        for (CommandNode<CommandSourceStack> child : node.getChildren()) {
            int childPermission = Math.max(permission, permissionLevel(child));
            String name = child instanceof ArgumentCommandNode<?, ?> ? "<" + child.getName() + ">" : child.getName();
            String childPath = path.isEmpty() ? "/" + name : path + " " + name;
            if (child.getCommand() != null) {
                commands.put(childPath, childPermission);
            }
            walk(child, childPath, childPermission, commands);
        }
    }

    private static int permissionLevel(CommandNode<CommandSourceStack> node) {
        for (int level : new int[]{0, 2}) {
            CommandSourceStack source = new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null,
                    level, "wiki", Component.literal("wiki"), null, null);
            if (node.getRequirement().test(source)) {
                return level;
            }
        }
        throw new IllegalStateException("Command node " + node.getName() + " needs more than permission level 2");
    }
}

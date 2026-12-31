package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.advancements.NamedTrigger;
import io.github.realyusufismail.harrypotter.advancements.SpellsKnownTrigger;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterTriggers;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.GameTypePredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.PlayerPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class HarryPotterAdvancementProvider implements AdvancementProvider.AdvancementGenerator {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.withDefaultNamespace("textures/block/dark_oak_planks.png");
    private static final int GOAL_EXPERIENCE = 50;
    private static final int CHALLENGE_EXPERIENCE = 100;

    private Consumer<AdvancementHolder> saver;
    private ExistingFileHelper existingFiles;

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver,
                         ExistingFileHelper existingFiles) {
        this.saver = saver;
        this.existingFiles = existingFiles;

        AdvancementHolder root = save(WizardAdvancement.ROOT, null, AdvancementType.TASK,
                HarryPotterItemsInit.WIZARDS_HANDBOOK,
                Map.of("handbook", has(List.of(HarryPotterItemsInit.WIZARDS_HANDBOOK.get()))));
        AdvancementHolder firstSpell = save(WizardAdvancement.FIRST_SPELL, root, AdvancementType.TASK,
                HarryPotterItemsInit.BASIC_WAND, Map.of("cast", cast(Optional.empty())));
        save(WizardAdvancement.LUMOS, firstSpell, AdvancementType.TASK,
                HarryPotterItemsInit.SPELL_BOOK_LUMOS_MAXIMA, Map.of("cast", cast(SpellRegistry.LUMOS)));

        AdvancementHolder pub = save(WizardAdvancement.LEAKY_CAULDRON, root, AdvancementType.TASK,
                HarryPotterItemsInit.MANA_POTION, Map.of("inside", moment(WizardProgress.IN_LEAKY_CAULDRON)));
        save(WizardAdvancement.TOM, pub, AdvancementType.TASK,
                HarryPotterItemsInit.MINOR_MANA_POTION, Map.of("talked", moment(WizardProgress.MET_TOM)));
        AdvancementHolder wall = save(WizardAdvancement.OPEN_WALL, pub, AdvancementType.TASK,
                HarryPotterItemsInit.APPRENTICE_WAND, Map.of("opened", moment(WizardProgress.OPENED_WALL)));
        AdvancementHolder alley = save(WizardAdvancement.DIAGON_ALLEY, wall, AdvancementType.GOAL,
                HarryPotterItemsInit.SPELL_BOOK_APARECIUM, Map.of("arrived", arrivedInTheAlley()));

        AdvancementHolder spellBook = save(WizardAdvancement.SPELL_BOOK, firstSpell, AdvancementType.TASK,
                HarryPotterItemsInit.SPELL_BOOK_REPARO, Map.of("read", moment(WizardProgress.LEARNED_FROM_BOOK)));
        AdvancementHolder secondWand = save(WizardAdvancement.SECOND_WAND, root, AdvancementType.TASK,
                HarryPotterItemsInit.PHOENIX_WAND,
                Map.of("wand", has(wands(wand -> wand != HarryPotterItemsInit.BASIC_WAND.get()))));
        save(WizardAdvancement.OLLIVANDER, alley, AdvancementType.TASK, HarryPotterItemsInit.UNICORN_WAND,
                Map.of("bought", moment(WizardProgress.boughtIn(ShopName.OLLIVANDERS))));
        save(WizardAdvancement.ACCIO, spellBook, AdvancementType.TASK, HarryPotterItemsInit.SPELL_BOOK_ACCIO,
                Map.of("cast", cast(SpellRegistry.ACCIO)));
        save(WizardAdvancement.STUPEFY, spellBook, AdvancementType.TASK, HarryPotterItemsInit.SPELL_BOOK_STUPEFY,
                Map.of("cast", cast(SpellRegistry.STUPEFY)));
        save(WizardAdvancement.LUMOS_SOLEM, spellBook, AdvancementType.TASK,
                HarryPotterItemsInit.SPELL_BOOK_LUMOS_SOLEM,
                Map.of("burned", moment(WizardProgress.BURNED_UNDEAD)));
        save(WizardAdvancement.DUEL, firstSpell, AdvancementType.GOAL, HarryPotterItemsInit.DRAGON_WAND,
                Map.of("won", moment(WizardProgress.WON_DUEL)));
        save(WizardAdvancement.STRONG_WAND, secondWand, AdvancementType.GOAL, HarryPotterItemsInit.ELDER_WAND,
                Map.of("wand", has(wands(wand -> wand.getPowerMultiplier() >= WizardProgress.STRONG_WAND_POWER))));
        AdvancementHolder fiveSpells = save(WizardAdvancement.FIVE_SPELLS, spellBook, AdvancementType.GOAL,
                HarryPotterItemsInit.SPELL_BOOK_WINGARDIUM_LEVIOSA, Map.of("known", knows()));
        AdvancementHolder fiveShops = save(WizardAdvancement.FIVE_SHOPS, alley, AdvancementType.GOAL,
                HarryPotterItemsInit.GREATER_MANA_POTION,
                Map.of("spree", moment(WizardProgress.SHOPPING_SPREE)));

        Map<String, Criterion<?>> everyShop = new LinkedHashMap<>();
        WizardProgress.shops().forEach(shop ->
                everyShop.put(shop.getSerializedName(), moment(WizardProgress.boughtIn(shop))));
        save(WizardAdvancement.EVERY_SHOP, fiveShops, AdvancementType.CHALLENGE, HarryPotterItemsInit.MASTER_WAND,
                everyShop);

        save(WizardAdvancement.KILLING_CURSE, fiveSpells, AdvancementType.CHALLENGE,
                HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA,
                Map.of("cast", cast(SpellRegistry.AVADA_KEDAVRA)));
    }

    private AdvancementHolder save(WizardAdvancement advancement, AdvancementHolder parent, AdvancementType type,
                                   RegistryObject<Item> icon, Map<String, Criterion<?>> criteria) {
        boolean root = parent == null;
        boolean secret = advancement == WizardAdvancement.KILLING_CURSE;
        Advancement.Builder builder = Advancement.Builder.advancement()
                .display(icon.get(), Component.translatable(advancement.titleKey()),
                        Component.translatable(advancement.descriptionKey()), root ? BACKGROUND : null, type,
                        !root, !root, secret)
                .requirements(AdvancementRequirements.Strategy.AND);
        if (!root) {
            builder.parent(parent);
        }
        criteria.forEach(builder::addCriterion);
        if (type == AdvancementType.GOAL) {
            builder.rewards(AdvancementRewards.Builder.experience(GOAL_EXPERIENCE));
        } else if (type == AdvancementType.CHALLENGE && !secret) {
            builder.rewards(AdvancementRewards.Builder.experience(CHALLENGE_EXPERIENCE));
        }
        return builder.save(saver, advancement.id(), existingFiles);
    }

    private static List<Item> wands(Predicate<WandItem> wanted) {
        return HarryPotterItemsInit.ITEMS.getEntries().stream()
                .sorted(Comparator.comparing((RegistryObject<Item> item) -> item.getId().toString()))
                .map(RegistryObject::get)
                .filter(item -> item instanceof WandItem wand && wanted.test(wand))
                .toList();
    }

    private static Optional<ContextAwarePredicate> notSpectating() {
        return Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity()
                .subPredicate(PlayerPredicate.Builder.player()
                        .setGameType(GameTypePredicate.of(GameType.SURVIVAL, GameType.CREATIVE, GameType.ADVENTURE))
                        .build())
                .build()));
    }

    private static Criterion<?> has(List<Item> anyOf) {
        return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(
                notSpectating(), InventoryChangeTrigger.TriggerInstance.Slots.ANY,
                List.of(ItemPredicate.Builder.item().of(anyOf.toArray(Item[]::new)).build())));
    }

    private static Criterion<?> arrivedInTheAlley() {
        return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new ChangeDimensionTrigger.TriggerInstance(
                notSpectating(), Optional.empty(), Optional.of(DiagonAlley.LEVEL)));
    }

    private static Criterion<?> cast(Spell spell) {
        return cast(Optional.of(spell.getName()));
    }

    private static Criterion<?> cast(Optional<String> spell) {
        return HarryPotterTriggers.SPELL_CAST.get()
                .createCriterion(new NamedTrigger.Instance(notSpectating(), spell));
    }

    private static Criterion<?> moment(String moment) {
        return HarryPotterTriggers.MOMENT.get()
                .createCriterion(new NamedTrigger.Instance(notSpectating(), Optional.of(moment)));
    }

    private static Criterion<?> knows() {
        return HarryPotterTriggers.SPELLS_KNOWN.get()
                .createCriterion(new SpellsKnownTrigger.Instance(notSpectating(), WizardProgress.SPELLS_TO_KNOW));
    }
}

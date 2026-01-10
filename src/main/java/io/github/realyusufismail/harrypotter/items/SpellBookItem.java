package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.util.PlayerDataHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Spell Book item that teaches the player a specific spell when used.
 * Single-use item that grants spell knowledge.
 */
public class SpellBookItem extends Item {
    private final String spellName;

    public SpellBookItem(Properties properties, String spellName) {
        super(properties);
        this.spellName = spellName;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        SpellKnowledgeCapability knowledge = PlayerDataHelper.getSpellKnowledge(player);

        if (knowledge.knowsSpell(spellName)) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("§6You already know this spell!"));
            }
            return InteractionResultHolder.fail(stack);
        }

        // Learn the spell
        knowledge.learnSpell(spellName);

        if (!level.isClientSide) {
            Spell spell = SpellRegistry.getSpell(spellName).orElse(null);
            if (spell != null) {
                player.sendSystemMessage(Component.literal("§dYou have learned: §6" + spellName.toUpperCase() + "§r!"));
                player.sendSystemMessage(spell.getDescription());
            }
        }

        // Play sound effect
        level.playSound(null, player.blockPosition(),
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS, 1.0f, 1.0f);

        // Consume the item
        if (!player.isCreative()) {
            stack.shrink(1);
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Spell spell = SpellRegistry.getSpell(spellName).orElse(null);
        if (spell != null) {
            tooltip.add(Component.literal("§6Teaches: " + spellName.toUpperCase()));
            tooltip.add(Component.literal("§7Mana Cost: " + spell.getManaCost()));
            tooltip.add(Component.literal("§7Type: " + spell.getType().name()));
            tooltip.add(Component.literal(""));
            tooltip.add(spell.getDescription());
            tooltip.add(Component.literal(""));
            tooltip.add(Component.literal("§eRight-click to learn this spell"));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true; // Enchanted glow effect
    }
}


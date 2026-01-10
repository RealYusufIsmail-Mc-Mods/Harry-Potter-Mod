package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.util.PlayerDataHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * Has enchantment glint effect programmatically via isFoil().
 */
public class SpellBookItem extends Item {
    private final String spellName;
    private final int glowColor; // RGB color for future custom rendering

    public SpellBookItem(Properties properties, String spellName) {
        this(properties, spellName, 0xFFFFFF); // Default white glow
    }

    public SpellBookItem(Properties properties, String spellName, int glowColor) {
        super(properties);
        this.spellName = spellName;
        this.glowColor = glowColor;
    }

    public int getGlowColor() {
        return glowColor;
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
                player.sendSystemMessage(Component.literal("§d✦ You have learned: §6" + spellName.toUpperCase() + " §d✦"));
                player.sendSystemMessage(spell.getDescription());
            }

            // Spawn colored particles in a circle around player
            if (level instanceof ServerLevel serverLevel) {
                for (int i = 0; i < 40; i++) {
                    double angle = (2 * Math.PI * i) / 40;
                    double radius = 1.5;
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;

                    serverLevel.sendParticles(
                            ParticleTypes.ENCHANT,
                            player.getX() + offsetX,
                            player.getY() + 1.0,
                            player.getZ() + offsetZ,
                            1,
                            0, 0.5, 0,
                            0.05
                    );
                }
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


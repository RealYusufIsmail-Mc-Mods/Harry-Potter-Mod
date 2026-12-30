package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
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
 * Players start with NO spells - they must learn them all!
 */
public class SpellBookItem extends Item {
    private final String spellId;
    private final int glowColor; // RGB color for visual effects

    public SpellBookItem(Properties properties, String spellId) {
        this(properties, spellId, 0xFFFFFF); // Default white glow
    }

    public SpellBookItem(Properties properties, String spellId, int glowColor) {
        super(properties);
        this.spellId = spellId;
        this.glowColor = glowColor;
    }

    public int getGlowColor() {
        return glowColor;
    }

    public String getSpellId() {
        return spellId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        // Check if player already knows this spell
        if (SpellKnowledgeHelper.knowsSpell(player, spellId)) {
            player.sendSystemMessage(Component.literal("§7You already know this spell!"));
            return InteractionResultHolder.fail(stack);
        }

        // Get spell info for display
        Spell spell = SpellRegistry.getSpell(spellId).orElse(null);
        String displayName = spell != null ? spell.getName() : spellId.toUpperCase();

        // Learn the spell
        boolean learned = SpellKnowledgeHelper.learnSpell(player, spellId, displayName);

        // Sync to client
        if (learned && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            java.util.Set<String> knownSpells = SpellKnowledgeHelper.getSpellKnowledge(serverPlayer).getKnownSpells();
            io.github.realyusufismail.harrypotter.network.PacketHandler.sendToPlayer(
                new io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket(knownSpells),
                serverPlayer
            );
        }

        if (learned && spell != null) {
            // Show spell description
            player.sendSystemMessage(spell.getDescription());
        }

        // Spawn magical particles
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

        // Play sound effect
        level.playSound(null, player.blockPosition(),
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS, 1.0f, 1.0f);

        // Consume the item (single use!)
        if (!player.isCreative()) {
            stack.shrink(1);
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Spell spell = SpellRegistry.getSpell(spellId).orElse(null);
        if (spell != null) {
            tooltip.add(Component.literal("§6Teaches: " + spell.getName()));
            tooltip.add(Component.literal("§7Mana Cost: " + spell.getManaCost()));
            tooltip.add(Component.literal("§7Type: " + spell.getType().name()));
            if (spell.usesWandPower()) {
                tooltip.add(Component.literal("§7Stronger with a more powerful wand"));
            }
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


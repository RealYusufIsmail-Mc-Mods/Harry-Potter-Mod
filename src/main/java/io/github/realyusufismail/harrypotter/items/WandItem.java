package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import io.github.realyusufismail.harrypotter.util.PlayerDataHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class WandItem extends Item {
    private static final Map<Player, Long> COOLDOWNS = new HashMap<>();
    private final float powerMultiplier;
    private final String coreType;

    public WandItem(Properties properties, float powerMultiplier, int durability) {
        this(properties, powerMultiplier, durability, "Basic");
    }

    public WandItem(Properties properties, float powerMultiplier, int durability, String coreType) {
        super(properties.stacksTo(1).durability(durability));
        this.powerMultiplier = powerMultiplier;
        this.coreType = coreType;
    }

    public float getPowerMultiplier() {
        return powerMultiplier;
    }

    public String getCoreType() {
        return coreType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift+Right-Click: Open spell selector GUI
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                // Open spell selector screen on client side
                net.minecraft.client.Minecraft.getInstance().setScreen(
                        new io.github.realyusufismail.harrypotter.gui.SpellSelectorScreen(player)
                );
            }
            return InteractionResultHolder.success(stack);
        }

        // Normal Right-Click: Cast selected spell
        String selectedSpellId = SelectedSpellHelper.getSelectedSpell(player);

        // Special handling for Lumos toggle
        if ("lumos".equals(selectedSpellId) && LumosSpell.hasActiveLumos(player)) {
            // Turn off Lumos if it's already active
            if (!level.isClientSide) {
                LumosSpell.removeLumos(player, level);
            }
            return InteractionResultHolder.success(stack);
        }

        Spell spell = SpellRegistry.getSpell(selectedSpellId).orElse(null);
        if (spell == null) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("§cNo spell selected! Shift+Right-Click to select a spell."));
            }
            return InteractionResultHolder.fail(stack);
        }

        SpellKnowledgeCapability spellKnowledge = PlayerDataHelper.getSpellKnowledge(player);
        if (!spellKnowledge.knowsSpell(selectedSpellId)) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("§cYou haven't learned this spell yet!"));
            }
            return InteractionResultHolder.fail(stack);
        }

        long currentTime = level.getGameTime();
        Long lastCast = COOLDOWNS.get(player);
        if (lastCast != null && currentTime - lastCast < spell.getCooldownTicks()) {
            return InteractionResultHolder.fail(stack);
        }

        // Check and consume mana (ManaHelper handles creative mode unlimited mana)
        if (!ManaHelper.consumeMana(player, spell.getManaCost())) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("§cNot enough mana!"));
            }
            return InteractionResultHolder.fail(stack);
        }

        // Raycast for blocks (entity raycasting is done by individual spells that need it)
        HitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);

        if (!level.isClientSide) {
            boolean success = spell.cast(player, level, hitResult);
            if (success) {
                COOLDOWNS.put(player, currentTime);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));

                // Send feedback with spell name
                player.displayClientMessage(
                    Component.literal("§e✦ §6" + spell.getName().toUpperCase() + "! §e✦"),
                    true
                );
            }
        } else {
            spell.playEffects(player, level);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§5Core: §d" + coreType));
        tooltip.add(Component.literal("§6Power: §e" + (int)(powerMultiplier * 100) + "%"));
        tooltip.add(Component.literal("§7Durability: " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage()));
        tooltip.add(Component.literal(""));

        // Show currently selected spell (client-side only)
        if (context.level() != null && Objects.requireNonNull(context.level(), "Context is null").isClientSide()) {
            Player player = net.minecraft.client.Minecraft.getInstance().player;
            if (player != null) {
                String selectedSpellId = SelectedSpellHelper.getSelectedSpell(player);
                Spell selectedSpell =
                    SpellRegistry.getSpell(selectedSpellId).orElse(null);

                if (selectedSpell != null) {
                    tooltip.add(Component.literal("§aSelected: §e" + selectedSpell.getName()));
                    tooltip.add(Component.literal(""));
                }
            }
        }

        tooltip.add(Component.literal("§7Right-click to cast selected spell"));
        tooltip.add(Component.literal("§7Shift + Right-click to open spell selector"));
    }

    @Override
    public @NotNull UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}


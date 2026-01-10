package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.IManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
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
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WandItem extends Item {
    private static final Map<Player, Long> COOLDOWNS = new HashMap<>();
    private final float powerMultiplier;

    public WandItem(Properties properties, float powerMultiplier, int durability) {
        super(properties.stacksTo(1).durability(durability));
        this.powerMultiplier = powerMultiplier;
    }

    public float getPowerMultiplier() {
        return powerMultiplier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("Spell selector coming in Phase 2!"));
            }
            return InteractionResultHolder.success(stack);
        }

        String spellName = "lumos";

        Spell spell = SpellRegistry.getSpell(spellName).orElse(null);
        if (spell == null) {
            return InteractionResultHolder.fail(stack);
        }

        SpellKnowledgeCapability spellKnowledge = PlayerDataHelper.getSpellKnowledge(player);
        if (!spellKnowledge.knowsSpell(spellName)) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("You haven't learned this spell yet!"));
            }
            return InteractionResultHolder.fail(stack);
        }

        long currentTime = level.getGameTime();
        Long lastCast = COOLDOWNS.get(player);
        if (lastCast != null && currentTime - lastCast < spell.getCooldownTicks()) {
            return InteractionResultHolder.fail(stack);
        }

        IManaCapability mana = PlayerDataHelper.getMana(player);
        if (!mana.consumeMana(spell.getManaCost())) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.literal("Not enough mana!"));
            }
            return InteractionResultHolder.fail(stack);
        }

        HitResult hitResult = level.clip(new ClipContext(
                player.getEyePosition(),
                player.getEyePosition().add(player.getLookAngle().scale(50)),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));

        if (!level.isClientSide) {
            boolean success = spell.cast(player, level, hitResult);
            if (success) {
                COOLDOWNS.put(player, currentTime);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
        } else {
            spell.playEffects(player, level);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Selected Spell: §6Lumos/Nox"));
        tooltip.add(Component.literal("§7Right-click to toggle light"));
        tooltip.add(Component.literal("§7Shift + Right-click for spell menu (Phase 2)"));
        tooltip.add(Component.literal("§ePower: " + (int)(powerMultiplier * 100) + "%"));
        tooltip.add(Component.literal("§7Durability: " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage()));
    }

    @Override
    public @NotNull UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}


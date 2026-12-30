package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.network.SpellCastPacket;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellCooldowns;
import io.github.realyusufismail.harrypotter.spells.SpellLights;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import io.github.realyusufismail.harrypotter.util.PlayerDataHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

import java.util.List;

public class WandItem extends Item {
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
                ClientAccess.openSpellSelector.accept(player);
            }
            return InteractionResultHolder.success(stack);
        }

        if (level.isClientSide) {
            return InteractionResultHolder.consume(stack);
        }

        // Normal Right-Click: Cast selected spell
        String selectedSpellId = SelectedSpellHelper.getSelectedSpell(player);

        if ("lumos".equals(selectedSpellId)) {
            if (SpellCooldowns.isHeld(player.getUUID(), level.getGameTime())) {
                return InteractionResultHolder.fail(stack);
            }
            if (LumosSpell.hasActiveLumos(player)) {
                LumosSpell.removeLumos(player, level);
                return InteractionResultHolder.success(stack);
            }
        }

        Spell spell = SpellRegistry.getSpell(selectedSpellId).orElse(null);
        if (spell == null) {
            player.sendSystemMessage(Component.literal("§cNo spell selected! Shift+Right-Click to select a spell."));
            return InteractionResultHolder.fail(stack);
        }

        SpellKnowledgeCapability spellKnowledge = PlayerDataHelper.getSpellKnowledge(player);
        if (!spellKnowledge.knowsSpell(selectedSpellId)) {
            player.sendSystemMessage(Component.literal("§cYou haven't learned this spell yet!"));
            return InteractionResultHolder.fail(stack);
        }

        if (!ManaHelper.hasMana(player, spell.getManaCost())) {
            player.sendSystemMessage(Component.literal("§cNot enough mana!"));
            return InteractionResultHolder.fail(stack);
        }

        long gameTime = level.getGameTime();
        if (!SpellCooldowns.isReady(player.getUUID(), spell, gameTime)) {
            return InteractionResultHolder.fail(stack);
        }

        // Raycast for blocks (entity raycasting is done by individual spells that need it)
        HitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (!spell.cast(player, level, hitResult, powerMultiplier)) {
            return InteractionResultHolder.fail(stack);
        }

        ManaHelper.consumeMana(player, spell.getManaCost());
        WizardStatsHelper.recordSpellCast(player, spell.getName());
        SpellCooldowns.start(player.getUUID(), spell, gameTime);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));

        // Send feedback with spell name
        player.displayClientMessage(
            Component.literal("§e✦ ")
                .append(spell.getDisplayName().copy().withStyle(ChatFormatting.GOLD))
                .append(Component.literal("§e! ✦")),
            true
        );
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(new SpellCastPacket(spell.getName()), serverPlayer);
            SpellLights.cast(serverPlayer, spell);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§5Core: §d" + coreType));
        tooltip.add(Component.literal("§6Power: §e" + Math.round(powerMultiplier * 100) + "%"));
        tooltip.add(Component.literal("§7Durability: " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage()));
        tooltip.add(Component.literal(""));

        // Show currently selected spell (client-side only)
        Player player = ClientAccess.localPlayer.get();
        if (player != null) {
            String selectedSpellId = SelectedSpellHelper.getSelectedSpell(player);
            Spell selectedSpell =
                SpellRegistry.getSpell(selectedSpellId).orElse(null);

            if (selectedSpell != null) {
                tooltip.add(Component.literal("§aSelected: ")
                        .append(selectedSpell.getDisplayName().copy().withStyle(ChatFormatting.YELLOW)));
                if (selectedSpell.usesWandPower()) {
                    tooltip.add(Component.literal("§7Damage, healing and duration at "
                            + Math.round(powerMultiplier * 100) + "%"));
                }
                tooltip.add(Component.literal(""));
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


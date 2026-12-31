package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/**
 * Mana Potion - Instantly restores mana.
 *
 * Different tiers:
 * - Minor: +25 mana
 * - Standard: +50 mana
 * - Greater: +100 mana (full restore)
 */
public class ManaPotionItem extends Item {

    private final int manaRestored;
    private final String tier;

    public ManaPotionItem(int manaRestored, String tier, Rarity rarity) {
        super(new Properties()
                .stacksTo(16)
                .rarity(rarity));
        this.manaRestored = manaRestored;
        this.tier = tier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            int currentMana = ManaHelper.getMana(player);
            int maxMana = ManaHelper.getMaxMana(player);

            // Check if already at max mana
            if (currentMana >= maxMana) {
                player.displayClientMessage(
                    Component.literal("§eYour mana is already full!"),
                    true
                );
                return InteractionResultHolder.fail(stack);
            }

            // Restore mana
            int before = currentMana;
            ManaHelper.addMana(player, manaRestored);
            int after = ManaHelper.getMana(player);
            int actualRestored = after - before;

            // Consume item
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            // Feedback
            player.displayClientMessage(
                Component.literal(String.format("§b✦ Restored §e%d§b mana! §7(§e%d §7→ §e%d§7)",
                    actualRestored, before, after)),
                true
            );

            SpellBroadcast.mana(player);

            // Sound effect
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS,
                0.5f, 1.5f);

            return InteractionResultHolder.success(stack);
        }

        return InteractionResultHolder.consume(stack);
    }

    public String getTier() {
        return tier;
    }

    public int getManaRestored() {
        return manaRestored;
    }
}


package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/**
 * The Wizard's Handbook - An in-game guide book for the Harry Potter Mod.
 *
 * Features:
 * - Opens as a book screen with a page for each spell
 * - Given to players on first join
 */
public class WizardsHandbookItem extends Item {

    public WizardsHandbookItem() {
        super(new Properties()
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            ClientAccess.openHandbook.accept(OpenHandbookPacket.LAST_PLACE);
        }

        return InteractionResultHolder.success(stack);
    }
}

package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.commands.DuelCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public class PlayerListMixin {
    @Inject(method = "remove", at = @At("HEAD"))
    private void harrypottermod$endDuel(ServerPlayer player, CallbackInfo ci) {
        DuelCommand.onPlayerLeave(player);
    }
}

package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.network.LumosPacket;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.yusufcore.network.ClientPackets;
import io.github.realyusufismail.harrypotter.client.effect.SpellEffects;
import io.github.realyusufismail.harrypotter.gui.HandbookScreen;
import io.github.realyusufismail.harrypotter.gui.SpellSelectorScreen;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.client.Minecraft;

public final class HarryPotterClient {
    private HarryPotterClient() {
    }

    public static void init() {
        WandLight.init();
        ClientPackets.handle(LumosPacket.TYPE, LumosPacket::handle);
        ClientPackets.handle(SpellEffectPacket.TYPE, SpellEffectPacket::handle);
        ClientPackets.handle(OpenHandbookPacket.TYPE, OpenHandbookPacket::handle);
        ClientAccess.showSpellEffect = packet -> {
            WandLight.cast(packet);
            SpellEffects.show(packet);
        };
        ClientAccess.showSpellTrail = SpellEffects::trail;
        ClientAccess.openSpellSelector = player -> Minecraft.getInstance().setScreen(new SpellSelectorScreen(player));
        ClientAccess.openHandbook = HandbookScreen::open;
        ClientAccess.localPlayer = () -> Minecraft.getInstance().player;
        ClientAccess.firstPerson = () -> Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }
}

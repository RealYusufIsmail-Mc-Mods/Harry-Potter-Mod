package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.alley.AlleyLayout;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;

public class ServerStopHandler {
    public static void onServerStopped() {
        LumosSpell.clearAllLumos();
        AlleyLayout.forget();
    }
}

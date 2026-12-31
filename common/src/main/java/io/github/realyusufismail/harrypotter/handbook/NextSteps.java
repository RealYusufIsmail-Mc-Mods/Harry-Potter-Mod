package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public final class NextSteps {
    private NextSteps() {
    }

    public static List<WizardAdvancement> shown(Set<WizardAdvancement> done) {
        return Arrays.stream(WizardAdvancement.values())
                .filter(step -> !step.hidden() || done.contains(step))
                .toList();
    }

    public static @Nullable WizardAdvancement next(Set<WizardAdvancement> done) {
        return shown(done).stream().filter(step -> !done.contains(step)).findFirst().orElse(null);
    }
}

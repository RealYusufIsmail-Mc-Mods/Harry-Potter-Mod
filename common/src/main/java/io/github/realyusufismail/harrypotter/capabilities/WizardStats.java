package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Locale;

public record WizardStats(int duelsWon, int duelsLost, int spellsCast, int killsWithMagic,
                          int lumosUses, int stupefyUses, int protegoUses, int expelliarmusUses, int accioUses,
                          String currentTitle) {
    public record Title(String name, int duelsWon, int spellsCast) {
    }

    private static final String ID = "harrypottermod:stats";
    public static final String FIRST_TITLE = "Apprentice Wizard";

    public static final List<Title> TITLES = List.of(
            new Title("Legendary Wizard", 100, 1000),
            new Title("Master Wizard", 50, 500),
            new Title("Expert Wizard", 25, 200),
            new Title("Skilled Wizard", 10, 100),
            new Title("Journeyman Wizard", 0, 50),
            new Title("Novice Wizard", 0, 10),
            new Title(FIRST_TITLE, 0, 0));

    public static final WizardStats NEW = new WizardStats(0, 0, 0, 0, 0, 0, 0, 0, 0, FIRST_TITLE);

    public static final Codec<WizardStats> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            count("duelsWon").forGetter(WizardStats::duelsWon),
            count("duelsLost").forGetter(WizardStats::duelsLost),
            count("spellsCast").forGetter(WizardStats::spellsCast),
            count("killsWithMagic").forGetter(WizardStats::killsWithMagic),
            count("lumosUses").forGetter(WizardStats::lumosUses),
            count("stupefyUses").forGetter(WizardStats::stupefyUses),
            count("protegoUses").forGetter(WizardStats::protegoUses),
            count("expelliarmusUses").forGetter(WizardStats::expelliarmusUses),
            count("accioUses").forGetter(WizardStats::accioUses),
            SavedFields.field(ID, "currentTitle", Codec.STRING, FIRST_TITLE).forGetter(WizardStats::currentTitle)
    ).apply(instance, WizardStats::new));

    private static MapCodec<Integer> count(String name) {
        return SavedFields.field(ID, name, Codec.INT, 0);
    }

    public WizardStats withDuelWon() {
        return titled(duelsWon + 1, spellsCast, killsWithMagic);
    }

    public WizardStats withDuelLost() {
        return new WizardStats(duelsWon, duelsLost + 1, spellsCast, killsWithMagic, lumosUses, stupefyUses,
                protegoUses, expelliarmusUses, accioUses, currentTitle);
    }

    public WizardStats withMagicKill() {
        return titled(duelsWon, spellsCast, killsWithMagic + 1);
    }

    public WizardStats withSpellUse(String spell) {
        String name = spell.toLowerCase(Locale.ROOT);
        return new WizardStats(duelsWon, duelsLost, spellsCast, killsWithMagic,
                lumosUses + uses("lumos", name), stupefyUses + uses("stupefy", name),
                protegoUses + uses("protego", name), expelliarmusUses + uses("expelliarmus", name),
                accioUses + uses("accio", name), currentTitle)
                .titled(duelsWon, spellsCast + 1, killsWithMagic);
    }

    private static int uses(String tracked, String cast) {
        return tracked.equals(cast) ? 1 : 0;
    }

    public int spellMastery(String spell) {
        return switch (spell.toLowerCase(Locale.ROOT)) {
            case "lumos" -> lumosUses;
            case "stupefy" -> stupefyUses;
            case "protego" -> protegoUses;
            case "expelliarmus" -> expelliarmusUses;
            case "accio" -> accioUses;
            default -> 0;
        };
    }

    private WizardStats titled(int won, int cast, int kills) {
        String title = TITLES.stream()
                .filter(each -> won >= each.duelsWon() && cast >= each.spellsCast())
                .findFirst()
                .map(Title::name)
                .orElse(currentTitle);
        return new WizardStats(won, duelsLost, cast, kills, lumosUses, stupefyUses, protegoUses, expelliarmusUses,
                accioUses, title);
    }
}

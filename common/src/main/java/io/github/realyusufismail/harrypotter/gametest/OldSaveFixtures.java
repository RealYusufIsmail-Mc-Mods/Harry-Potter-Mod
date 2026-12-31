package io.github.realyusufismail.harrypotter.gametest;

/** The mod's part of player files written by the 0.2.0 code, with the older NeoForge layout of the same player. */
final class OldSaveFixtures {
    static final String FULL = "{harrypottermod:{first_join:1b,karma:{karma:-55,unforgivableCount:3},mana:{hasLumosActive:"
            + "1b,mana:40,maxMana:150,regenAccumulator:0.5f,regenRate:0.75f},received_handbook:1b,selecte"
            + "d_spell:{selected_spell:\"accio\"},spell_knowledge:{count:5,spell_0:\"lumos\",spell_1:\"accio\","
            + "spell_2:\"protego\",spell_3:\"nox\",spell_4:\"vanished_spell\"},street_version:2,way_back:{dimen"
            + "sion:\"minecraft:the_nether\",x:12.5d,y:70.0d,yaw:90.0f,z:-8.25d},wizard_stats:{accioUses:29"
            + ",currentTitle:\"Skilled Wizard\",duelOpponent:[I;0,0,0,48879],duelStartTime:1234567890123L,d"
            + "uelsLost:4,duelsWon:11,expelliarmusUses:23,inDuel:1b,killsWithMagic:7,lumosUses:13,protego"
            + "Uses:19,spellsCast:123,stupefyUses:17}}}";

    static final String NEW_PLAYER = "{harrypottermod:{first_join:0b,karma:{karma:0,unforgivableCount:0},mana:{hasLumosActive:0b"
            + ",mana:100,maxMana:100,regenAccumulator:0.0f,regenRate:0.1f},received_handbook:0b,selected_"
            + "spell:{selected_spell:\"lumos\"},spell_knowledge:{count:0},street_version:1,wizard_stats:{ac"
            + "cioUses:0,currentTitle:\"Apprentice Wizard\",duelStartTime:0L,duelsLost:0,duelsWon:0,expelli"
            + "armusUses:0,inDuel:0b,killsWithMagic:0,lumosUses:0,protegoUses:0,spellsCast:0,stupefyUses:"
            + "0}}}";

    static final String LEGACY_NEOFORGE = "{NeoForgeData:{\"harrypottermod:first_join\":1b,\"harrypottermod:received_handbook\":1b},\"neof"
            + "orge:attachments\":{\"harrypottermod:karma\":{karma:-55,unforgivableCount:3},\"harrypottermod:"
            + "mana\":{hasLumosActive:1b,mana:40,maxMana:150,regenAccumulator:0.5f,regenRate:0.75f},\"harry"
            + "pottermod:selected_spell\":{selected_spell:\"accio\"},\"harrypottermod:spell_knowledge\":{count"
            + ":5,spell_0:\"lumos\",spell_1:\"accio\",spell_2:\"protego\",spell_3:\"nox\",spell_4:\"vanished_spell"
            + "\"},\"harrypottermod:wizard_stats\":{accioUses:29,currentTitle:\"Skilled Wizard\",duelOpponent:"
            + "[I;0,0,0,48879],duelStartTime:1234567890123L,duelsLost:4,duelsWon:11,expelliarmusUses:23,i"
            + "nDuel:1b,killsWithMagic:7,lumosUses:13,protegoUses:19,spellsCast:123,stupefyUses:17}}}";

    private OldSaveFixtures() {
    }
}

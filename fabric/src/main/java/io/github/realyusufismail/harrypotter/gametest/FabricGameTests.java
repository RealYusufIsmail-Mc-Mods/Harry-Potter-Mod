package io.github.realyusufismail.harrypotter.gametest;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public class FabricGameTests implements FabricGameTest {
    private static final String EMPTY = "harrypottermod:empty";

    @BeforeBatch(batch = "defaultBatch")
    public static void keepSpawnLoaded(ServerLevel level) {
        GameTestChecks.keepSpawnLoaded(level);
    }

    @GameTest(template = EMPTY)
    public void registeredContent(GameTestHelper helper) {
        GameTestChecks.registeredContent(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void knownSpellCostsMana(GameTestHelper helper) {
        GameTestChecks.knownSpellCostsMana(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void unknownSpellDoesNotCast(GameTestHelper helper) {
        GameTestChecks.unknownSpellDoesNotCast(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void playerDataSurvivesSaveAndLoad(GameTestHelper helper) {
        GameTestChecks.playerDataSurvivesSaveAndLoad(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void legacyNeoForgeDataLoads(GameTestHelper helper) {
        GameTestChecks.legacyNeoForgeDataLoads(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void playerDataAfterDeath(GameTestHelper helper) {
        GameTestChecks.playerDataAfterDeath(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void playerDataKeptWithoutDeath(GameTestHelper helper) {
        GameTestChecks.playerDataKeptWithoutDeath(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void selectSpellPacketChecksTheId(GameTestHelper helper) {
        GameTestChecks.selectSpellPacketChecksTheId(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void loginGivesStarterKitOnce(GameTestHelper helper) {
        GameTestChecks.loginGivesStarterKitOnce(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandmakerTrades(GameTestHelper helper) {
        GameTestChecks.wandmakerTrades(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandmakerDoesNotSellTheElderWand(GameTestHelper helper) {
        GameTestChecks.wandmakerDoesNotSellTheElderWand(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void oldWandmakerStopsSellingTheElderWand(GameTestHelper helper) {
        GameTestChecks.oldWandmakerStopsSellingTheElderWand(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandCoresAreRealCores(GameTestHelper helper) {
        GameTestChecks.wandCoresAreRealCores(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellsHaveLangKeys(GameTestHelper helper) {
        GameTestChecks.spellsHaveLangKeys(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void commandsRegistered(GameTestHelper helper) {
        GameTestChecks.commandsRegistered(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void villageTagLoads(GameTestHelper helper) {
        GameTestChecks.villageTagLoads(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellCommandNeedsOperator(GameTestHelper helper) {
        GameTestChecks.spellCommandNeedsOperator(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void clearedSpellsStayCleared(GameTestHelper helper) {
        GameTestChecks.clearedSpellsStayCleared(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandmakerTalksToEachPlayer(GameTestHelper helper) {
        GameTestChecks.wandmakerTalksToEachPlayer(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void everySpellCostsItsMana(GameTestHelper helper) {
        GameTestChecks.everySpellCostsItsMana(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void failedCastCostsNothing(GameTestHelper helper) {
        GameTestChecks.failedCastCostsNothing(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellsHaveTheirOwnCooldown(GameTestHelper helper) {
        GameTestChecks.spellsHaveTheirOwnCooldown(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wallsBlockSpells(GameTestHelper helper) {
        GameTestChecks.wallsBlockSpells(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandPowerChangesSpells(GameTestHelper helper) {
        GameTestChecks.wandPowerChangesSpells(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void screenDataFollowsTheServer(GameTestHelper helper) {
        GameTestChecks.screenDataFollowsTheServer(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void screenDataFollowsARespawn(GameTestHelper helper) {
        GameTestChecks.screenDataFollowsARespawn(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void unsentScreenDataIsRetried(GameTestHelper helper) {
        GameTestChecks.unsentScreenDataIsRetried(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void playerTickReachesTheMod(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        MinecraftServer server = helper.getLevel().getServer();
        GameTestChecks.playerTickReachesTheMod(helper, player,
                () -> ServerTickEvents.END_SERVER_TICK.invoker().onEndTick(server));
        server.getPlayerList().remove(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void beatingTheOpponentEndsTheDuel(GameTestHelper helper) {
        GameTestChecks.beatingTheOpponentEndsTheDuel(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void leavingEndsTheDuel(GameTestHelper helper) {
        GameTestChecks.leavingEndsTheDuel(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void duelSurvivesLeavingTheEnd(GameTestHelper helper) {
        GameTestChecks.duelSurvivesLeavingTheEnd(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellsAndMagicKillsCount(GameTestHelper helper) {
        GameTestChecks.spellsAndMagicKillsCount(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void killingCurseIsARealDeath(GameTestHelper helper) {
        GameTestChecks.killingCurseIsARealDeath(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyStaysInItsChunk(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStaysInItsChunk(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void deadPlayersCannotStartADuel(GameTestHelper helper) {
        GameTestChecks.deadPlayersCannotStartADuel(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lastingSpellDamageCounts(GameTestHelper helper) {
        GameTestChecks.lastingSpellDamageCounts(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void otherDeathsAreNotMagicKills(GameTestHelper helper) {
        GameTestChecks.otherDeathsAreNotMagicKills(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void killingCurseSparesArmourStands(GameTestHelper helper) {
        GameTestChecks.killingCurseSparesArmourStands(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void dragonCountsAsAMagicKill(GameTestHelper helper) {
        GameTestChecks.dragonCountsAsAMagicKill(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public void villagerBecomesWandmaker(GameTestHelper helper) {
        GameTestChecks.villagerBecomesWandmaker(helper);
    }

    @GameTest(template = EMPTY)
    public void petrifiedTargetIsNotGivenJumpBoost(GameTestHelper helper) {
        GameTestChecks.petrifiedTargetIsNotGivenJumpBoost(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public void levitatedItemComesDown(GameTestHelper helper) {
        GameTestChecks.levitatedItemComesDown(helper, player(helper));
    }

    @GameTest(template = EMPTY)
    public void expelliarmusEmptiesTheMainHand(GameTestHelper helper) {
        GameTestChecks.expelliarmusEmptiesTheMainHand(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyIsBuiltOnce(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsBuiltOnce(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyMatchesItsStreetFile(GameTestHelper helper) {
        GameTestChecks.diagonAlleyMatchesItsStreetFile(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyNamesItsShops(GameTestHelper helper) {
        GameTestChecks.diagonAlleyNamesItsShops(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyReplacesTheOldStreet(GameTestHelper helper) {
        GameTestChecks.diagonAlleyReplacesTheOldStreet(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyMovesAPlayerWhoLoggedOutInTheOldStreet(GameTestHelper helper) {
        GameTestChecks.diagonAlleyMovesAPlayerWhoLoggedOutInTheOldStreet(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "alleyStays", timeoutTicks = 1200)
    public void diagonAlleyStaysAsBuilt(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStaysAsBuilt(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyKeepsItsStreetWhenAReloadBreaksIt(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsStreetWhenAReloadBreaksIt(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyUnload", timeoutTicks = 1200)
    public void diagonAlleyFindsMrOllivanderInAnUnloadedChunk(GameTestHelper helper) {
        GameTestChecks.diagonAlleyFindsMrOllivanderInAnUnloadedChunk(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyIsBuiltAgainAfterAHalfBuild(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsBuiltAgainAfterAHalfBuild(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyHasAnArchWallAndClosedEdges(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasAnArchWallAndClosedEdges(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyMarkAndWayBackAreSaved(GameTestHelper helper) {
        GameTestChecks.diagonAlleyMarkAndWayBackAreSaved(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyTakesYouBackWhereYouWere(GameTestHelper helper) {
        GameTestChecks.diagonAlleyTakesYouBackWhereYouWere(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyTakesYouNearbyWhenYourSpotIsTaken(GameTestHelper helper) {
        GameTestChecks.diagonAlleyTakesYouNearbyWhenYourSpotIsTaken(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyTakesYouHomeWhenTheWayBackIsGone(GameTestHelper helper) {
        GameTestChecks.diagonAlleyTakesYouHomeWhenTheWayBackIsGone(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyPutsYouBackIfYouFall(GameTestHelper helper) {
        GameTestChecks.diagonAlleyPutsYouBackIfYouFall(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyHasNoBedsRaidsWeatherOrSpawns(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasNoBedsRaidsWeatherOrSpawns(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyIsInOldWorldsWithoutAWarning(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsInOldWorldsWithoutAWarning(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void newPlainsGetNoDiagonAlley(GameTestHelper helper) {
        GameTestChecks.newPlainsGetNoDiagonAlley(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void oldDiagonAlleyStreetsStillLoad(GameTestHelper helper) {
        GameTestChecks.oldDiagonAlleyStreetsStillLoad(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyHasItsOwnBorder(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasItsOwnBorder(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyKeepsWizardData(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsWizardData(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void tomIsAtHisBarAfterAReload(GameTestHelper helper) {
        GameTestChecks.tomIsAtHisBarAfterAReload(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyKeepsMrOllivanderInHisShop(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsMrOllivanderInHisShop(helper);
    }

    @GameTest(template = EMPTY)
    public void wandmakersHaveClothes(GameTestHelper helper) {
        GameTestChecks.wandmakersHaveClothes(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyIsSavedBeforeItIsMarked(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsSavedBeforeItIsMarked(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyStopsPlayersChangingBlocks(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStopsPlayersChangingBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyStopsTheWorldChangingBlocks(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStopsTheWorldChangingBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyKeepsThingsInPlace(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsThingsInPlace(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyStopsSpellsThatChangeBlocks(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStopsSpellsThatChangeBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyKeepsMrOllivander(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsMrOllivander(helper);
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyGetsYouOutWhenTheFloorIsGone(GameTestHelper helper) {
        GameTestChecks.diagonAlleyGetsYouOutWhenTheFloorIsGone(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void diagonAlleyCommandTakesYouThere(GameTestHelper helper) {
        GameTestChecks.diagonAlleyCommandTakesYouThere(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookCoversContent(GameTestHelper helper) {
        GameTestChecks.handbookCoversContent(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookKeysAreTranslated(GameTestHelper helper) {
        GameTestChecks.handbookKeysAreTranslated(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookBlocksFitThreeLines(GameTestHelper helper) {
        GameTestChecks.handbookBlocksFitThreeLines(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookNextStepsFollowTheAdvancements(GameTestHelper helper) {
        GameTestChecks.handbookNextStepsFollowTheAdvancements(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookDoesNotSellTheElderWand(GameTestHelper helper) {
        GameTestChecks.handbookDoesNotSellTheElderWand(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookRecipesMatchTheRecipes(GameTestHelper helper) {
        GameTestChecks.handbookRecipesMatchTheRecipes(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void handbookCommandChecksThePage(GameTestHelper helper) {
        GameTestChecks.handbookCommandChecksThePage(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandWindowSettingKeepsTheLightSetting(GameTestHelper helper) {
        GameTestChecks.wandWindowSettingKeepsTheLightSetting(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void manaBarKeepsItsSizeAndPlace(GameTestHelper helper) {
        GameTestChecks.manaBarKeepsItsSizeAndPlace(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandHintShowsTheRightRows(GameTestHelper helper) {
        GameTestChecks.wandHintShowsTheRightRows(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellBooksShowTheSpellName(GameTestHelper helper) {
        GameTestChecks.spellBooksShowTheSpellName(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightStopsAtAWall(GameTestHelper helper) {
        GameTestChecks.lightStopsAtAWall(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightDoesNotSqueezeBetweenEdges(GameTestHelper helper) {
        GameTestChecks.lightDoesNotSqueezeBetweenEdges(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightFollowsVanillaBlocks(GameTestHelper helper) {
        GameTestChecks.lightFollowsVanillaBlocks(helper);
    }

    @GameTest(template = EMPTY)
    public void lightWeakensWithDistance(GameTestHelper helper) {
        GameTestChecks.lightWeakensWithDistance(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightFadesInAndOut(GameTestHelper helper) {
        GameTestChecks.lightFadesInAndOut(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void unmovedLightDoesNoWork(GameTestHelper helper) {
        GameTestChecks.unmovedLightDoesNoWork(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void movedLightFloodsOnlyInANewBlock(GameTestHelper helper) {
        GameTestChecks.movedLightFloodsOnlyInANewBlock(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void changedBlockUpdatesNearbyLights(GameTestHelper helper) {
        GameTestChecks.changedBlockUpdatesNearbyLights(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void loadedChunkUpdatesNearbyLights(GameTestHelper helper) {
        GameTestChecks.loadedChunkUpdatesNearbyLights(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightCanBeStartedAgain(GameTestHelper helper) {
        GameTestChecks.lightCanBeStartedAgain(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightStaysOnTheNearSideOfAWall(GameTestHelper helper) {
        GameTestChecks.lightStaysOnTheNearSideOfAWall(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightReportsTheSectionsThatChanged(GameTestHelper helper) {
        GameTestChecks.lightReportsTheSectionsThatChanged(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightLevelsCanBeReadDuringUpdates(GameTestHelper helper) {
        GameTestChecks.lightLevelsCanBeReadDuringUpdates(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosSolemBurnsUndeadInSight(GameTestHelper helper) {
        GameTestChecks.lumosSolemBurnsUndeadInSight(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosMaximaHangsInTheAirAndGoesOut(GameTestHelper helper) {
        GameTestChecks.lumosMaximaHangsInTheAirAndGoesOut(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellBoltIsSentToWatchers(GameTestHelper helper) {
        GameTestChecks.spellBoltIsSentToWatchers(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void castsFlashAtTheWand(GameTestHelper helper) {
        GameTestChecks.castsFlashAtTheWand(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellEffectsIgnoreWhatTheyCannotDraw(GameTestHelper helper) {
        GameTestChecks.spellEffectsIgnoreWhatTheyCannotDraw(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void everyWorkingCastSendsOnePacket(GameTestHelper helper) {
        GameTestChecks.everyWorkingCastSendsOnePacket(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void booksAndPotionsSendASwirl(GameTestHelper helper) {
        GameTestChecks.booksAndPotionsSendASwirl(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void boltsStopWhereTheSpellDid(GameTestHelper helper) {
        GameTestChecks.boltsStopWhereTheSpellDid(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void killingCurseImpactIsSent(GameTestHelper helper) {
        GameTestChecks.killingCurseImpactIsSent(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void everySpellHasALook(GameTestHelper helper) {
        GameTestChecks.everySpellHasALook(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void everyParticleHasItsSprites(GameTestHelper helper) {
        GameTestChecks.everyParticleHasItsSprites(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellsHideTheirSwirls(GameTestHelper helper) {
        GameTestChecks.spellsHideTheirSwirls(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellEffectPacketTurnsAwayNonsense(GameTestHelper helper) {
        GameTestChecks.spellEffectPacketTurnsAwayNonsense(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void movingLightsKeepToTheLimit(GameTestHelper helper) {
        GameTestChecks.movingLightsKeepToTheLimit(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void boltFliesToItsTarget(GameTestHelper helper) {
        GameTestChecks.boltFliesToItsTarget(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightSpellsHaveTheirOwnColours(GameTestHelper helper) {
        GameTestChecks.lightSpellsHaveTheirOwnColours(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void colouredLightStaysOffWithOtherRenderers(GameTestHelper helper) {
        GameTestChecks.colouredLightStaysOffWithOtherRenderers(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lightAtlasKeepsEachFieldInItsSlot(GameTestHelper helper) {
        GameTestChecks.lightAtlasKeepsEachFieldInItsSlot(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandTintWeighsTheLights(GameTestHelper helper) {
        GameTestChecks.wandTintWeighsTheLights(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandTintFollowsAMover(GameTestHelper helper) {
        GameTestChecks.wandTintFollowsAMover(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void stoppedLightLosesItsTint(GameTestHelper helper) {
        GameTestChecks.stoppedLightLosesItsTint(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void onlySmoothLumosFlickers(GameTestHelper helper) {
        GameTestChecks.onlySmoothLumosFlickers(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void newSpellBooksCanBeCrafted(GameTestHelper helper) {
        GameTestChecks.newSpellBooksCanBeCrafted(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void everySpellHasAMark(GameTestHelper helper) {
        GameTestChecks.everySpellHasAMark(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void spellBooksHaveTheirOwnTextures(GameTestHelper helper) {
        GameTestChecks.spellBooksHaveTheirOwnTextures(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void karmaLineStartsWithItsIcon(GameTestHelper helper) {
        GameTestChecks.karmaLineStartsWithItsIcon(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void packetsAreRegistered(GameTestHelper helper) {
        GameTestChecks.packetsAreRegistered(helper, packet -> PayloadTypeRegistryImpl.PLAY_S2C.get(packet.type()) != null);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosIsSentToEveryone(GameTestHelper helper) {
        GameTestChecks.lumosIsSentToEveryone(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosIsSentToAJoiner(GameTestHelper helper) {
        GameTestChecks.lumosIsSentToAJoiner(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void savedLumosComesBackOnJoin(GameTestHelper helper) {
        GameTestChecks.savedLumosComesBackOnJoin(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosEndsAtDeath(GameTestHelper helper) {
        GameTestChecks.lumosEndsAtDeath(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosEndsAtLogout(GameTestHelper helper) {
        GameTestChecks.lumosEndsAtLogout(helper);
    }

    @GameTest(template = EMPTY)
    public void lumosSurvivesADimensionChange(GameTestHelper helper) {
        GameTestChecks.lumosSurvivesADimensionChange(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void lumosPacketKeepsItsList(GameTestHelper helper) {
        GameTestChecks.lumosPacketKeepsItsList(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandTipSitsAtTheHand(GameTestHelper helper) {
        GameTestChecks.wandTipSitsAtTheHand(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void wandLightSettingIsKept(GameTestHelper helper) {
        GameTestChecks.wandLightSettingIsKept(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void unloadingALevelKeepsLumos(GameTestHelper helper) {
        GameTestChecks.unloadingALevelKeepsLumos(helper, player(helper),
                () -> ServerWorldEvents.UNLOAD.invoker().onWorldUnload(helper.getLevel().getServer(), helper.getLevel()));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void stoppingTheServerTurnsLumosOff(GameTestHelper helper) {
        GameTestChecks.stoppingTheServerTurnsLumosOff(helper, player(helper),
                () -> ServerLifecycleEvents.SERVER_STOPPED.invoker().onServerStopped(helper.getLevel().getServer()));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void villagePubPools(GameTestHelper helper) {
        GameTestChecks.villagePubPools(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "village", timeoutTicks = 400)
    public void pubEndsAStreet(GameTestHelper helper) {
        GameTestChecks.pubEndsAStreet(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "village", timeoutTicks = 400)
    public void villagesGetAtMostOnePub(GameTestHelper helper) {
        GameTestChecks.villagesGetAtMostOnePub(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void pubTemplate(GameTestHelper helper) {
        GameTestChecks.pubTemplate(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public void tomReturnsAfterDeath(GameTestHelper helper) {
        GameTestChecks.tomComesBackAfterDying(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public void tomReturnsAfterKillCommand(GameTestHelper helper) {
        GameTestChecks.tomComesBackAfterKillCommand(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public void tomReturnsAfterBeingDiscarded(GameTestHelper helper) {
        GameTestChecks.tomComesBackAfterRemoval(helper);
    }

    @GameTest(template = EMPTY)
    public void tomReturnsAreSaved(GameTestHelper helper) {
        GameTestChecks.tomReturnsAreSaved(helper);
    }

    @GameTest(template = EMPTY)
    public void neverTwoToms(GameTestHelper helper) {
        GameTestChecks.neverTwoToms(helper);
    }

    @GameTest(template = EMPTY)
    public void tomWaitsForHisChunk(GameTestHelper helper) {
        GameTestChecks.tomWaitsForHisChunk(helper);
    }

    @GameTest(template = EMPTY)
    public void tomGivesHints(GameTestHelper helper) {
        GameTestChecks.tomGivesHints(helper);
    }

    @GameTest(template = EMPTY)
    public void tomStaysPut(GameTestHelper helper) {
        GameTestChecks.tomStaysPut(helper, player(helper));
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public void archOpensFromTheRightBrickAndClosesAgain(GameTestHelper helper) {
        GameTestChecks.archOpensFromTheRightBrickAndClosesAgain(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public void archStaysOpenLongerWhenTappedAgain(GameTestHelper helper) {
        GameTestChecks.archStaysOpenLongerWhenTappedAgain(helper);
    }

    @GameTest(template = EMPTY)
    public void onlyTheRightBrickWithAWandOpensTheArch(GameTestHelper helper) {
        GameTestChecks.onlyTheRightBrickWithAWandOpensTheArch(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void openArchIsSaved(GameTestHelper helper) {
        GameTestChecks.openArchIsSaved(helper);
    }

    @GameTest(template = EMPTY)
    public void archWaitsForAPlayerInside(GameTestHelper helper) {
        GameTestChecks.archWaitsForAPlayerInside(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void onlyPlayersPassAnOpenArch(GameTestHelper helper) {
        GameTestChecks.onlyPlayersPassAnOpenArch(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void archLeadsToDiagonAlleyAndBackInEveryRotation(GameTestHelper helper) {
        GameTestChecks.archLeadsToDiagonAlleyAndBackInEveryRotation(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void brokenArchDoesNotWork(GameTestHelper helper) {
        GameTestChecks.brokenArchDoesNotWork(helper);
    }

    @GameTest(template = EMPTY)
    public void pubArchTurnsWithThePub(GameTestHelper helper) {
        GameTestChecks.pubArchTurnsWithThePub(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void archHasAModelForEveryState(GameTestHelper helper) {
        GameTestChecks.archHasAModelForEveryState(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void shopBlocksHaveAModelForEveryState(GameTestHelper helper) {
        GameTestChecks.shopBlocksHaveAModelForEveryState(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public void tomOpensTheWallWithoutAWand(GameTestHelper helper) {
        GameTestChecks.tomOpensTheWallWithoutAWand(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public void tomOpensTheWallWhenHeCannotGetThere(GameTestHelper helper) {
        GameTestChecks.tomOpensTheWallWhenHeCannotGetThere(helper);
    }

    @GameTest(template = EMPTY)
    public void tomStaysOnHisFloor(GameTestHelper helper) {
        GameTestChecks.tomStaysOnHisFloor(helper);
    }

    @GameTest(template = EMPTY)
    public void advancementsHaveTextAndIcons(GameTestHelper helper) {
        GameTestChecks.advancementsHaveTextAndIcons(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void advancementsComeFromTheSpellThatWorked(GameTestHelper helper) {
        GameTestChecks.advancementsComeFromTheSpellThatWorked(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void failedSpellsEarnNothing(GameTestHelper helper) {
        GameTestChecks.failedSpellsEarnNothing(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void advancementsForLearningSpells(GameTestHelper helper) {
        GameTestChecks.advancementsForLearningSpells(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void savedSpellsCountWhenJoining(GameTestHelper helper) {
        GameTestChecks.savedSpellsCountWhenJoining(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void winningADuelIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.winningADuelIsAnAdvancement(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void advancementsForTheHandbookAndWands(GameTestHelper helper) {
        GameTestChecks.advancementsForTheHandbookAndWands(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void shoppingIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.shoppingIsAnAdvancement(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public void theLeakyCauldronIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.theLeakyCauldronIsAnAdvancement(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public void tomAndTheWallAreAdvancements(GameTestHelper helper) {
        GameTestChecks.tomAndTheWallAreAdvancements(helper);
    }

    @GameTest(template = EMPTY)
    public void arrivingInDiagonAlleyIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.arrivingInDiagonAlleyIsAnAdvancement(helper);
        helper.succeed();
    }

    private static ServerPlayer player(GameTestHelper helper) {
        return FakePlayer.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "wizard"));
    }

    @GameTest(template = EMPTY)
    public void shopkeeperRestocksTwiceADay(GameTestHelper helper) {
        GameTestChecks.shopkeeperRestocksTwiceADay(helper);
    }

    @GameTest(template = EMPTY)
    public void shopGoodsNeverPayForThemselves(GameTestHelper helper) {
        GameTestChecks.shopGoodsNeverPayForThemselves(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyKeepers", timeoutTicks = 600)
    public void diagonAlleyHasAShopkeeperBehindEveryCounter(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasAShopkeeperBehindEveryCounter(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyKeeperReload", timeoutTicks = 1200)
    public void diagonAlleyKeepsItsShopkeepersThroughAReload(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsShopkeepersThroughAReload(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyLostKeeper", timeoutTicks = 800)
    public void diagonAlleyBringsBackALostShopkeeper(GameTestHelper helper) {
        GameTestChecks.diagonAlleyBringsBackALostShopkeeper(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyKeeperTrade", timeoutTicks = 600)
    public void diagonAlleyKeepsItsPeopleSafeAndTrading(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsPeopleSafeAndTrading(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyShoppers", timeoutTicks = 2400)
    public void diagonAlleyFillsWithShoppers(GameTestHelper helper) {
        GameTestChecks.diagonAlleyFillsWithShoppers(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyDoors", timeoutTicks = 4000)
    public void shopperWalksFromDoorToDoor(GameTestHelper helper) {
        GameTestChecks.shopperWalksFromDoorToDoor(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyPaths", timeoutTicks = 600)
    public void diagonAlleyCanBeWalkedByItsPeople(GameTestHelper helper) {
        GameTestChecks.diagonAlleyCanBeWalkedByItsPeople(helper);
    }

    @GameTest(template = EMPTY, batch = "alleySpeed", timeoutTicks = 2000)
    public void diagonAlleyPeopleAreCheapToRun(GameTestHelper helper) {
        GameTestChecks.diagonAlleyPeopleAreCheapToRun(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyReplacedKeepers", timeoutTicks = 800)
    public void diagonAlleyGivesAReplacedStreetShopkeepers(GameTestHelper helper) {
        GameTestChecks.diagonAlleyGivesAReplacedStreetShopkeepers(helper);
    }

    @GameTest(template = EMPTY, batch = "alleySpells", timeoutTicks = 600)
    public void diagonAlleyKeepsItsPeopleFromSpells(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsPeopleFromSpells(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyStrayKeeper", timeoutTicks = 600)
    public void diagonAlleyGivesAStrayKeeperItsShopBack(GameTestHelper helper) {
        GameTestChecks.diagonAlleyGivesAStrayKeeperItsShopBack(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyShutDoors", timeoutTicks = 600)
    public void diagonAlleyShutsItsDoorsForAVisit(GameTestHelper helper) {
        GameTestChecks.diagonAlleyShutsItsDoorsForAVisit(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyArrival", timeoutTicks = 600)
    public void diagonAlleyIsAlreadyBusyWhenSomeoneArrives(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsAlreadyBusyWhenSomeoneArrives(helper);
    }

    @GameTest(template = EMPTY, batch = "alleySharedDoor", timeoutTicks = 800)
    public void shoppersShareADoor(GameTestHelper helper) {
        GameTestChecks.shoppersShareADoor(helper);
    }

    @GameTest(template = EMPTY)
    public void shopkeeperTakesItsGoodsFromTheTable(GameTestHelper helper) {
        GameTestChecks.shopkeeperTakesItsGoodsFromTheTable(helper);
    }
}

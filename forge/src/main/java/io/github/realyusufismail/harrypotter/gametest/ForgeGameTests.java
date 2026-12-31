package io.github.realyusufismail.harrypotter.gametest;

import net.minecraft.core.RegistryAccess;
import io.github.realyusufismail.yusufcore.network.ForgeNetworking;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.common.MinecraftForge;
import com.mojang.authlib.GameProfile;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.UUID;
import net.minecraftforge.network.ForgePayload;

@GameTestHolder(HarryPotterMod.MODID)
public class ForgeGameTests {
    private static final String EMPTY = "harrypottermod:empty";
    private static final GameTestChecks.TestClient SCREEN = new GameTestChecks.TestClient() {
        @Override
        public void installPackets(ServerPlayer player) {
            FriendlyByteBuf names = new FriendlyByteBuf(Unpooled.buffer());
            for (ResourceLocation id : GameTestChecks.packetIds()) {
                for (ResourceLocation name : List.of(id, ForgeNetworking.channelName(id))) {
                    names.writeBytes(name.toString().getBytes(StandardCharsets.UTF_8));
                    names.writeByte(0);
                }
            }
            player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(
                    ForgePayload.create(ResourceLocation.withDefaultNamespace("register"), names)));
        }

        @Override
        public CustomPacketPayload read(CustomPacketPayload wire, RegistryAccess access) {
            ForgePayload forge = (ForgePayload) wire;
            return (CustomPacketPayload) GameTestChecks.packet(forge.id()).codec()
                    .decode(new RegistryFriendlyByteBuf(forge.data(), access));
        }

        @Override
        public void send(ServerPlayer player, CustomPacketPayload payload) {
            RegistryFriendlyByteBuf data = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
            GameTestChecks.packet(payload.type().id()).codec().encode(data, payload);
            player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(
                    ForgePayload.create(payload.type().id(), data)));
        }
    };

    @BeforeBatch(batch = HarryPotterMod.MODID)
    public static void keepSpawnLoaded(ServerLevel level) {
        GameTestChecks.keepSpawnLoaded(level);
    }

    @GameTest(template = EMPTY)
    public static void registeredContent(GameTestHelper helper) {
        GameTestChecks.registeredContent(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void knownSpellCostsMana(GameTestHelper helper) {
        GameTestChecks.knownSpellCostsMana(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void unknownSpellDoesNotCast(GameTestHelper helper) {
        GameTestChecks.unknownSpellDoesNotCast(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void playerDataSurvivesSaveAndLoad(GameTestHelper helper) {
        GameTestChecks.playerDataSurvivesSaveAndLoad(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void legacyNeoForgeDataLoads(GameTestHelper helper) {
        GameTestChecks.legacyNeoForgeDataLoads(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oldSaveConverts(GameTestHelper helper) {
        GameTestChecks.oldSaveConverts(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void newPlayersOldSaveConverts(GameTestHelper helper) {
        GameTestChecks.newPlayersOldSaveConverts(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void convertedSaveSurvivesDeathAndTheEnd(GameTestHelper helper) {
        GameTestChecks.convertedSaveSurvivesDeathAndTheEnd(helper, player(helper), player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void newDataBeatsAnOldSave(GameTestHelper helper) {
        GameTestChecks.newDataBeatsAnOldSave(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brokenOldSaveIsKept(GameTestHelper helper) {
        GameTestChecks.brokenOldSaveIsKept(helper, player(helper), player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oneBadValueKeepsTheRest(GameTestHelper helper) {
        GameTestChecks.oneBadValueKeepsTheRest(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void droppedFieldsAreLogged(GameTestHelper helper) {
        GameTestChecks.droppedFieldsAreLogged(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void ignoredOldTagIsWarnedAbout(GameTestHelper helper) {
        GameTestChecks.ignoredOldTagIsWarnedAbout(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oldStarterKitFlagsStayApart(GameTestHelper helper) {
        GameTestChecks.oldStarterKitFlagsStayApart(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void convertedPlayerGetsNoSecondKit(GameTestHelper helper) {
        GameTestChecks.convertedPlayerGetsNoSecondKit(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void newPlayerStartsWithDefaults(GameTestHelper helper) {
        GameTestChecks.newPlayerStartsWithDefaults(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void playerDataStaysInItsLimits(GameTestHelper helper) {
        GameTestChecks.playerDataStaysInItsLimits(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void onlyChangedManaIsSent(GameTestHelper helper) {
        GameTestChecks.onlyChangedManaIsSent(helper, SCREEN);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void playerDataAfterDeath(GameTestHelper helper) {
        GameTestChecks.playerDataAfterDeath(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void playerDataKeptWithoutDeath(GameTestHelper helper) {
        GameTestChecks.playerDataKeptWithoutDeath(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void selectSpellPacketChecksTheId(GameTestHelper helper) {
        GameTestChecks.selectSpellPacketChecksTheId(helper, SCREEN);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void loginGivesStarterKitOnce(GameTestHelper helper) {
        GameTestChecks.loginGivesStarterKitOnce(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandmakerTrades(GameTestHelper helper) {
        GameTestChecks.wandmakerTrades(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandmakerDoesNotSellTheElderWand(GameTestHelper helper) {
        GameTestChecks.wandmakerDoesNotSellTheElderWand(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oldWandmakerStopsSellingTheElderWand(GameTestHelper helper) {
        GameTestChecks.oldWandmakerStopsSellingTheElderWand(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandCoresAreRealCores(GameTestHelper helper) {
        GameTestChecks.wandCoresAreRealCores(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellsHaveLangKeys(GameTestHelper helper) {
        GameTestChecks.spellsHaveLangKeys(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void commandsRegistered(GameTestHelper helper) {
        GameTestChecks.commandsRegistered(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void villageTagLoads(GameTestHelper helper) {
        GameTestChecks.villageTagLoads(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellCommandNeedsOperator(GameTestHelper helper) {
        GameTestChecks.spellCommandNeedsOperator(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void clearedSpellsStayCleared(GameTestHelper helper) {
        GameTestChecks.clearedSpellsStayCleared(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandmakerTalksToEachPlayer(GameTestHelper helper) {
        GameTestChecks.wandmakerTalksToEachPlayer(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everySpellCostsItsMana(GameTestHelper helper) {
        GameTestChecks.everySpellCostsItsMana(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void failedCastCostsNothing(GameTestHelper helper) {
        GameTestChecks.failedCastCostsNothing(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellsHaveTheirOwnCooldown(GameTestHelper helper) {
        GameTestChecks.spellsHaveTheirOwnCooldown(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wallsBlockSpells(GameTestHelper helper) {
        GameTestChecks.wallsBlockSpells(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandPowerChangesSpells(GameTestHelper helper) {
        GameTestChecks.wandPowerChangesSpells(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void screenDataFollowsTheServer(GameTestHelper helper) {
        GameTestChecks.screenDataFollowsTheServer(helper, SCREEN);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void screenDataFollowsARespawn(GameTestHelper helper) {
        GameTestChecks.screenDataFollowsARespawn(helper, SCREEN);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void unsentScreenDataIsRetried(GameTestHelper helper) {
        GameTestChecks.unsentScreenDataIsRetried(helper, SCREEN);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void playerTickReachesTheMod(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        GameTestChecks.playerTickReachesTheMod(helper, player, player::doTick);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void beatingTheOpponentEndsTheDuel(GameTestHelper helper) {
        GameTestChecks.beatingTheOpponentEndsTheDuel(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void leavingEndsTheDuel(GameTestHelper helper) {
        GameTestChecks.leavingEndsTheDuel(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void duelSurvivesLeavingTheEnd(GameTestHelper helper) {
        GameTestChecks.duelSurvivesLeavingTheEnd(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellsAndMagicKillsCount(GameTestHelper helper) {
        GameTestChecks.spellsAndMagicKillsCount(helper, player(helper), player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void killingCurseIsARealDeath(GameTestHelper helper) {
        GameTestChecks.killingCurseIsARealDeath(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyStaysInItsChunk(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStaysInItsChunk(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void deadPlayersCannotStartADuel(GameTestHelper helper) {
        GameTestChecks.deadPlayersCannotStartADuel(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lastingSpellDamageCounts(GameTestHelper helper) {
        GameTestChecks.lastingSpellDamageCounts(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void otherDeathsAreNotMagicKills(GameTestHelper helper) {
        GameTestChecks.otherDeathsAreNotMagicKills(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void killingCurseSparesArmourStands(GameTestHelper helper) {
        GameTestChecks.killingCurseSparesArmourStands(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void dragonCountsAsAMagicKill(GameTestHelper helper) {
        GameTestChecks.dragonCountsAsAMagicKill(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void villagerBecomesWandmaker(GameTestHelper helper) {
        GameTestChecks.villagerBecomesWandmaker(helper);
    }

    @GameTest(template = EMPTY)
    public static void petrifiedTargetIsNotGivenJumpBoost(GameTestHelper helper) {
        GameTestChecks.petrifiedTargetIsNotGivenJumpBoost(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void levitatedItemComesDown(GameTestHelper helper) {
        GameTestChecks.levitatedItemComesDown(helper, player(helper));
    }

    @GameTest(template = EMPTY)
    public static void expelliarmusEmptiesTheMainHand(GameTestHelper helper) {
        GameTestChecks.expelliarmusEmptiesTheMainHand(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyIsBuiltOnce(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsBuiltOnce(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyMatchesItsStreetFile(GameTestHelper helper) {
        GameTestChecks.diagonAlleyMatchesItsStreetFile(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyNamesItsShops(GameTestHelper helper) {
        GameTestChecks.diagonAlleyNamesItsShops(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyReplacesTheOldStreet(GameTestHelper helper) {
        GameTestChecks.diagonAlleyReplacesTheOldStreet(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyMovesAPlayerWhoLoggedOutInTheOldStreet(GameTestHelper helper) {
        GameTestChecks.diagonAlleyMovesAPlayerWhoLoggedOutInTheOldStreet(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "alleyStays", timeoutTicks = 1200)
    public static void diagonAlleyStaysAsBuilt(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStaysAsBuilt(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyKeepsItsStreetWhenAReloadBreaksIt(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsStreetWhenAReloadBreaksIt(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyUnload", timeoutTicks = 1200)
    public static void diagonAlleyFindsMrOllivanderInAnUnloadedChunk(GameTestHelper helper) {
        GameTestChecks.diagonAlleyFindsMrOllivanderInAnUnloadedChunk(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyIsBuiltAgainAfterAHalfBuild(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsBuiltAgainAfterAHalfBuild(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyHasAnArchWallAndClosedEdges(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasAnArchWallAndClosedEdges(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyMarkAndWayBackAreSaved(GameTestHelper helper) {
        GameTestChecks.diagonAlleyMarkAndWayBackAreSaved(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyTakesYouBackWhereYouWere(GameTestHelper helper) {
        GameTestChecks.diagonAlleyTakesYouBackWhereYouWere(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyTakesYouNearbyWhenYourSpotIsTaken(GameTestHelper helper) {
        GameTestChecks.diagonAlleyTakesYouNearbyWhenYourSpotIsTaken(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyTakesYouHomeWhenTheWayBackIsGone(GameTestHelper helper) {
        GameTestChecks.diagonAlleyTakesYouHomeWhenTheWayBackIsGone(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyPutsYouBackIfYouFall(GameTestHelper helper) {
        GameTestChecks.diagonAlleyPutsYouBackIfYouFall(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyHasNoBedsRaidsWeatherOrSpawns(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasNoBedsRaidsWeatherOrSpawns(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyIsInOldWorldsWithoutAWarning(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsInOldWorldsWithoutAWarning(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void newPlainsGetNoDiagonAlley(GameTestHelper helper) {
        GameTestChecks.newPlainsGetNoDiagonAlley(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oldDiagonAlleyStreetsStillLoad(GameTestHelper helper) {
        GameTestChecks.oldDiagonAlleyStreetsStillLoad(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyHasItsOwnBorder(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasItsOwnBorder(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyKeepsWizardData(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsWizardData(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void tomIsAtHisBarAfterAReload(GameTestHelper helper) {
        GameTestChecks.tomIsAtHisBarAfterAReload(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyKeepsMrOllivanderInHisShop(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsMrOllivanderInHisShop(helper);
    }

    @GameTest(template = EMPTY)
    public static void wandmakersHaveClothes(GameTestHelper helper) {
        GameTestChecks.wandmakersHaveClothes(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyIsSavedBeforeItIsMarked(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsSavedBeforeItIsMarked(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyStopsPlayersChangingBlocks(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStopsPlayersChangingBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyStopsTheWorldChangingBlocks(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStopsTheWorldChangingBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyKeepsThingsInPlace(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsThingsInPlace(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyStopsSpellsThatChangeBlocks(GameTestHelper helper) {
        GameTestChecks.diagonAlleyStopsSpellsThatChangeBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyKeepsMrOllivander(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsMrOllivander(helper);
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyGetsYouOutWhenTheFloorIsGone(GameTestHelper helper) {
        GameTestChecks.diagonAlleyGetsYouOutWhenTheFloorIsGone(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void diagonAlleyCommandTakesYouThere(GameTestHelper helper) {
        GameTestChecks.diagonAlleyCommandTakesYouThere(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookCoversContent(GameTestHelper helper) {
        GameTestChecks.handbookCoversContent(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookKeysAreTranslated(GameTestHelper helper) {
        GameTestChecks.handbookKeysAreTranslated(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookBlocksFitThreeLines(GameTestHelper helper) {
        GameTestChecks.handbookBlocksFitThreeLines(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookNextStepsFollowTheAdvancements(GameTestHelper helper) {
        GameTestChecks.handbookNextStepsFollowTheAdvancements(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookDoesNotSellTheElderWand(GameTestHelper helper) {
        GameTestChecks.handbookDoesNotSellTheElderWand(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookRecipesMatchTheRecipes(GameTestHelper helper) {
        GameTestChecks.handbookRecipesMatchTheRecipes(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void handbookCommandChecksThePage(GameTestHelper helper) {
        GameTestChecks.handbookCommandChecksThePage(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandWindowSettingKeepsTheLightSetting(GameTestHelper helper) {
        GameTestChecks.wandWindowSettingKeepsTheLightSetting(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void manaBarKeepsItsSizeAndPlace(GameTestHelper helper) {
        GameTestChecks.manaBarKeepsItsSizeAndPlace(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandHintShowsTheRightRows(GameTestHelper helper) {
        GameTestChecks.wandHintShowsTheRightRows(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellBooksShowTheSpellName(GameTestHelper helper) {
        GameTestChecks.spellBooksShowTheSpellName(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosSolemBurnsUndeadInSight(GameTestHelper helper) {
        GameTestChecks.lumosSolemBurnsUndeadInSight(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosMaximaHangsInTheAirAndGoesOut(GameTestHelper helper) {
        GameTestChecks.lumosMaximaHangsInTheAirAndGoesOut(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellBoltIsSentToWatchers(GameTestHelper helper) {
        GameTestChecks.spellBoltIsSentToWatchers(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void castsFlashAtTheWand(GameTestHelper helper) {
        GameTestChecks.castsFlashAtTheWand(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellEffectsIgnoreWhatTheyCannotDraw(GameTestHelper helper) {
        GameTestChecks.spellEffectsIgnoreWhatTheyCannotDraw(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everyWorkingCastSendsOnePacket(GameTestHelper helper) {
        GameTestChecks.everyWorkingCastSendsOnePacket(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void booksAndPotionsSendASwirl(GameTestHelper helper) {
        GameTestChecks.booksAndPotionsSendASwirl(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void boltsStopWhereTheSpellDid(GameTestHelper helper) {
        GameTestChecks.boltsStopWhereTheSpellDid(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void killingCurseImpactIsSent(GameTestHelper helper) {
        GameTestChecks.killingCurseImpactIsSent(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everySpellHasALook(GameTestHelper helper) {
        GameTestChecks.everySpellHasALook(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everyParticleHasItsSprites(GameTestHelper helper) {
        GameTestChecks.everyParticleHasItsSprites(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellsHideTheirSwirls(GameTestHelper helper) {
        GameTestChecks.spellsHideTheirSwirls(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellEffectPacketTurnsAwayNonsense(GameTestHelper helper) {
        GameTestChecks.spellEffectPacketTurnsAwayNonsense(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lightSpellsHaveTheirOwnColours(GameTestHelper helper) {
        GameTestChecks.lightSpellsHaveTheirOwnColours(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellLightsKeepTheirNumbers(GameTestHelper helper) {
        GameTestChecks.spellLightsKeepTheirNumbers(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void newSpellBooksCanBeCrafted(GameTestHelper helper) {
        GameTestChecks.newSpellBooksCanBeCrafted(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void everySpellHasAMark(GameTestHelper helper) {
        GameTestChecks.everySpellHasAMark(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void spellBooksHaveTheirOwnTextures(GameTestHelper helper) {
        GameTestChecks.spellBooksHaveTheirOwnTextures(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void karmaLineStartsWithItsIcon(GameTestHelper helper) {
        GameTestChecks.karmaLineStartsWithItsIcon(helper, player(helper));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void packetsAreRegistered(GameTestHelper helper) {
        GameTestChecks.packetsAreRegistered(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void packetsReachAModdedClient(GameTestHelper helper) {
        GameTestChecks.packetsReachAModdedClient(helper, SCREEN);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void clientPacketsReachTheirHandlers(GameTestHelper helper) {
        GameTestChecks.clientPacketsReachTheirHandlers(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosIsSentToEveryone(GameTestHelper helper) {
        GameTestChecks.lumosIsSentToEveryone(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosIsSentToAJoiner(GameTestHelper helper) {
        GameTestChecks.lumosIsSentToAJoiner(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void savedLumosComesBackOnJoin(GameTestHelper helper) {
        GameTestChecks.savedLumosComesBackOnJoin(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosEndsAtDeath(GameTestHelper helper) {
        GameTestChecks.lumosEndsAtDeath(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosEndsAtLogout(GameTestHelper helper) {
        GameTestChecks.lumosEndsAtLogout(helper);
    }

    @GameTest(template = EMPTY)
    public static void lumosSurvivesADimensionChange(GameTestHelper helper) {
        GameTestChecks.lumosSurvivesADimensionChange(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lumosPacketKeepsItsList(GameTestHelper helper) {
        GameTestChecks.lumosPacketKeepsItsList(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wandTipSitsAtTheHand(GameTestHelper helper) {
        GameTestChecks.wandTipSitsAtTheHand(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void oldWandLightSettingIsRead(GameTestHelper helper) {
        GameTestChecks.oldWandLightSettingIsRead(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void unloadingALevelKeepsLumos(GameTestHelper helper) {
        GameTestChecks.unloadingALevelKeepsLumos(helper, player(helper),
                () -> MinecraftForge.EVENT_BUS.post(new LevelEvent.Unload(helper.getLevel())));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void stoppingTheServerTurnsLumosOff(GameTestHelper helper) {
        GameTestChecks.stoppingTheServerTurnsLumosOff(helper, player(helper),
                () -> MinecraftForge.EVENT_BUS.post(new ServerStoppedEvent(helper.getLevel().getServer())));
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void villagePubPools(GameTestHelper helper) {
        GameTestChecks.villagePubPools(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "village", timeoutTicks = 400)
    public static void pubEndsAStreet(GameTestHelper helper) {
        GameTestChecks.pubEndsAStreet(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "village", timeoutTicks = 400)
    public static void villagesGetAtMostOnePub(GameTestHelper helper) {
        GameTestChecks.villagesGetAtMostOnePub(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void pubTemplate(GameTestHelper helper) {
        GameTestChecks.pubTemplate(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void tomReturnsAfterDeath(GameTestHelper helper) {
        GameTestChecks.tomComesBackAfterDying(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void tomReturnsAfterKillCommand(GameTestHelper helper) {
        GameTestChecks.tomComesBackAfterKillCommand(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void tomReturnsAfterBeingDiscarded(GameTestHelper helper) {
        GameTestChecks.tomComesBackAfterRemoval(helper);
    }

    @GameTest(template = EMPTY)
    public static void tomReturnsAreSaved(GameTestHelper helper) {
        GameTestChecks.tomReturnsAreSaved(helper);
    }

    @GameTest(template = EMPTY)
    public static void neverTwoToms(GameTestHelper helper) {
        GameTestChecks.neverTwoToms(helper);
    }

    @GameTest(template = EMPTY)
    public static void tomWaitsForHisChunk(GameTestHelper helper) {
        GameTestChecks.tomWaitsForHisChunk(helper);
    }

    @GameTest(template = EMPTY)
    public static void tomGivesHints(GameTestHelper helper) {
        GameTestChecks.tomGivesHints(helper);
    }

    @GameTest(template = EMPTY)
    public static void tomStaysPut(GameTestHelper helper) {
        GameTestChecks.tomStaysPut(helper, player(helper));
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void archOpensFromTheRightBrickAndClosesAgain(GameTestHelper helper) {
        GameTestChecks.archOpensFromTheRightBrickAndClosesAgain(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void archStaysOpenLongerWhenTappedAgain(GameTestHelper helper) {
        GameTestChecks.archStaysOpenLongerWhenTappedAgain(helper);
    }

    @GameTest(template = EMPTY)
    public static void onlyTheRightBrickWithAWandOpensTheArch(GameTestHelper helper) {
        GameTestChecks.onlyTheRightBrickWithAWandOpensTheArch(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void openArchIsSaved(GameTestHelper helper) {
        GameTestChecks.openArchIsSaved(helper);
    }

    @GameTest(template = EMPTY)
    public static void archWaitsForAPlayerInside(GameTestHelper helper) {
        GameTestChecks.archWaitsForAPlayerInside(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void onlyPlayersPassAnOpenArch(GameTestHelper helper) {
        GameTestChecks.onlyPlayersPassAnOpenArch(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void archLeadsToDiagonAlleyAndBackInEveryRotation(GameTestHelper helper) {
        GameTestChecks.archLeadsToDiagonAlleyAndBackInEveryRotation(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brokenArchDoesNotWork(GameTestHelper helper) {
        GameTestChecks.brokenArchDoesNotWork(helper);
    }

    @GameTest(template = EMPTY)
    public static void pubArchTurnsWithThePub(GameTestHelper helper) {
        GameTestChecks.pubArchTurnsWithThePub(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void archHasAModelForEveryState(GameTestHelper helper) {
        GameTestChecks.archHasAModelForEveryState(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void shopBlocksHaveAModelForEveryState(GameTestHelper helper) {
        GameTestChecks.shopBlocksHaveAModelForEveryState(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void tomOpensTheWallWithoutAWand(GameTestHelper helper) {
        GameTestChecks.tomOpensTheWallWithoutAWand(helper);
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void tomOpensTheWallWhenHeCannotGetThere(GameTestHelper helper) {
        GameTestChecks.tomOpensTheWallWhenHeCannotGetThere(helper);
    }

    @GameTest(template = EMPTY)
    public static void tomStaysOnHisFloor(GameTestHelper helper) {
        GameTestChecks.tomStaysOnHisFloor(helper);
    }

    @GameTest(template = EMPTY)
    public static void advancementsHaveTextAndIcons(GameTestHelper helper) {
        GameTestChecks.advancementsHaveTextAndIcons(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void advancementsComeFromTheSpellThatWorked(GameTestHelper helper) {
        GameTestChecks.advancementsComeFromTheSpellThatWorked(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void failedSpellsEarnNothing(GameTestHelper helper) {
        GameTestChecks.failedSpellsEarnNothing(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void advancementsForLearningSpells(GameTestHelper helper) {
        GameTestChecks.advancementsForLearningSpells(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void savedSpellsCountWhenJoining(GameTestHelper helper) {
        GameTestChecks.savedSpellsCountWhenJoining(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void winningADuelIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.winningADuelIsAnAdvancement(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void advancementsForTheHandbookAndWands(GameTestHelper helper) {
        GameTestChecks.advancementsForTheHandbookAndWands(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void shoppingIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.shoppingIsAnAdvancement(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void theLeakyCauldronIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.theLeakyCauldronIsAnAdvancement(helper);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void tomAndTheWallAreAdvancements(GameTestHelper helper) {
        GameTestChecks.tomAndTheWallAreAdvancements(helper);
    }

    @GameTest(template = EMPTY)
    public static void arrivingInDiagonAlleyIsAnAdvancement(GameTestHelper helper) {
        GameTestChecks.arrivingInDiagonAlleyIsAnAdvancement(helper);
        helper.succeed();
    }

    private static ServerPlayer player(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "wizard");
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(server, connection, player, CommonListenerCookie.createInitial(profile, false));
        return player;
    }

    @GameTest(template = EMPTY)
    public static void shopkeeperRestocksTwiceADay(GameTestHelper helper) {
        GameTestChecks.shopkeeperRestocksTwiceADay(helper);
    }

    @GameTest(template = EMPTY)
    public static void shopGoodsNeverPayForThemselves(GameTestHelper helper) {
        GameTestChecks.shopGoodsNeverPayForThemselves(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyKeepers", timeoutTicks = 600)
    public static void diagonAlleyHasAShopkeeperBehindEveryCounter(GameTestHelper helper) {
        GameTestChecks.diagonAlleyHasAShopkeeperBehindEveryCounter(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyKeeperReload", timeoutTicks = 1200)
    public static void diagonAlleyKeepsItsShopkeepersThroughAReload(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsShopkeepersThroughAReload(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyLostKeeper", timeoutTicks = 800)
    public static void diagonAlleyBringsBackALostShopkeeper(GameTestHelper helper) {
        GameTestChecks.diagonAlleyBringsBackALostShopkeeper(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyKeeperTrade", timeoutTicks = 600)
    public static void diagonAlleyKeepsItsPeopleSafeAndTrading(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsPeopleSafeAndTrading(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyShoppers", timeoutTicks = 2400)
    public static void diagonAlleyFillsWithShoppers(GameTestHelper helper) {
        GameTestChecks.diagonAlleyFillsWithShoppers(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyDoors", timeoutTicks = 4000)
    public static void shopperWalksFromDoorToDoor(GameTestHelper helper) {
        GameTestChecks.shopperWalksFromDoorToDoor(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyPaths", timeoutTicks = 600)
    public static void diagonAlleyCanBeWalkedByItsPeople(GameTestHelper helper) {
        GameTestChecks.diagonAlleyCanBeWalkedByItsPeople(helper);
    }

    @GameTest(template = EMPTY, batch = "alleySpeed", timeoutTicks = 2000)
    public static void diagonAlleyPeopleAreCheapToRun(GameTestHelper helper) {
        GameTestChecks.diagonAlleyPeopleAreCheapToRun(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyReplacedKeepers", timeoutTicks = 800)
    public static void diagonAlleyGivesAReplacedStreetShopkeepers(GameTestHelper helper) {
        GameTestChecks.diagonAlleyGivesAReplacedStreetShopkeepers(helper);
    }

    @GameTest(template = EMPTY, batch = "alleySpells", timeoutTicks = 600)
    public static void diagonAlleyKeepsItsPeopleFromSpells(GameTestHelper helper) {
        GameTestChecks.diagonAlleyKeepsItsPeopleFromSpells(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyStrayKeeper", timeoutTicks = 600)
    public static void diagonAlleyGivesAStrayKeeperItsShopBack(GameTestHelper helper) {
        GameTestChecks.diagonAlleyGivesAStrayKeeperItsShopBack(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyShutDoors", timeoutTicks = 600)
    public static void diagonAlleyShutsItsDoorsForAVisit(GameTestHelper helper) {
        GameTestChecks.diagonAlleyShutsItsDoorsForAVisit(helper);
    }

    @GameTest(template = EMPTY, batch = "alleyArrival", timeoutTicks = 600)
    public static void diagonAlleyIsAlreadyBusyWhenSomeoneArrives(GameTestHelper helper) {
        GameTestChecks.diagonAlleyIsAlreadyBusyWhenSomeoneArrives(helper);
    }

    @GameTest(template = EMPTY, batch = "alleySharedDoor", timeoutTicks = 800)
    public static void shoppersShareADoor(GameTestHelper helper) {
        GameTestChecks.shoppersShareADoor(helper);
    }

    @GameTest(template = EMPTY)
    public static void shopkeeperTakesItsGoodsFromTheTable(GameTestHelper helper) {
        GameTestChecks.shopkeeperTakesItsGoodsFromTheTable(helper);
    }
}

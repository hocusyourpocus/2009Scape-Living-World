package local.quests

import local.quests.content.*

/** Every quest in the patch, in no particular order. */
object Catalogue {
    /** Playable since game 12.10. */
    private val first: List<LwQuest> = listOf(
        MountainDaughter,
        SpiritsOfTheElid,
        OlafsQuest,
        DeviousMinds,
        ThroneOfMiscellania,
        ShadesOfMortton,
        HorrorFromTheDeep,
        HauntedMine,
        InSearchOfTheMyreque,
        ElementalWorkshopTwo,
        GardenOfTranquillity,
        DeathToTheDorgeshuun,
        GhostsAhoy,
        MythsOfTheWhiteLands,
        TaiBwoWannaiTrio,
        Wanted,
        BetweenARock,
        TrollRomance,
    )

    /** Added after 12.10. Characters made on 12.10 already have these completed; see [Legacy]. */
    val later: List<LwQuest> = listOf(
        TailOfTwoCats,
        MeetingHistory,
        EadgarsRuse,
        FairytaleOne,
        TheFeud,
        IcthlarinsLittleHelper,
        ShadowOfTheStorm,
    )

    val quests: List<LwQuest> = first + later
}

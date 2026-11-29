package dev.haktryx.aio.skyblock.dungeons

/**
 * Pure dungeon values behind [StarredMobs], kept free of entity types so they can be unit tested.
 * Every format here is the Hypixel one and PROVISIONAL for Fakepixel.
 */
public object StarredMobRules {
    public const val STAR: Char = '✯'
    public const val HEART: Char = '❤'

    private const val WITHERMANCER = "WITHERMANCER"
    private const val DEFAULT_OFFSET = 1

    // A Withermancer's two wither skulls take the ids between it and its tag.
    private const val WITHERMANCER_OFFSET = 3

    /** Profile names of the player-model mini-bosses. */
    public val PLAYER_MOB_NAMES: Set<String> = setOf("Shadow Assassin", "Lost Adventurer", "Diamond Guy", "King Midas")

    /** Dungeon bats (the secret ones) spawn with one of these max-health values. */
    public val DUNGEON_BAT_HEALTH: Set<Float> = setOf(100f, 200f, 400f, 800f)

    /** True for a starred-mob tag such as `✯ Zombie Commander 1.2M❤`. Expects a cleaned name (no `§` codes, trimmed). */
    public fun isStarredTag(name: String): Boolean = name.indexOf(STAR) >= 0 && name.endsWith(HEART)

    /** How many ids before its tag the mob was spawned. */
    public fun ownerOffset(name: String): Int = if (name.uppercase().contains(WITHERMANCER)) WITHERMANCER_OFFSET else DEFAULT_OFFSET
}

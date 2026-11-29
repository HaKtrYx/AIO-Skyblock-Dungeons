package dev.haktryx.aio.skyblock.dungeons

import dev.haktryx.aio.core.entity.NameTagOwner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StarredMobRulesTest {
    @Test
    fun `starred tag needs star and trailing heart`() {
        assertTrue(StarredMobRules.isStarredTag("✯ Zombie Commander 1.2M❤"))
        assertTrue(StarredMobRules.isStarredTag("[Lv5] ✯ Skeleton Master 300k❤"))
        assertFalse(StarredMobRules.isStarredTag("Zombie Commander 1.2M❤"))
        assertFalse(StarredMobRules.isStarredTag("✯ Zombie Commander"))
        assertFalse(StarredMobRules.isStarredTag("✯ ❤ Something after"))
        assertFalse(StarredMobRules.isStarredTag(""))
    }

    @Test
    fun `withermancer offset is three, others one`() {
        assertEquals(3, StarredMobRules.ownerOffset("✯ Withermancer 300k❤"))
        assertEquals(3, StarredMobRules.ownerOffset("✯ WITHERMANCER 300k❤"))
        assertEquals(1, StarredMobRules.ownerOffset("✯ Zombie Commander 1.2M❤"))
        assertEquals(1, StarredMobRules.ownerOffset("✯ Wither Guard 2M❤"))
    }

    @Test
    fun `owner id subtracts offset`() {
        assertEquals(99, NameTagOwner.ownerId(100, 1))
        assertEquals(97, NameTagOwner.ownerId(100, 3))
    }

    @Test
    fun `id match must be within three blocks`() {
        assertTrue(NameTagOwner.isNearEnough(0.0))
        assertTrue(NameTagOwner.isNearEnough(8.99))
        assertFalse(NameTagOwner.isNearEnough(9.0))
        assertFalse(NameTagOwner.isNearEnough(400.0))
    }

    @Test
    fun `dungeon bat health values`() {
        for (hp in listOf(100f, 200f, 400f, 800f)) assertTrue(hp in StarredMobRules.DUNGEON_BAT_HEALTH, "hp $hp")
        for (hp in listOf(6f, 99f, 300f, 1600f)) assertFalse(hp in StarredMobRules.DUNGEON_BAT_HEALTH, "hp $hp")
    }

    @Test
    fun `player mob names`() {
        for (name in listOf("Shadow Assassin", "Lost Adventurer", "Diamond Guy", "King Midas")) {
            assertTrue(name in StarredMobRules.PLAYER_MOB_NAMES, name)
        }
        assertFalse("Notch" in StarredMobRules.PLAYER_MOB_NAMES)
    }
}

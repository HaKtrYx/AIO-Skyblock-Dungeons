package dev.haktryx.aio.skyblock.dungeons

import dev.haktryx.aio.core.entity.track.EntityTracker
import dev.haktryx.aio.core.entity.track.TagRule
import dev.haktryx.aio.core.entity.track.TrackRule
import dev.haktryx.aio.core.entity.track.and
import dev.haktryx.aio.core.entity.track.anyEntity
import dev.haktryx.aio.core.entity.track.maxHealth
import dev.haktryx.aio.core.entity.track.npc
import dev.haktryx.aio.core.entity.track.profileName
import dev.haktryx.aio.core.entity.track.type
import dev.haktryx.aio.skyblock.TrackerGates
import dev.haktryx.aio.skyblock.live
import net.minecraft.world.entity.ambient.Bat

/**
 * Starred dungeon mobs, player-model mini-bosses and secret bats, as rule definitions on an [EntityTracker] gated to
 * dungeons. Boss-room and fake-mini-room filtering are not done yet. Formats are PROVISIONAL for Fakepixel.
 */
public object StarredMobs {
    /** Tag rules resolve before direct rules each poll, so a tagged mini-boss is STARRED (same style either way). */
    public val tracker: EntityTracker<StarredMobLabel> =
        EntityTracker(
            id = "starred_mobs",
            gate = TrackerGates.inDungeon.live(),
            rules =
                listOf(
                    TrackRule(
                        StarredMobLabel.STARRED,
                        anyEntity(),
                        tag = TagRule(StarredMobRules.STAR.toString(), StarredMobRules::ownerOffset, match = StarredMobRules::isStarredTag),
                    ),
                    TrackRule(StarredMobLabel.MINIBOSS, profileName(StarredMobRules.PLAYER_MOB_NAMES) and npc()),
                    TrackRule(StarredMobLabel.BAT, type<Bat>() and maxHealth(StarredMobRules.DUNGEON_BAT_HEALTH)),
                ),
        )
}

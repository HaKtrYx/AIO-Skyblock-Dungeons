package dev.haktryx.aio.skyblock.dungeons

import dev.haktryx.aio.config.boolean
import dev.haktryx.aio.config.color
import dev.haktryx.aio.config.enum
import dev.haktryx.aio.config.visibleIf
import dev.haktryx.aio.core.feature.Category
import dev.haktryx.aio.core.feature.Feature
import dev.haktryx.aio.render.esp.Esp
import dev.haktryx.aio.render.esp.EspHandle
import dev.haktryx.aio.render.esp.EspMode
import dev.haktryx.aio.render.esp.EspStyle
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.monster.Enderman

/** Highlights starred dungeon mobs (and optionally dungeon bats) through the shared [Esp] layer. Off by default. */
public object StarredMobEsp : Feature {
    private const val PRIORITY = 10
    private const val YELLOW = 0xFFFFFF00.toInt()
    private const val PINK = 0xFFFF77CC.toInt()
    private const val GREEN = 0xFF00FF00.toInt()

    override val id: String = "starred_mob_esp"
    override val name: String = "Starred Mob ESP"
    override val category: Category get() = DungeonsAddon.category
    override val description: String = "Highlight starred mobs, minibosses and bats"

    override var enabled: Boolean by boolean(Feature.ENABLED_SETTING_ID, "Enabled", default = false)

    private val modeSetting =
        enum(
            "mode",
            "Mode",
            "Box, glow outline or both",
            default = EspMode.OUTLINE,
        )
    private val starColor = color("star_color", "Star colour", "Colour for starred mobs.", default = YELLOW, allowAlpha = false)
    private val felColor = color("fel_color", "Fel colour", "Colour for starred Endermen (Fels).", default = PINK, allowAlpha = false)
    private val batsSetting = boolean("highlight_bats", "Highlight bats", "Also highlight dungeon bats.", default = true)
    private val batColor = color("bat_color", "Bat colour", "Colour for dungeon bats.", default = GREEN, allowAlpha = false)
    private val throughWallsSetting =
        boolean("through_walls", "Through walls", "Draw the box through walls", default = true)
            .visibleIf { modeSetting.value != EspMode.OUTLINE }

    private var starStyle = buildStyle(starColor.value)
    private var felStyle = buildStyle(felColor.value)
    private var batStyle = buildStyle(batColor.value)

    private var handle: EspHandle? = null

    init {
        modeSetting.onChange { rebuildStyles() }
        starColor.onChange { rebuildStyles() }
        felColor.onChange { rebuildStyles() }
        batColor.onChange { rebuildStyles() }
        throughWallsSetting.onChange { rebuildStyles() }
    }

    override fun onEnable() {
        onDisable()
        handle = Esp.track(StarredMobs.tracker, PRIORITY, ::style)
    }

    override fun onDisable() {
        handle?.unregister()
        handle = null
    }

    private fun style(
        entity: Entity,
        label: StarredMobLabel,
    ): EspStyle? =
        when (label) {
            StarredMobLabel.STARRED, StarredMobLabel.MINIBOSS -> if (entity is Enderman) felStyle else starStyle
            StarredMobLabel.BAT -> if (batsSetting.value) batStyle else null
        }

    private fun rebuildStyles() {
        starStyle = buildStyle(starColor.value)
        felStyle = buildStyle(felColor.value)
        batStyle = buildStyle(batColor.value)
    }

    private fun buildStyle(color: Int): EspStyle = EspStyle(color, modeSetting.value, throughWallsSetting.value)
}

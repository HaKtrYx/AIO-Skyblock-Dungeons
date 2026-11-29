package dev.haktryx.aio.skyblock.dungeons

import dev.haktryx.aio.core.addon.AddonRegistry
import dev.haktryx.aio.core.addon.AioAddon
import dev.haktryx.aio.core.feature.Category
import dev.haktryx.aio.skyblock.SkyBlockCoreAddon

/** "AIO: SkyBlock Dungeons": the Dungeons category and the starred mob ESP. Feature orders keep the pre-split GUI order. */
public object DungeonsAddon : AioAddon {
    override val id: String = "aio_skyblock_dungeons"
    override val requires: List<String> = listOf(SkyBlockCoreAddon.ID)

    /** The Dungeons config page, registered by this add-on in [registerFeatures] (pre-split id and order). */
    internal lateinit var category: Category
        private set

    override fun registerFeatures(registry: AddonRegistry) {
        category = registry.category("dungeons", "Dungeons", 200)
        registry.feature(StarredMobEsp, order = 20)
    }
}

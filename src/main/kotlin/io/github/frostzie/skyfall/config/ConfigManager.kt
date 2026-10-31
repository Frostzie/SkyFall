package io.github.frostzie.skyfall.config

import io.github.frostzie.skyfall.feature.mob.MobConfig
import io.github.frostzie.skyfall.util.JsonUtils
import io.github.frostzie.skyfall.util.LoggerProvider
import io.github.notenoughupdates.moulconfig.processor.BuiltinMoulConfigGuis
import io.github.notenoughupdates.moulconfig.processor.ConfigProcessorDriver
import io.github.notenoughupdates.moulconfig.processor.MoulConfigProcessor
import java.io.File

// Sections based of SCT
// https://github.com/ChindeaOne/SkyblockCollectionTracker-fabric/blob/master/src/main/java/io/github/chindeaone/collectiontracker/config/ConfigManager.kt
class ConfigManager {
    private val logger = LoggerProvider.getLogger("ConfigManager")
    private val configDir = File("config/skyfall")

    private val configFile = File(configDir, "config.json")
    var config: Features? = null

    private val mobHighlightConfigFile = File(configDir, "MobHighlight.json")
    var mobConfig: MobConfig? = null

    var processor: MoulConfigProcessor<Features>

    init {
        if (config == null) config = Features()
        if (mobConfig == null) mobConfig = MobConfig()

        configFile.parentFile?.mkdirs()
        if (!configFile.exists()) JsonUtils.save(configFile, config)
        if (!mobHighlightConfigFile.exists()) JsonUtils.save(mobHighlightConfigFile, mobConfig)


        if (configFile.isFile) {
            config = JsonUtils.read(configFile, Features())
            mobConfig = JsonUtils.read(mobHighlightConfigFile, MobConfig())
        }

        processor = MoulConfigProcessor(config)
        BuiltinMoulConfigGuis.addProcessors(processor)
        val driver = ConfigProcessorDriver(processor)
        driver.warnForPrivateFields = false
        driver.processConfig(config)
    }

    fun save() {
        JsonUtils.save(configFile, config)
        JsonUtils.save(mobHighlightConfigFile, mobConfig)

        logger.debug("Saved config")
    }
}
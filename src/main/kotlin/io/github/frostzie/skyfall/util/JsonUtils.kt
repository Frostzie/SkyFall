package io.github.frostzie.skyfall.util

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.stream.JsonReader
import io.github.notenoughupdates.moulconfig.ChromaColour
import io.github.notenoughupdates.moulconfig.LegacyStringChromaColourTypeAdapter
import io.github.notenoughupdates.moulconfig.observer.PropertyTypeAdapterFactory
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import kotlin.io.use

object JsonUtils {
    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .excludeFieldsWithoutExposeAnnotation()
        .serializeSpecialFloatingPointValues()
        .registerTypeAdapterFactory(PropertyTypeAdapterFactory())
        .registerTypeAdapter(ChromaColour::class.java, LegacyStringChromaColourTypeAdapter(true).nullSafe())
        .enableComplexMapKeySerialization()
        .create()

    private val logger = LoggerProvider.getLogger("JsonUtils")

    fun <T : Any> read(configFile: File, config: T): T {

        return try {
            InputStreamReader(FileInputStream(configFile), StandardCharsets.UTF_8).use { reader ->
                gson.fromJson(JsonReader(reader), config::class.java) ?: config
            }

        } catch (e: Exception) {
            logger.error("Failed to read config: $config from $configFile", e)
            config
        }
    }

    fun save(configFile: File, config: Any?) {
        try {
            OutputStreamWriter(FileOutputStream(configFile), StandardCharsets.UTF_8).use { writer ->
                gson.toJson(config, writer)
            }

            logger.debug("Saved {} from {}", config, configFile)
        } catch (e: Exception) {
            logger.error("Failed to save config: $config to $configFile", e)
        }
    }
}
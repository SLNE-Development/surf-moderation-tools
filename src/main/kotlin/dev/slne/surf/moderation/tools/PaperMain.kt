package dev.slne.surf.moderation.tools

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.slne.surf.api.core.util.logger
import dev.slne.surf.api.paper.event.register
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import dev.slne.surf.moderation.tools.config.SurfModerationToolConfig
import dev.slne.surf.moderation.tools.listener.PlayerActionListener
import dev.slne.surf.moderation.tools.redis.RedisService
import dev.slne.surf.moderation.tools.service.FaqService
import org.bukkit.plugin.java.JavaPlugin


val plugin get() = JavaPlugin.getPlugin(PaperMain::class.java)

/** Namespace of this plugin's texts (`src/main/resources/i18n/moderation-tools`). */
const val TRANSLATION_NAMESPACE = "moderation-tools"

class PaperMain : SuspendingJavaPlugin() {
    private val log = logger()

    override suspend fun onLoadAsync() {
        registerTranslations()
        SurfModerationToolConfig.init()
    }

    private fun registerTranslations() {
        when (val result = SurfCoreApi.registerTranslations(TRANSLATION_NAMESPACE, javaClass.classLoader)) {
            is TranslationRegistration.Registered ->
                result.warnings.forEach { log.atWarning().log("Translation problem: %s", it) }

            else -> log.atSevere().log("Translations of %s not registered: %s", TRANSLATION_NAMESPACE, result)
        }
    }

    override suspend fun onEnableAsync() {
        RedisService.connect()
        FaqService.reload()

        PaperCommandManager.registerCommands()
        PlayerActionListener.register()
    }

    override suspend fun onDisableAsync() {
        RedisService.disconnect()
    }
}

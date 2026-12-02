package dev.slne.surf.moderation.tools.commands

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.kotlindsl.subcommand
import dev.slne.surf.api.paper.command.executors.anyExecutorSuspend
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.moderation.tools.config.SurfModerationToolConfig
import dev.slne.surf.moderation.tools.service.FaqService
import dev.slne.surf.moderation.tools.util.PermissionRegistry
import kotlin.time.measureTimedValue

fun CommandAPICommand.surfModToolsReloadCommand() = subcommand("reload") {
    withPermission(PermissionRegistry.COMMAND_SURF_MOD_TOOLS)
    anyExecutorSuspend { sender, _ ->
        val (faqCount, duration) = measureTimedValue {
            SurfModerationToolConfig.reloadFromFile()
            FaqService.reload(refresh = true)
        }

        SurfCoreApi.sendTranslated(
            sender,
            "moderation-tools.reload.success",
            "duration" to duration.inWholeMilliseconds
        )

        if (faqCount == null) {
            SurfCoreApi.sendTranslated(
                sender,
                "moderation-tools.reload.faqs-failed",
                "count" to FaqService.all().size
            )
        } else {
            SurfCoreApi.sendTranslated(sender, "moderation-tools.reload.faqs-loaded", "count" to faqCount)
        }
    }
}

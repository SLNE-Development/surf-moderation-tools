package dev.slne.surf.moderation.tools.commands

import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.getValue
import dev.jorel.commandapi.kotlindsl.stringArgument
import dev.slne.surf.api.core.messages.Colors
import dev.slne.surf.api.core.service.PlayerLookupService
import dev.slne.surf.api.paper.command.executors.anyExecutorSuspend
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.moderation.tools.util.PermissionRegistry
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import java.util.*

fun openPlayerInPanelCommand() = commandTree("openplayerinpanel") {
    withPermission(PermissionRegistry.COMMAND_OPEN_PLAYER_IN_PANEL)

    stringArgument("user") {
        anyExecutorSuspend { sender, args ->
            val user: String by args

            val uuid: UUID? = try {
                UUID.fromString(user)
            } catch (_: IllegalArgumentException) {
                PlayerLookupService.getUuid(user)
            }

            if (uuid == null) {
                SurfCoreApi.sendTranslated(sender, "moderation-tools.panel.player-not-found", "player" to user)
                return@anyExecutorSuspend
            }

            val url = "https://support.castcrafter.de/players/$uuid"
            val language = SurfCoreApi.language(sender)

            val player = Component.text(user, Colors.VARIABLE_VALUE)
                .hoverEvent(
                    SurfTranslationsApi.translate(
                        language,
                        "moderation-tools.panel.player-hover",
                        "uuid" to uuid.toString()
                    )
                )
                .clickEvent(ClickEvent.copyToClipboard(uuid.toString()))

            val openButton = SurfTranslationsApi.translate(language, "moderation-tools.panel.open-button")
                .hoverEvent(
                    SurfTranslationsApi.translate(
                        language,
                        "moderation-tools.panel.open-hover",
                        "player" to user,
                        "url" to url
                    )
                )
                .clickEvent(ClickEvent.openUrl(url))

            val copyButton = SurfTranslationsApi.translate(language, "moderation-tools.panel.copy-button")
                .hoverEvent(
                    SurfTranslationsApi.translate(language, "moderation-tools.panel.copy-hover", "url" to url)
                )
                .clickEvent(ClickEvent.copyToClipboard(url))

            sender.sendMessage(
                SurfTranslationsApi.translate(
                    language,
                    "moderation-tools.panel.link",
                    "player" to player,
                    "open" to openButton,
                    "copy" to copyButton
                )
            )
        }
    }
}

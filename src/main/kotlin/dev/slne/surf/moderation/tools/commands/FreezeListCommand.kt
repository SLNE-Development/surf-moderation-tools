package dev.slne.surf.moderation.tools.commands

import com.github.shynixn.mccoroutine.folia.launch
import dev.jorel.commandapi.kotlindsl.anyExecutor
import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.getValue
import dev.jorel.commandapi.kotlindsl.integerArgument
import dev.slne.surf.api.core.messages.CommonComponents
import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.api.core.messages.adventure.sendText
import dev.slne.surf.api.core.messages.pagination.Pagination
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.moderation.tools.plugin
import dev.slne.surf.moderation.tools.service.FreezeService
import dev.slne.surf.moderation.tools.util.PermissionRegistry
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import org.bukkit.Bukkit
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toKotlinDuration

private val FREEZE_TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.systemDefault())

fun freezeListCommand() = commandTree("freezelist") {
    withPermission(PermissionRegistry.COMMAND_FREEZE)

    integerArgument("page", optional = true) {
        anyExecutor { executor, args ->
            val page: Int? by args

            plugin.launch {
                val frozenPlayers = FreezeService.getFrozenEntries()
                    .entries
                    .sortedBy { it.value.expiresAt }

                if (frozenPlayers.isEmpty()) {
                    SurfCoreApi.sendTranslated(executor, "moderation-tools.freeze-list.empty")
                    return@launch
                }

                val language = SurfCoreApi.language(executor)

                val pagination =
                    Pagination<Map.Entry<UUID, FreezeService.FreezeData>> {
                        title {
                            append(
                                SurfTranslationsApi.translate(
                                    language,
                                    "moderation-tools.freeze-list.title",
                                    "count" to frozenPlayers.size
                                )
                            )
                        }
                        rowRenderer { entry, _ ->
                            val uuid = entry.key
                            val data = entry.value
                            val targetName = Bukkit.getOfflinePlayer(uuid).name ?: uuid.toString()
                            val remaining = Duration.between(Instant.now(), data.expiresAt)
                                .coerceAtLeast(Duration.ZERO)

                            val hover = SurfTranslationsApi.translate(
                                language,
                                "moderation-tools.freeze-list.entry-hover",
                                "frozen-by" to data.frozenByName,
                                "frozen-at" to FREEZE_TIME_FORMATTER.format(data.frozenAt),
                                "expires-at" to FREEZE_TIME_FORMATTER.format(data.expiresAt),
                                "remaining" to formatRemaining(language, remaining)
                            )

                            val unfreezeButton = SurfTranslationsApi.translate(
                                language,
                                "moderation-tools.freeze-list.unfreeze-button"
                            )
                                .hoverEvent(
                                    SurfTranslationsApi.translate(
                                        language,
                                        "moderation-tools.freeze-list.unfreeze-hover",
                                        "player" to targetName
                                    )
                                )
                                .clickEvent(ClickEvent.runCommand("/unfreeze $targetName"))

                            listOf(
                                buildText {
                                    append(CommonComponents.EM_DASH)
                                    appendSpace()
                                    append {
                                        variableValue(targetName)
                                        hoverEvent(HoverEvent.showText(hover))
                                    }
                                    appendSpace()
                                    append(unfreezeButton)
                                }
                            )
                        }
                    }

                executor.sendText {
                    append(pagination.renderComponent(frozenPlayers, page ?: 1))
                }
            }
        }
    }
}

/**
 * The remaining freeze time: surf-api's German time format for German, Kotlin's language-neutral
 * duration (`1h 2m 3s`) otherwise.
 */
private fun formatRemaining(language: String, remaining: Duration): Component {
    val duration = remaining.toKotlinDuration()

    return buildText {
        if (language == "de") {
            appendTime(duration)
        } else {
            variableValue(duration.inWholeSeconds.seconds.toString())
        }
    }
}

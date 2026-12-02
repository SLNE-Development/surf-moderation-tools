package dev.slne.surf.moderation.tools.commands.argument

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.CustomArgument
import dev.jorel.commandapi.arguments.StringArgument
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.moderation.tools.faq.Faq
import dev.slne.surf.moderation.tools.service.FaqService

class FaqArgument(nodeName: String) : CustomArgument<Faq, String>(
    StringArgument(nodeName),
    { info ->
        val normalizedInput = info.input.trim()

        FaqService.byKey(normalizedInput)
            ?: throw CustomArgumentException.fromAdventureComponent(
                SurfCoreApi.translate(info.sender, "moderation-tools.faq.not-found", "faq" to normalizedInput)
            )
    }) {
    init {
        replaceSuggestions(
            ArgumentSuggestions.strings {
                FaqService.all().map { it.key }.toTypedArray()
            }
        )
    }
}

inline fun CommandAPICommand.faqArgument(
    nodeName: String,
    optional: Boolean = false,
    block: Argument<*>.() -> Unit = {}
): CommandAPICommand = withArguments(FaqArgument(nodeName).setOptional(optional).apply(block))

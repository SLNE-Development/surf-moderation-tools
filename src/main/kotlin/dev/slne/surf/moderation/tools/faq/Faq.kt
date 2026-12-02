package dev.slne.surf.moderation.tools.faq

import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.moderation.tools.faq.redis.MinecraftFaqData
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextReplacementConfig

/**
 * An FAQ entry of the FAQ microservice. [question] and [shortText] come from the service as
 * written there and are not translated; only the hover on the links in [shortText] is.
 */
data class Faq(
    val key: String,
    val question: String,
    val shortText: String
) {
    /**
     * The FAQ text with clickable links, the link hover in [language]. Rendered on each use (FAQs
     * are sent rarely), so a live edit of the hover text shows at once.
     */
    fun component(language: String): Component =
        buildText { text(shortText) }.replaceText(linkReplacement(language))

    companion object {
        private val urlPattern = Regex("""https?://[^\s<>()]*[^\s<>().,;:!?]""").toPattern()

        private fun linkReplacement(language: String): TextReplacementConfig {
            val hover = SurfTranslationsApi.translate(language, "moderation-tools.faq.link-hover")

            return TextReplacementConfig.builder()
                .match(urlPattern)
                .replacement { match, _ ->
                    val url = match.group()

                    buildText {
                        append {
                            variableValue(url)
                            hoverEvent(hover)
                            clickOpensUrl(url)
                        }
                    }
                }
                .build()
        }

        fun fromData(data: MinecraftFaqData) = Faq(data.key, data.question, data.shortText)
    }
}

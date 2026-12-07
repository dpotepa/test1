package pl.cisza.core

/** User switches deciding which distracting content is hidden. */
data class FocusSettings(
    val hideReels: Boolean = true,
    val hideStoryReplies: Boolean = true,
    val hidePhotos: Boolean = false,
)

/**
 * Turns raw notification text into calm, text-only content.
 * Reels, posts and short-video links become placeholders, story replies keep only the written text.
 * Phrase patterns are heuristics and must be checked against real notifications of each app.
 */
class ContentFilter(private val settings: FocusSettings = FocusSettings()) {

    /** Return the text to display for the given raw message text. */
    fun clean(raw: String): String {
        val text = raw.trim()
        if (settings.hideStoryReplies) {
            if (STORY_REACTION.containsMatchIn(text)) return STORY_PLACEHOLDER
            val reply = STORY_REPLY.find(text)
            if (reply != null) return text.removeRange(reply.range).trim().ifEmpty { STORY_PLACEHOLDER }
        }
        if (settings.hidePhotos && PHOTO.matches(text)) return PHOTO_PLACEHOLDER
        if (settings.hideReels) {
            if (REEL_PHRASE.containsMatchIn(text)) return REEL_PLACEHOLDER
            return SHORT_VIDEO_LINK.replace(text, REEL_PLACEHOLDER)
        }
        return text
    }

    companion object {
        const val REEL_PLACEHOLDER = "[ukryto rolkę lub post]"
        const val STORY_PLACEHOLDER = "[reakcja na relację]"
        const val PHOTO_PLACEHOLDER = "[zdjęcie]"

        private val IC = setOf(RegexOption.IGNORE_CASE)

        private val SHORT_VIDEO_LINK = Regex(
            """https?://([a-z0-9-]+\.)?(instagram\.com/(reels?|p)/|facebook\.com/reel/|fb\.watch/|youtube\.com/shorts/|tiktok\.com/)\S*""",
            IC,
        )
        private val REEL_PHRASE = Regex(
            """(sent a reel|shared a reel|sent a post|shared a post|wysłał\(a\) rolkę|udostępnił\(a\) (rolkę|post))""",
            IC,
        )
        private val STORY_REACTION = Regex(
            """(reacted to your story|liked your story|zareagował\(a\) na twoją relację|polubił\(a\) twoją relację)""",
            IC,
        )
        private val STORY_REPLY = Regex("""^(replied to your story|odpowiedział\(a\) na twoją relację):""", IC)
        private val PHOTO = Regex("""^\W*(photo|zdjęcie|sent a photo|wysłał\(a\) zdjęcie)$""", IC)
    }
}

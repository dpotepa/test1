package pl.cisza.core

import pl.cisza.core.ContentFilter.Companion.PHOTO_PLACEHOLDER
import pl.cisza.core.ContentFilter.Companion.REEL_PLACEHOLDER
import pl.cisza.core.ContentFilter.Companion.STORY_PLACEHOLDER
import kotlin.test.Test
import kotlin.test.assertEquals

/** Checks that distracting content is hidden and ordinary text stays untouched. */
class ContentFilterTest {
    private val filter = ContentFilter()

    /** Plain text passes through unchanged, apart from trimming. */
    @Test
    fun plainTextIsKept() {
        assertEquals("Jutro o 18 pasuje?", filter.clean("  Jutro o 18 pasuje? "))
    }

    /** A reel link is replaced, the words around it stay. */
    @Test
    fun reelLinkIsReplacedInsideText() {
        assertEquals(
            "zobacz to $REEL_PLACEHOLDER haha",
            filter.clean("zobacz to https://www.instagram.com/reel/abc123/?igsh=x haha"),
        )
    }

    /** Short-video links from other services and subdomains are also replaced. */
    @Test
    fun otherShortVideoLinksAreReplaced() {
        assertEquals(REEL_PLACEHOLDER, filter.clean("https://vm.tiktok.com/ZM123/"))
        assertEquals(REEL_PLACEHOLDER, filter.clean("https://youtube.com/shorts/xyz"))
        assertEquals(REEL_PLACEHOLDER, filter.clean("https://m.facebook.com/reel/987"))
    }

    /** Ordinary links, including a normal YouTube video and an Instagram profile, are not touched. */
    @Test
    fun ordinaryLinksAreKept() {
        val text = "bilety: https://example.com/koncert i https://youtube.com/watch?v=1 oraz https://instagram.com/ania"
        assertEquals(text, filter.clean(text))
    }

    /** A notification saying that a reel was shared becomes a placeholder. */
    @Test
    fun reelPhraseIsReplaced() {
        assertEquals(REEL_PLACEHOLDER, filter.clean("Tomek sent a reel by @someone"))
    }

    /** With reels allowed, links and phrases are shown as they are. */
    @Test
    fun reelsShownWhenSwitchOff() {
        val open = ContentFilter(FocusSettings(hideReels = false))
        val text = "https://instagram.com/reel/abc"
        assertEquals(text, open.clean(text))
    }

    /** A story reply keeps only the written text. */
    @Test
    fun storyReplyKeepsWrittenText() {
        assertEquals("super widok!", filter.clean("Replied to your story: super widok!"))
    }

    /** A story reply without text becomes a placeholder. */
    @Test
    fun emptyStoryReplyBecomesPlaceholder() {
        assertEquals(STORY_PLACEHOLDER, filter.clean("Replied to your story:"))
    }

    /** A bare reaction to a story becomes a placeholder. */
    @Test
    fun storyReactionBecomesPlaceholder() {
        assertEquals(STORY_PLACEHOLDER, filter.clean("Kasia reacted to your story"))
    }

    /** A photo-only message is hidden only when the photo switch is on. */
    @Test
    fun photoHiddenOnlyWhenSwitchOn() {
        val photo = "📷 Photo"
        assertEquals(photo, filter.clean(photo))
        assertEquals(PHOTO_PLACEHOLDER, ContentFilter(FocusSettings(hidePhotos = true)).clean(photo))
    }

    /** The word photo inside a normal sentence is not treated as a photo message. */
    @Test
    fun photoWordInSentenceIsKept() {
        val noPhotos = ContentFilter(FocusSettings(hidePhotos = true))
        assertEquals("nice photo, where is it?", noPhotos.clean("nice photo, where is it?"))
    }
}

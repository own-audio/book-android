package audio.own.bookplayer.home

import audio.own.book.library.Shelf
import audio.own.bookplayer.app.Load
import audio.own.bookplayer.browse.FakeBookSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddBooksGuideTest {
    @Test
    fun theHostedApisWebAppIsOnItsOwnHostAServerSomeoneRunsServesItsOwn() {
        assertEquals("https://app.own.audio", ownAudioWebAddress("https://api.own.audio"))
        assertEquals("https://app.own.audio", ownAudioWebAddress("https://API.own.audio/"))
        assertEquals("http://192.168.1.20:8099", ownAudioWebAddress("http://192.168.1.20:8099"))
        assertEquals("https://books.example.org", ownAudioWebAddress("https://books.example.org/"))
    }

    @Test
    fun theUploadPageAndTheNameTheGuideShows() {
        assertEquals("https://app.own.audio/audiobooks/upload", ownAudioUploadPage("https://app.own.audio"))
        assertEquals("http://192.168.1.20:8099/audiobooks/upload", ownAudioUploadPage("http://192.168.1.20:8099/"))
        assertEquals("app.own.audio", webAddressName("https://app.own.audio"))
        assertEquals("192.168.1.20:8099", webAddressName("http://192.168.1.20:8099"))
    }

    @Test
    fun anEmptyHomeShowsTheGuideOnlyOnlineOnOwnAudio() {
        assertEquals(HomeEmpty.ADD_BOOKS, homeEmpty(offline = false, ownAudio = true))
        assertEquals(HomeEmpty.NO_BOOKS, homeEmpty(offline = false, ownAudio = false))
        assertEquals(HomeEmpty.NOTHING_DOWNLOADED, homeEmpty(offline = true, ownAudio = true))
        assertEquals(HomeEmpty.NOTHING_DOWNLOADED, homeEmpty(offline = true, ownAudio = false))
    }

    @Test
    fun uploadAnAudiobookShowsWithBooksOnlineWhereImportIsAllowed() {
        val books: Load<List<Shelf>> = Load.Loaded(runBlocking { FakeBookSource().shelves().filterNot { it.isEmpty } })
        val empty: Load<List<Shelf>> = Load.Loaded(emptyList())
        assertTrue(showsUploadButton(books, offline = false, canImport = true))
        assertTrue(showsUploadButton(Load.Loading, offline = false, canImport = true))
        assertFalse(showsUploadButton(empty, offline = false, canImport = true))
        assertFalse(showsUploadButton(books, offline = true, canImport = true))
        assertFalse(showsUploadButton(books, offline = false, canImport = false))
    }
}

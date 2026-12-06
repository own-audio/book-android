package audio.own.bookplayer.home

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import audio.own.book.library.Shelf
import audio.own.bookplayer.R
import audio.own.bookplayer.app.Load
import audio.own.core.designsystem.theme.AppBrand
import audio.own.core.designsystem.theme.LocalPalette
import audio.own.core.designsystem.theme.LocalReduceMotion
import audio.own.core.designsystem.theme.Tokens
import java.net.URI

/**
 * Adding books to an own.audio server from Home: the account's rights there and where its web
 * app is. Only own.audio servers have one; for other servers Home shows the plain empty state.
 */
class AddBooksOffer(
    /** The server's web app, from [ownAudioWebAddress]. */
    val webAddress: String,
    val canImport: Boolean,
    val canNarrate: Boolean,
    val onImport: () -> Unit,
    val onNarrate: () -> Unit,
)

/**
 * Where an own.audio server's web app is, for adding books from a computer: the hosted API's is
 * on its own host, a server someone runs serves it at its own address.
 */
fun ownAudioWebAddress(host: String): String {
    val name = runCatching { URI(host.trim()).host }.getOrNull()?.lowercase()
    return when (name) {
        "api.own.audio" -> "https://app.own.audio"
        else -> host.trim().trimEnd('/')
    }
}

/** The web app's page for adding audiobooks. */
fun ownAudioUploadPage(webAddress: String): String = "${webAddress.trimEnd('/')}/audiobooks/upload"

/** The web app's address as the guide names it: host and port, no scheme. */
fun webAddressName(webAddress: String): String =
    runCatching { URI(webAddress).let { if (it.port > 0) "${it.host}:${it.port}" else it.host } }.getOrNull() ?: webAddress

/** What an empty Home shows. */
enum class HomeEmpty { NOTHING_DOWNLOADED, ADD_BOOKS, NO_BOOKS }

/** Offline, empty means nothing downloaded; an empty own.audio library says how books get in. */
fun homeEmpty(offline: Boolean, ownAudio: Boolean): HomeEmpty = when {
    offline -> HomeEmpty.NOTHING_DOWNLOADED
    ownAudio -> HomeEmpty.ADD_BOOKS
    else -> HomeEmpty.NO_BOOKS
}

/**
 * Upload an Audiobook stays under the greeting where the account may import, online, except on
 * an empty library, where the guide has the same button.
 */
fun showsUploadButton(shelves: Load<List<Shelf>>, offline: Boolean, canImport: Boolean): Boolean =
    canImport && !offline && !(shelves is Load.Loaded && shelves.value.isEmpty())

/**
 * How books get onto an own.audio server: it has none of its own, the listener brings their
 * audiobooks, from this device or from a computer on the web. Most new accounts start with an
 * empty library, so it is lit up rather than a bare "no books" (iOS AddBooksGuide).
 */
@Composable
fun AddBooksGuide(offer: AddBooksOffer, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    val accent = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val links = LocalUriHandler.current
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val shape = RoundedCornerShape(AppBrand.radii.miniPlayer)
    val glow = if (LocalReduceMotion.current || !offer.canImport) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "glow")
        val value by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "glow")
        value
    }
    val page = ownAudioUploadPage(offer.webAddress)
    val name = webAddressName(offer.webAddress)

    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .background(accent.copy(alpha = 0.08f), shape)
                .border(BorderStroke(1.5.dp, accent.copy(alpha = 0.5f)), shape)
                .padding(Tokens.Spacing.lg)
                .testTag("addBooks.guide"),
            verticalArrangement = Arrangement.spacedBy(Tokens.Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Tokens.Spacing.sm)) {
                Icon(Icons.AutoMirrored.Filled.LibraryBooks, null, tint = accent)
                Text(
                    stringResource(R.string.add_your_audiobooks),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Text(stringResource(R.string.add_books_intro), style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Button(
                onClick = offer.onImport,
                enabled = offer.canImport,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Tokens.minTarget)
                    .shadow((12 * glow).dp, RoundedCornerShape(50), ambientColor = accent, spotColor = accent)
                    .testTag("addBooks.import"),
            ) {
                Icon(Icons.Filled.Upload, null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(if (tablet) R.string.upload_from_this_tablet else R.string.upload_from_this_phone), fontWeight = FontWeight.Bold)
            }
            Text(stringResource(R.string.add_books_footnote), style = MaterialTheme.typography.bodySmall, color = palette.muted)
            if (offer.canNarrate) {
                OutlinedButton(onClick = offer.onNarrate, modifier = Modifier.fillMaxWidth().heightIn(min = Tokens.minTarget).testTag("addBooks.narrate")) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.narrate_an_ebook_menu))
                }
            }

            HorizontalDivider(color = palette.border)
            Text(stringResource(R.string.or_from_a_computer), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.foreground)
            Text(stringResource(R.string.add_books_from_computer, name), style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            val open: @Composable (Modifier) -> Unit = { m ->
                GuideButton(Icons.AutoMirrored.Filled.OpenInNew, stringResource(R.string.open_web_app, name), m.testTag("addBooks.open")) {
                    runCatching { links.openUri(page) }
                }
            }
            val share: @Composable (Modifier) -> Unit = { m ->
                GuideButton(Icons.AutoMirrored.Filled.Send, stringResource(R.string.send_link), m.testTag("addBooks.share")) {
                    sendLink(context, page)
                }
            }
            // Side by side only where the address fits; on a phone it would be cut short.
            BoxWithConstraints {
                if (maxWidth >= 480.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Tokens.Spacing.sm)) {
                        open(Modifier.weight(1f))
                        share(Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(Tokens.Spacing.sm)) {
                        open(Modifier.fillMaxWidth())
                        share(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideButton(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = Tokens.minTarget)) {
        Icon(icon, null, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Upload an Audiobook, under the greeting once the library has books. */
@Composable
fun UploadAudiobookButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = Tokens.minTarget).testTag("home.import"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) {
        Icon(Icons.Filled.Upload, null, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(stringResource(R.string.upload_an_audiobook), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

private fun sendLink(context: Context, link: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, link)
    runCatching { context.startActivity(Intent.createChooser(send, context.getString(R.string.send_link))) }
}

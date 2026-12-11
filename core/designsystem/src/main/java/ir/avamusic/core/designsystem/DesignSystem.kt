package ir.avamusic.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.avamusic.core.common.Constants

/**
 * Ava Music Design System - Colors matching the website
 */
object AvaColors {

    // Light theme colors (from website CSS)
    val Light = lightColorScheme(
        primary = Color(0xFF1A4870),       // --royal
        onPrimary = Color(0xFFFFFFFF),     // --on-brand
        primaryContainer = Color(0xFF5B99C2), // --pink
        onPrimaryContainer = Color(0xFF10223F), // --panel-ink
        secondary = Color(0xFF2D6C9E),     // --periwinkle
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFF9DBBA), // --ice/--amber
        onSecondaryContainer = Color(0xFF1F316F), // --navy
        tertiary = Color(0xFFF9DBBA),      // --amber
        onTertiary = Color(0xFF1F316F),    // --navy
        tertiaryContainer = Color(0xFFF6E6CF), // --paper2
        onTertiaryContainer = Color(0xFF1F316F),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFF9DBBA),    // --bg
        onBackground = Color(0xFF1F316F),  // --ink
        surface = Color(0xFFFFF7EC),       // --paper
        onSurface = Color(0xFF1F316F),     // --ink
        surfaceVariant = Color(0xFFF6E6CF), // --paper2
        onSurfaceVariant = Color(0xFF55617C), // --muted
        outline = Color(0xFFE7D2B3),       // --line
        outlineVariant = Color(0xFFDDC6A6), // --field-line
        shadow = Color(0x1F1F316F),        // --shadow
        scrim = Color(0x00000000),
        inverseSurface = Color(0xFF101F56), // --paper (dark)
        inverseOnSurface = Color(0xFFEEF3FF), // --ink (dark)
        inversePrimary = Color(0xFF7692FF)  // --royal (dark)
    )

    // Dark theme colors (from website CSS)
    val Dark = darkColorScheme(
        primary = Color(0xFF7692FF),       // --royal
        onPrimary = Color(0xFF091540),     // --on-brand
        primaryContainer = Color(0xFF152A63), // --panel
        onPrimaryContainer = Color(0xFFEEF3FF), // --panel-ink
        secondary = Color(0xFFABD2FA),     // --periwinkle/pink/ice
        onSecondary = Color(0xFF091540),
        secondaryContainer = Color(0xFF1B2CC1), // --navy
        onSecondaryContainer = Color(0xFFABD2FA),
        tertiary = Color(0xFFABD2FA),      // --amber/ice
        onTertiary = Color(0xFF091540),
        tertiaryContainer = Color(0xFF0F2358), // --field
        onTertiaryContainer = Color(0xFFABD2FA),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF091540),    // --bg
        onBackground = Color(0xFFEEF3FF),  // --ink
        surface = Color(0xFF101F56),       // --paper
        onSurface = Color(0xFFEEF3FF),     // --ink
        surfaceVariant = Color(0xFF152A63), // --paper2
        onSurfaceVariant = Color(0xFFA8BADE), // --muted
        outline = Color(0x33ABD2FA),       // --line
        outlineVariant = Color(0x57ABD2FA), // --field-line
        shadow = Color(0x6B000000),        // --shadow
        scrim = Color(0x00000000),
        inverseSurface = Color(0xFFFFF7EC),
        inverseOnSurface = Color(0xFF1F316F),
        inversePrimary = Color(0xFF1A4870)
    )
}

/**
 * Typography matching the website (Vazirmatn font)
 */
object AvaTypography {
    // Font family - using system font as fallback, Vazirmatn should be added as downloadable font
    val FontFamily = FontFamily.Default // Replace with Vazirmatn when available

    val DisplayLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 43.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val DisplayMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val DisplaySmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val HeadlineLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 33.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val HeadlineMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val HeadlineSmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val TitleLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val TitleMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val TitleSmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val BodyLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val BodyMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val BodySmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val LabelLarge = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val LabelMedium = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    val LabelSmall = androidx.compose.material3.TextStyle(
        fontFamily = FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 9.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Start
    )

    // Custom styles for specific website elements
    val MetaText = BodySmall.copy(
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        lineHeight = 16.sp
    )

    val TagText = LabelMedium.copy(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 8.sp
    )

    val ButtonText = LabelLarge.copy(
        fontWeight = FontWeight.ExtraBold
    )

    val PersianNumber = BodyMedium.copy(
        fontFamily = FontFamily.Monospace // Will use Persian digits
    )
}

/**
 * Spacing system
 */
object AvaSpacing {
    val XS = 4.dp
    val SM = 8.dp
    val MD = 12.dp
    val LG = 16.dp
    val XL = 24.dp
    val XXL = 32.dp
    val XXXL = 48.dp
}

/**
 * Shape system
 */
object AvaShapes {
    val Small = androidx.compose.material3.RoundedCornerShape(4.dp)
    val Medium = androidx.compose.material3.RoundedCornerShape(8.dp)
    val Large = androidx.compose.material3.RoundedCornerShape(12.dp)
    val ExtraLarge = androidx.compose.material3.RoundedCornerShape(16.dp)
    val Circular = androidx.compose.material3.CircleShape
    val Pill = androidx.compose.material3.RoundedCornerShape(999.dp)
}

/**
 * Elevation/Shadow system
 */
object AvaElevation {
    val Level0 = 0.dp
    val Level1 = 1.dp
    val Level2 = 3.dp
    val Level3 = 6.dp
    val Level4 = 8.dp
    val Level5 = 12.dp
}

/**
 * Theme provider
 */
@Composable
fun AvaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AvaColors.Dark else AvaColors.Light
    val typography = AvaTypography

    androidx.compose.material3.MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = androidx.compose.material3.Shapes(
            extraSmall = AvaShapes.Small,
            small = AvaShapes.Medium,
            medium = AvaShapes.Large,
            large = AvaShapes.ExtraLarge,
            extraLarge = AvaShapes.ExtraLarge
        ),
        content = content
    )
}

/**
 * Get current theme colors
 */
@Composable
fun rememberThemeColors(): ColorScheme = androidx.compose.material3.MaterialTheme.colorScheme

/**
 * Get current theme typography
 */
@Composable
fun rememberThemeTypography() = androidx.compose.material3.MaterialTheme.typography

/**
 * RTL support helper
 */
@Composable
fun RtlAware(
    rtl: Boolean = true,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.platform.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides
            if (rtl) androidx.compose.ui.text.style.LayoutDirection.Rtl else androidx.compose.ui.text.style.LayoutDirection.Ltr
    ) {
        content()
    }
}

/**
 * Custom text with Persian number support
 */
@Composable
fun PersianText(
    text: String,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    color: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE,
    overflow: androidx.compose.ui.text.TextOverflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
    textAlign: TextAlign = TextAlign.Start
) {
    val persianText = toPersianDigits(text)
    androidx.compose.material3.Text(
        text = persianText,
        style = style,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign
    )
}

/**
 * Button styles matching website
 */
object AvaButtons {
    @Composable
    fun PrimaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        enabled: Boolean = true,
        icon: @Composable (() -> Unit)? = null,
        isLoading: Boolean = false
    ) {
        androidx.compose.material3.Button(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = enabled && !isLoading,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
            ),
            shape = AvaShapes.Medium
        ) {
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = androidx.compose.ui.Modifier.size(20.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    icon?.invoke()
                    if (icon != null) androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(8.dp))
                    androidx.compose.material3.Text(
                        text = toPersianDigits(text),
                        style = AvaTypography.ButtonText
                    )
                }
            }
        }
    }

    @Composable
    fun SecondaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        enabled: Boolean = true,
        icon: @Composable (() -> Unit)? = null
    ) {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().height(48.dp),
            enabled = enabled,
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                borderColor = androidx.compose.material3.MaterialTheme.colorScheme.outline
            ),
            shape = AvaShapes.Medium
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                icon?.invoke()
                if (icon != null) androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(8.dp))
                androidx.compose.material3.Text(
                    text = toPersianDigits(text),
                    style = AvaTypography.ButtonText.copy(color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                )
            }
        }
    }

    @Composable
    fun GhostButton(
        text: String,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        enabled: Boolean = true,
        icon: @Composable (() -> Unit)? = null
    ) {
        androidx.compose.material3.TextButton(
            onClick = onClick,
            modifier = modifier.height(40.dp).padding(horizontal = 12.dp),
            enabled = enabled,
            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
            ),
            shape = AvaShapes.Medium
        ) {
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                icon?.invoke()
                if (icon != null) androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(8.dp))
                androidx.compose.material3.Text(
                    text = toPersianDigits(text),
                    style = AvaTypography.LabelLarge.copy(color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                )
            }
        }
    }

    @Composable
    fun IconButton(
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        enabled: Boolean = true,
        content: @Composable () -> Unit,
        size: androidx.compose.ui.unit.Dp = 40.dp
    ) {
        androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = modifier.size(size),
            enabled = enabled,
            colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            content()
        }
    }
}

/**
 * Card styles matching website
 */
object AvaCards {
    @Composable
    fun SongCard(
        title: String,
        artist: String,
        coverUrl: String?,
        duration: Int,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        tag: String? = null,
        playCount: Int = 0,
        isPlaying: Boolean = false,
        onPlayClick: (() -> Unit)? = null,
        onLikeClick: (() -> Unit)? = null,
        isLiked: Boolean = false,
        likeCount: Int = 0
    ) {
        androidx.compose.material3.Card(
            modifier = modifier
                .fillMaxWidth()
                .height(120.dp)
                .clickable(onClick = onClick),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            ),
            shape = AvaShapes.Medium,
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(12.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                // Cover image
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .size(100.dp)
                        .clip(AvaShapes.Small)
                ) {
                    // AsyncImage would go here
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(androidx.compose.ui.res.R.drawable.placeholder_cover),
                        contentDescription = null,
                        contentScale = androidx.compose.foundation.layout.ContentScale.Crop,
                        modifier = androidx.compose.ui.Modifier.fillMaxSize()
                    )
                    
                    // Play overlay
                    if (isPlaying || onPlayClick != null) {
                        androidx.compose.material3.IconButton(
                            onClick = onPlayClick ?: {},
                            modifier = androidx.compose.ui.Modifier
                                .align(androidx.compose.ui.Alignment.BottomStart)
                                .padding(8.dp)
                                .size(32.dp),
                            colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = if (isPlaying) 
                                    androidx.compose.material.icons.Icons.Filled.Pause 
                                else 
                                    androidx.compose.material.icons.Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "توقف" else "پخش",
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(12.dp))

                // Song info
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    // Tag
                    tag?.let { tagText ->
                        androidx.compose.material3.Text(
                            text = toPersianDigits(tagText),
                            style = AvaTypography.TagText,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(4.dp))
                    }

                    // Title
                    androidx.compose.material3.Text(
                        text = toPersianDigits(title),
                        style = AvaTypography.TitleSmall,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )

                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(2.dp))

                    // Artist
                    androidx.compose.material3.Text(
                        text = toPersianDigits(artist),
                        style = AvaTypography.MetaText,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )

                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(4.dp))

                    // Meta row
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                    ) {
                        // Duration
                        androidx.compose.material3.Text(
                            text = toPersianDigits(formatDuration(duration.toLong())),
                            style = AvaTypography.MetaText,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Play count
                        if (playCount > 0) {
                            androidx.compose.foundation.layout.Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Filled.Visibility,
                                    contentDescription = null,
                                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = androidx.compose.ui.Modifier.size(14.dp)
                                )
                                androidx.compose.material3.Text(
                                    text = toPersianDigits(playCount.toString()),
                                    style = AvaTypography.MetaText,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Like button
                        onLikeClick?.let {
                            androidx.compose.material3.IconButton(
                                onClick = it,
                                modifier = androidx.compose.ui.Modifier.size(32.dp)
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = if (isLiked) 
                                        androidx.compose.material.icons.Icons.Filled.Favorite 
                                    else 
                                        androidx.compose.material.icons.Icons.Outlined.Favorite,
                                    contentDescription = if (isLiked) "پسند برداشتن" else "پسندیدن",
                                    tint = if (isLiked) androidx.compose.material3.MaterialTheme.colorScheme.error else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (likeCount > 0) {
                                androidx.compose.material3.Text(
                                    text = toPersianDigits(likeCount.toString()),
                                    style = AvaTypography.MetaText,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun ArtistCard(
        name: String,
        imageUrl: String?,
        songCount: Int,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        isVerified: Boolean = false,
        isFollowing: Boolean = false,
        onFollowClick: (() -> Unit)? = null
    ) {
        androidx.compose.material3.Card(
            modifier = modifier
                .size(160.dp)
                .clickable(onClick = onClick),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            ),
            shape = AvaShapes.Medium
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top
            ) {
                // Artist image
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(androidx.compose.ui.res.R.drawable.placeholder_artist),
                        contentDescription = null,
                        contentScale = androidx.compose.foundation.layout.ContentScale.Crop,
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxSize()
                            .clip(AvaShapes.Medium.top)
                    )
                    
                    // Verified badge
                    if (isVerified) {
                        androidx.compose.material3.Box(
                            modifier = androidx.compose.ui.Modifier
                                .align(androidx.compose.ui.Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            androidx.compose.material3.Badge(
                                badgeContent = {
                                    androidx.compose.material3.Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Filled.Verified,
                                        contentDescription = "تأیید شده",
                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                                        modifier = androidx.compose.ui.Modifier.size(16.dp)
                                    )
                                }
                            ) {
                                androidx.compose.foundation.layout.Box()
                            }
                        }
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))

                // Name
                androidx.compose.material3.Text(
                    text = toPersianDigits(name),
                    style = AvaTypography.TitleSmall,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )

                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(4.dp))

                // Song count
                androidx.compose.material3.Text(
                    text = toPersianDigits("$songCount آهنگ"),
                    style = AvaTypography.MetaText,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Follow button
                onFollowClick?.let {
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
                    androidx.compose.material3.TextButton(
                        onClick = it,
                        modifier = androidx.compose.ui.Modifier.padding(horizontal = 8.dp).fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                            contentColor = if (isFollowing) 
                                androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant 
                            else 
                                androidx.compose.material3.MaterialTheme.colorScheme.primary
                        )
                    ) {
                        androidx.compose.material3.Text(
                            text = toPersianDigits(if (isFollowing) "دنبال می‌کنید" else "دنبال کردن"),
                            style = AvaTypography.LabelSmall
                        )
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
            }
        }
    }

    @Composable
    fun AlbumCard(
        title: String,
        artist: String,
        coverUrl: String?,
        trackCount: Int,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        year: Int? = null
    ) {
        androidx.compose.material3.Card(
            modifier = modifier
                .size(160.dp)
                .clickable(onClick = onClick),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            ),
            shape = AvaShapes.Medium
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            ) {
                // Cover
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(androidx.compose.ui.res.R.drawable.placeholder_cover),
                        contentDescription = null,
                        contentScale = androidx.compose.foundation.layout.ContentScale.Crop,
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxSize()
                            .clip(AvaShapes.Medium.top)
                    )
                }

                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    androidx.compose.foundation.layout.Column(
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material3.Text(
                            text = toPersianDigits(title),
                            style = AvaTypography.TitleSmall,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        androidx.compose.material3.Text(
                            text = toPersianDigits(artist),
                            style = AvaTypography.MetaText,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        if (year != null || trackCount > 0) {
                            androidx.compose.material3.Text(
                                text = toPersianDigits(
                                    buildString {
                                        if (year != null) append("$year • ")
                                        append("$trackCount آهنگ")
                                    }
                                ),
                                style = AvaTypography.MetaText,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun CategoryCard(
        name: String,
        icon: String?,
        imageUrl: String?,
        songCount: Int,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
    ) {
        androidx.compose.material3.Card(
            modifier = modifier
                .size(160.dp)
                .clickable(onClick = onClick),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            ),
            shape = AvaShapes.Medium
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                // Background image or color
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            AvaShapes.Medium
                        )
                )

                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    // Icon
                    icon?.let { iconChar ->
                        androidx.compose.material3.Text(
                            text = toPersianDigits(iconChar),
                            fontSize = 48.sp,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                        )
                    }

                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))

                    // Name
                    androidx.compose.material3.Text(
                        text = toPersianDigits(name),
                        style = AvaTypography.TitleSmall,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = androidx.compose.ui.Modifier.padding(horizontal = 8.dp)
                    )

                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(4.dp))

                    // Song count
                    androidx.compose.material3.Text(
                        text = toPersianDigits("$songCount آهنگ"),
                        style = AvaTypography.MetaText,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Input field styles
 */
object AvaInputs {
    @Composable
    fun OutlinedTextField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        placeholder: String = "",
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        isError: Boolean = false,
        errorMessage: String? = null,
        leadingIcon: @Composable (() -> Unit)? = null,
        trailingIcon: @Composable (() -> Unit)? = null,
        keyboardOptions: androidx.compose.ui.text.input.KeyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default,
        keyboardActions: androidx.compose.ui.text.input.KeyboardActions = androidx.compose.ui.text.input.KeyboardActions(),
        singleLine: Boolean = true,
        visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
    ) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            label = { androidx.compose.material3.Text(text = toPersianDigits(label), style = AvaTypography.LabelMedium) },
            placeholder = { androidx.compose.material3.Text(text = toPersianDigits(placeholder), style = AvaTypography.BodyMedium) },
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            isError = isError,
            colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.outline,
                errorBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.error,
                focusedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                disabledBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                backgroundColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                cursorColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                textColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                placeholderColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                labelColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            ),
            shape = AvaShapes.Medium
        )
        
        if (isError && errorMessage != null) {
            androidx.compose.material3.Text(
                text = toPersianDigits(errorMessage),
                style = AvaTypography.LabelSmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                modifier = androidx.compose.ui.Modifier.padding(top = 4.dp, start = 12.dp)
            )
        }
    }
}

/**
 * Chip/Filter styles
 */
object AvaChips {
    @Composable
    fun FilterChip(
        text: String,
        isSelected: Boolean,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
    ) {
        androidx.compose.material3.FilterChip(
            selected = isSelected,
            onClick = onClick,
            modifier = modifier,
            label = { androidx.compose.material3.Text(text = toPersianDigits(text), style = AvaTypography.LabelMedium) },
            colors = androidx.compose.material3.ChipDefaults.filterChipColors(
                selectedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                selectedContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            ),
            shape = AvaShapes.Pill
        )
    }

    @Composable
    fun AssistChip(
        text: String,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        leadingIcon: @Composable (() -> Unit)? = null
    ) {
        androidx.compose.material3.AssistChip(
            onClick = onClick,
            modifier = modifier,
            label = { androidx.compose.material3.Text(text = toPersianDigits(text), style = AvaTypography.LabelMedium) },
            leadingIcon = leadingIcon,
            colors = androidx.compose.material3.ChipDefaults.assistChipColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            ),
            shape = AvaShapes.Pill
        )
    }

    @Composable
    fun InputChip(
        text: String,
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        onDismiss: (() -> Unit)? = null
    ) {
        androidx.compose.material3.InputChip(
            onClick = onClick,
            modifier = modifier,
            label = { androidx.compose.material3.Text(text = toPersianDigits(text), style = AvaTypography.LabelMedium) },
            onDismiss = onDismiss,
            colors = androidx.compose.material3.ChipDefaults.inputChipColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            ),
            shape = AvaShapes.Pill
        )
    }
}

/**
 * Loading/Progress indicators
 */
object AvaLoading {
    @Composable
    fun Circular(
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        color: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
        size: androidx.compose.ui.unit.Dp = 24.dp
    ) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = modifier.size(size),
            color = color,
            strokeWidth = 3.dp
        )
    }

    @Composable
    fun Linear(
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        color: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
        progress: Float? = null
    ) {
        if (progress != null) {
            androidx.compose.material3.LinearProgressIndicator(
                modifier = modifier.fillMaxWidth().height(4.dp),
                progress = progress,
                color = color,
                trackColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            )
        } else {
            androidx.compose.material3.LinearProgressIndicator(
                modifier = modifier.fillMaxWidth().height(4.dp),
                color = color,
                trackColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }

    @Composable
    fun FullScreen(message: String = "در حال بارگذاری...") {
        androidx.compose.foundation.layout.Box(
            modifier = androidx.compose.ui.Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Circular()
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
                androidx.compose.material3.Text(
                    text = toPersianDigits(message),
                    style = AvaTypography.BodyMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Empty state component
 */
@Composable
fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = androidx.compose.ui.Modifier.size(64.dp),
                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
            androidx.compose.material3.Text(
                text = toPersianDigits(title),
                style = AvaTypography.HeadlineSmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
            androidx.compose.material3.Text(
                text = toPersianDigits(message),
                style = AvaTypography.BodyMedium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = androidx.compose.ui.Modifier.padding(horizontal = 32.dp)
            )
            if (actionText != null && onActionClick != null) {
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(24.dp))
                AvaButtons.PrimaryButton(
                    text = actionText,
                    onClick = onActionClick,
                    modifier = androidx.compose.ui.Modifier.width(200.dp)
                )
            }
        }
    }
}

/**
 * Snackbar/Toast helper
 */
@Composable
fun SnackbarHost() {
    androidx.compose.material3.SnackbarHost()
}

fun androidx.compose.material3.SnackbarHost.showMessage(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    duration: androidx.compose.material3.SnackbarDuration = androidx.compose.material3.SnackbarDuration.Short
) {
    val scope = rememberCoroutineScope()
    scope.launch {
        hostState.showSnackbar(
            message = toPersianDigits(message),
            actionLabel = actionLabel?.let { toPersianDigits(it) },
            duration = duration,
            onAction = onAction
        )
    }
}

/**
 * Utility functions
 */
private fun toPersianDigits(text: String): String {
    val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
    return text.map { c ->
        if (c in '0'..'9') persianDigits[c - '0'] else c
    }.joinToString("")
}

private fun formatDuration(seconds: Long): String {
    return when {
        seconds >= 3600 -> String.format("%d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
        else -> String.format("%d:%02d", seconds / 60, seconds % 60)
    }
}

// Missing imports
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Badge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.InputChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.R
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardActions
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.toPersianDigits
import ir.avamusic.core.common.formatDuration
import ir.avamusic.core.common.formatDurationFa
import ir.avamusic.core.common.formatFileSize
import ir.avamusic.core.common.formatRelativeTime
import ir.avamusic.core.common.normalizePersianText
import ir.avamusic.core.common.generateSlug
import ir.avamusic.core.common.isNetworkAvailable
import ir.avamusic.core.common.isMeteredNetwork
import ir.avamusic.core.common.getScreenWidthDp
import ir.avamusic.core.common.getScreenHeightDp
import ir.avamusic.core.common.isTablet
import ir.avamusic.core.common.isRtl
import ir.avamusic.core.common.hideKeyboard
import ir.avamusic.core.common.showKeyboard
import ir.avamusic.core.common.copyToClipboard
import ir.avamusic.core.common.openUrl
import ir.avamusic.core.common.shareContent
import ir.avamusic.core.common.debounce
import ir.avamusic.core.common.throttle
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.Result
import ir.avamusic.core.common.PaginationState
import ir.avamusic.core.common.Resource
import ir.avamusic.core.common.NetworkState
import ir.avamusic.core.common.MediaQueueItem
import ir.avamusic.core.common.DeepLink
import ir.avamusic.core.common.AudioQuality
import ir.avamusic.core.common.RepeatMode
import ir.avamusic.core.common.SortOption
import ir.avamusic.core.common.ThemeMode
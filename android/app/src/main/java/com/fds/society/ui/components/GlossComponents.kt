package com.fds.society.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fds.society.R
import com.fds.society.core.BanglaUtils
import com.fds.society.data.MemberDto
import com.fds.society.ui.theme.FdsLightPrimary
import com.fds.society.ui.theme.FdsLightPrimaryDark
import com.fds.society.ui.theme.FdsLightPrimaryDeep
import com.fds.society.ui.theme.GlossGoldGlow
import com.fds.society.ui.theme.GlossHeroBlue
import com.fds.society.ui.theme.GlossHeroEnd
import com.fds.society.ui.theme.GlossHeroMid
import com.fds.society.ui.theme.GlossHeroStart
import com.fds.society.ui.theme.LocalFdsColors

/**
 * Full-screen glossy radial mesh background matching `body` in globals.css.
 */
@Composable
fun GlossyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalFdsColors.current.isDark
    val baseColor = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .drawBehind {
                val w = size.width
                val h = size.height
                // Top-right emerald glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (isDark) Color(0x4510B981) else Color(0x526EE7B7),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.95f, h * 0.04f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.95f, h * 0.04f)
                )
                // Top-left cyan/blue glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (isDark) Color(0x400284C7) else Color(0x427DD3FC),
                            Color.Transparent
                        ),
                        center = Offset(w * -0.05f, h * 0.16f),
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * -0.05f, h * 0.16f)
                )
                // Bottom warm amber glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (isDark) Color(0x28F59E0B) else Color(0x30FCD34D),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.55f, h * 0.98f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.55f, h * 0.98f)
                )
            },
        content = content
    )
}

/**
 * Frosted glossy card with subtle top sheen & border, matching `.glass` in globals.css.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val extras = LocalFdsColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val clickableMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier

    Surface(
        modifier = clickableMod
            .shadow(
                elevation = if (extras.isDark) 8.dp else 10.dp,
                shape = shape,
                ambientColor = Color(0x220D9488),
                spotColor = Color(0x220D9488)
            )
            .clip(shape)
            .border(BorderStroke(1.dp, extras.glassBorder), shape),
        shape = shape,
        color = extras.glassSurface
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(extras.glassHighlight.copy(alpha = if (extras.isDark) 0.08f else 0.45f), Color.Transparent)
                    )
                )
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Rich glossy hero container matching `.gloss-hero`.
 */
@Composable
fun GlossHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(16.dp, shape, spotColor = Color(0x4D0D8A6A))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlossHeroStart, GlossHeroMid, GlossHeroEnd, GlossHeroBlue)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlossGoldGlow.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.05f),
                        radius = size.width * 0.6f
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.9f, size.height * 0.05f)
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                        endY = size.height * 0.45f
                    )
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

/**
 * High-contrast gradient stat card (guarantees crisp white text on every theme,
 * matching commit eecaf96).
 */
@Composable
fun GlossStatCard(
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(10.dp, shape, spotColor = startColor.copy(alpha = 0.45f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.2f), Color.Transparent),
                        endY = size.height * 0.5f
                    )
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.24f), shape)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Glossy emerald-teal primary action button matching `.gloss-primary`.
 */
@Composable
fun GlossPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val brush = if (enabled) {
        Brush.linearGradient(listOf(FdsLightPrimary, FdsLightPrimaryDark, FdsLightPrimaryDeep))
    } else {
        Brush.linearGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B)))
    }
    Box(
        modifier = modifier
            .height(52.dp)
            .shadow(if (enabled) 10.dp else 0.dp, shape, spotColor = FdsLightPrimary.copy(alpha = 0.5f))
            .clip(shape)
            .background(brush)
            .drawBehind {
                if (enabled) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                            endY = size.height * 0.52f
                        )
                    )
                }
            }
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .border(1.dp, contentColor.copy(alpha = 0.22f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LoanStatusBadge(status: String) {
    val isDark = LocalFdsColors.current.isDark
    val (label, bg, fg) = when (status.uppercase()) {
        "APPROVED" -> Triple("অনুমোদিত", if (isDark) Color(0x3310B981) else Color(0xFFD1FAE5), if (isDark) Color(0xFF6EE7B7) else Color(0xFF065F46))
        "PAID" -> Triple("পরিশোধিত", if (isDark) Color(0x330284C7) else Color(0xFFE0F2FE), if (isDark) Color(0xFF7DD3FC) else Color(0xFF075985))
        "REJECTED" -> Triple("প্রত্যাখ্যাত", if (isDark) Color(0x33EF4444) else Color(0xFFFEE2E2), if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B))
        else -> Triple("অপেক্ষমাণ", if (isDark) Color(0x33F59E0B) else Color(0xFFFEF3C7), if (isDark) Color(0xFFFCD34D) else Color(0xFF92400E))
    }
    StatusBadge(label = label, backgroundColor = bg, contentColor = fg)
}

@Composable
fun FdsTopBar(
    title: String,
    subtitle: String? = null,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenPolicy: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val extras = LocalFdsColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(0.5.dp, extras.glassBorder)),
        color = extras.glassStrongSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.fds_logo),
                contentDescription = "FDS Logo",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onOpenPolicy != null) {
                IconButton(onClick = onOpenPolicy) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = "নীতিমালা",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "থিম পরিবর্তন",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            trailing?.invoke()
        }
    }
}

@Composable
fun MemberDigitalCard(
    member: MemberDto,
    balance: Double,
    modifier: Modifier = Modifier
) {
    GlossHeroCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.fds_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Friends Development Society",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "সদস্য ডিজিটাল কার্ড",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.sp
                    )
                }
            }
            if (member.isVerified == true) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "ভেরিফায়েড",
                        tint = Color(0xFF6EE7B7),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ভেরিফায়েড",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "হিসাব নম্বর",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 11.sp
        )
        Text(
            text = "FDS - ${BanglaUtils.toBanglaNumber(member.accountNumber)}",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "সদস্যের নাম",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
                Text(
                    text = member.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "মোট ব্যালেন্স",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
                Text(
                    text = BanglaUtils.formatTaka(balance, showDecimals = true),
                    color = Color(0xFFA7F3D0),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalFdsColors.current.mutedText
                )
            }
        }
        action?.invoke()
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalFdsColors.current.mutedText
            )
        }
    }
}

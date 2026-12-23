package com.fds.society.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fds.society.core.BanglaUtils
import com.fds.society.ui.components.GlassCard
import com.fds.society.ui.components.GlossHeroCard
import com.fds.society.ui.components.GlossStatCard
import com.fds.society.ui.components.GlossyBackground
import com.fds.society.ui.theme.LocalFdsColors
import com.fds.society.ui.theme.StatAmberEnd
import com.fds.society.ui.theme.StatAmberStart
import com.fds.society.ui.theme.StatBlueEnd
import com.fds.society.ui.theme.StatBlueStart
import com.fds.society.ui.theme.StatEmeraldEnd
import com.fds.society.ui.theme.StatEmeraldStart

@Composable
fun PolicyScreen(
    memberCount: Int?,
    onBack: () -> Unit
) {
    val countBn = memberCount?.let { "${BanglaUtils.toBanglaNumber(it)} জন" } ?: "লোড হচ্ছে..."
    val extras = LocalFdsColors.current

    GlossyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Simple back header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "ফিরে যান"
                    )
                }
                Column {
                    Text(
                        text = "নীতি ও বিধিমালা",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Friends Development Society (FDS)",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.mutedText
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlossHeroCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "বন্ধুত্ব, সহযোগিতা ও সমৃদ্ধির প্রতীক",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 32.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "FDS একটি স্বেচ্ছাসেবী বন্ধুসমিতি, যার মূল উদ্দেশ্য বন্ধুদের পারস্পরিক সহযোগিতা, অর্থ সঞ্চয়, এবং ভবিষ্যতে সম্মিলিত কোনো হালাল উদ্যোগ গ্রহণের জন্য একটি শক্তিশালী আর্থিক ভিত্তি তৈরি করা।",
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlossStatCard(
                            title = "সদস্য সংখ্যা",
                            value = countBn,
                            subtitle = "বর্তমান সদস্য",
                            icon = Icons.Outlined.Groups,
                            startColor = StatEmeraldStart,
                            endColor = StatEmeraldEnd,
                            modifier = Modifier.weight(1f)
                        )
                        GlossStatCard(
                            title = "মাসিক চাঁদা",
                            value = "১০০০ টাকা",
                            subtitle = "১০ তারিখের মধ্যে",
                            icon = Icons.Outlined.AttachMoney,
                            startColor = StatBlueStart,
                            endColor = StatBlueEnd,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    GlossStatCard(
                        title = "অর্থ উত্তোলন নীতি",
                        value = "৩ বছর পূর্ণ হলে",
                        subtitle = "সকল সদস্য নিজ নিজ অংশ ফেরত পাওয়ার অধিকারী",
                        icon = Icons.Outlined.Schedule,
                        startColor = StatAmberStart,
                        endColor = StatAmberEnd,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    PolicyRuleCard(
                        icon = Icons.Outlined.Groups,
                        title = "সদস্যসংখ্যা ও যোগদান",
                        bullets = listOf(
                            "FDS-এ বর্তমান সদস্য সংখ্যা $countBn।",
                            "সদস্য হতে হলে সবাইকে নিয়মিত মাসিক চাঁদা প্রদান করতে হবে।",
                            "নতুন সদস্য যোগ হলে পূর্ব সদস্যদের সর্বসম্মত মতামত প্রয়োজন।"
                        )
                    )
                }

                item {
                    PolicyRuleCard(
                        icon = Icons.Outlined.AttachMoney,
                        title = "মাসিক চাঁদা ও ফান্ড",
                        bullets = listOf(
                            "প্রত্যেক সদস্য প্রতি মাসে ১০০০ টাকা করে চাঁদা প্রদান করবেন।",
                            "নির্ধারিত তারিখ (প্রত্যেক মাসের ১০ তারিখের মধ্যে) চাঁদা জমা দিতে হবে।",
                            "চাঁদা একটি নির্দিষ্ট ব্যাঙ্ক বা মোবাইল ব্যাংক একাউন্টে জমা হবে।"
                        )
                    )
                }

                item {
                    PolicyRuleCard(
                        icon = Icons.Outlined.TrendingUp,
                        title = "অর্থ উত্তোলন নীতি",
                        bullets = listOf(
                            "ফান্ডে জমাকৃত অর্থ ৩ বছর পূর্ণ হওয়ার আগে উত্তোলন করা যাবে না।",
                            "সদস্যপদ বাতিল হলেও ৩ বছর পূর্ণ না হলে টাকা উত্তোলন করা যাবে না।",
                            "৩ বছর পূর্ণ হলে সকল সদস্য নিজ নিজ অংশ ফেরত পাওয়ার অধিকারী হবেন।"
                        )
                    )
                }

                item {
                    PolicyRuleCard(
                        icon = Icons.Outlined.Calculate,
                        title = "সদস্যপদ বাতিল",
                        bullets = listOf(
                            "সদস্য স্বেচ্ছায় সদস্যপদ বাতিল করতে পারেন, তবে অর্থ ৩ বছর আটকে থাকবে।",
                            "৩ মাস পরপর চাঁদা না দিলে সদস্যপদ বাতিল হতে পারে।",
                            "বাতিল সদস্য ৩ বছর পর অর্থ ফেরত পাবেন, কোনো লভ্যাংশ পাবেন না।"
                        )
                    )
                }

                item {
                    PolicyRuleCard(
                        icon = Icons.Outlined.Visibility,
                        title = "হিসাব ও স্বচ্ছতা",
                        bullets = listOf(
                            "প্রতিমাসে ফান্ডের অবস্থা সম্পর্কে সদস্যদের জানানো হবে।",
                            "একজন দায়িত্বশীল কোষাধ্যক্ষ নির্বাচিত হবেন যিনি সুষ্ঠুভাবে হিসাব রাখবেন।",
                            "বছরে অন্তত একবার অডিট করে সদস্যদের সামনে উপস্থাপন করতে হবে।"
                        )
                    )
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "আমাদের প্রতিশ্রুতি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PromisePill(Icons.Outlined.Handshake, "ভ্রাতৃত্ববোধ")
                            PromisePill(Icons.Outlined.AccountBalance, "স্থিতিশীলতা")
                            PromisePill(Icons.Outlined.Visibility, "স্বচ্ছতা")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(3) {
                                Icon(
                                    imageVector = Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\"আল্লাহ্‌ তা'আলার ওপর ভরসা করে আমরা আমাদের এই সমাজের কার্যক্রম শুরু করছি। তিনি যেন আমাদের সবাইকে হালাল পথে চলার তাওফিক দান করেন এবং এই উদ্যোগকে কল্যাণ ও বরকতের মাধ্যমে কবুল করেন।\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = extras.mutedText,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "© ২০২৫-২০২৬ Friends Development Society (FDS). সর্বস্বত্ব সংরক্ষিত।",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun PolicyRuleCard(
    icon: ImageVector,
    title: String,
    bullets: List<String>
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        bullets.forEach { bullet ->
            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                Text(
                    text = "• ",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bullet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalFdsColors.current.mutedText,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun PromisePill(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

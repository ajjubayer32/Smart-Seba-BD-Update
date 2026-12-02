package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CustomOrBundledLogoImage
import com.example.ui.components.LocalCustomLogos
import com.example.ui.theme.LocalGovBdColors

@Composable
fun GovBdSplashScreen(
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val backgroundColor = MaterialTheme.colorScheme.background
    val customLogoPath = LocalCustomLogos.current.appLogoPath

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .testTag("splash_screen")
    ) {
        // Ambient radial backdrop glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val radius = size.maxDimension * 0.54f
            val glowColors = if (ext.isDark) {
                listOf(
                    ext.brandPrimary.copy(alpha = 0.18f),
                    ext.softMintBg.copy(alpha = 0.24f),
                    Color.Transparent
                )
            } else {
                listOf(
                    ext.brandPrimary.copy(alpha = 0.11f),
                    ext.softMintBg.copy(alpha = 0.70f),
                    Color.Transparent
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = glowColors,
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Disclaimer Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = ext.softMintBg,
                border = BorderStroke(1.dp, ext.brandPrimary.copy(alpha = 0.18f)),
                modifier = Modifier
                    .padding(top = 6.dp)
                    .testTag("splash_top_disclaimer_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "একটি স্বতন্ত্র ও বেসরকারি তথ্য সহায়িকা উদ্যোগ",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = ext.brandPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Central Brand Icon, App Name, Main Title, Subtitle, and Loading Spinner
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ext.headerStart,
                    shadowElevation = 14.dp,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .size(100.dp)
                        .testTag("splash_app_icon")
                ) {
                    CustomOrBundledLogoImage(
                        pathOrUrl = customLogoPath,
                        fallbackRes = R.drawable.ic_govbd_app_logo,
                        contentDescription = "স্মার্ট সেবা বিডি লোগো",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "স্মার্ট সেবা বিডি",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "স্মার্ট সেবা বাংলাদেশ",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 30.sp
                    ),
                    color = ext.brandPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "সকল ই-সেবা ও তথ্য বাতায়ন",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "সকল সরকারি ও জরুরি নাগরিক সেবা এক ঠিকানায়",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                CircularProgressIndicator(
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("splash_loading_indicator"),
                    color = ext.brandPrimary,
                    trackColor = ext.brandPrimary.copy(alpha = 0.2f),
                    strokeWidth = 3.dp,
                    strokeCap = StrokeCap.Round
                )
            }

            // Bottom Footer Attribution & Version
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Powered by Jubayer App Studio",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ext.brandPrimary,
                    textAlign = TextAlign.Center
                )

                val attributionText = buildAnnotatedString {
                    append("তথ্যসূত্র: ")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    ) {
                        append("bangladesh.gov.bd")
                    }
                    append("  •  Version 1.0.0")
                }

                Text(
                    text = attributionText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

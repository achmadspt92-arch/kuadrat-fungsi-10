package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.TealSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AnimatedMascotHero(
  studentName: String,
  tipText: String,
  onMascotTap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "mascot_motion")

  val bobOffsetY by infiniteTransition.animateFloat(
    initialValue = -7f,
    targetValue = 7f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "bob_y",
  )

  val swayAngle by infiniteTransition.animateFloat(
    initialValue = -4.5f,
    targetValue = 4.5f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "sway_angle",
  )

  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  val orbitAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 5200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "orbit_angle",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 6.dp,
  ) {
    Box(
      modifier = Modifier
        .background(
          Brush.linearGradient(
            colors = listOf(
              IndigoPrimary.copy(alpha = 0.10f),
              TealSecondary.copy(alpha = 0.08f),
              AmberTertiary.copy(alpha = 0.10f),
            ),
          ),
        )
        .padding(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Animated Mascot Avatar with orbiting math sparks
        Box(
          modifier = Modifier
            .size(116.dp)
            .testTag("animated_mascot_button")
            .clickable(onClick = onMascotTap),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.44f
            // Soft outer halo
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  TealSecondary.copy(alpha = 0.25f),
                  Color.Transparent,
                ),
                center = center,
                radius = radius * 1.15f,
              ),
              radius = radius * 1.15f,
              center = center,
            )
            // Orbiting math dots
            val dotColors = listOf(AmberTertiary, IndigoPrimary, TealSecondary)
            for (i in 0 until 3) {
              val angle = orbitAngle + i * ((2 * PI / 3).toFloat())
              val dotPos = Offset(
                x = center.x + cos(angle) * radius,
                y = center.y + sin(angle) * radius,
              )
              drawCircle(
                color = dotColors[i],
                radius = 5.5.dp.toPx(),
                center = dotPos,
              )
            }
            // Mini floating parabola accent beneath
            drawLine(
              color = AmberTertiary.copy(alpha = 0.45f),
              start = Offset(center.x - 18.dp.toPx(), center.y + 42.dp.toPx()),
              end = Offset(center.x + 18.dp.toPx(), center.y + 42.dp.toPx()),
              strokeWidth = 3.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }

          Box(
            modifier = Modifier
              .size(90.dp)
              .offset { IntOffset(0, bobOffsetY.roundToInt()) }
              .rotate(swayAngle)
              .scale(pulseScale)
              .clip(CircleShape)
              .background(Color.White)
              .border(3.dp, TealSecondary, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_mascot_kuadra),
              contentDescription = "Maskot Kuadra yang bergerak menyapa siswa",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .clip(CircleShape),
            )
          }
        }

        // Greeting & Animated Speech Bubble
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = AmberTertiary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Hai, $studentName!",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Surface(
            shape = RoundedCornerShape(
              topStart = 4.dp,
              topEnd = 16.dp,
              bottomEnd = 16.dp,
              bottomStart = 16.dp,
            ),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onMascotTap),
          ) {
            AnimatedContent(
              targetState = tipText,
              transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(180))
              },
              label = "mascot_tip",
            ) { tip ->
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = tip,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Ketuk Kuadra untuk tips berikutnya →",
                  style = MaterialTheme.typography.labelMedium,
                  color = TealSecondary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
    }
  }
}

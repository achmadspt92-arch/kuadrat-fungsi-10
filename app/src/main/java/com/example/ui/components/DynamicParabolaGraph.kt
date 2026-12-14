package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.QuadraticParams
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TealSecondary
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun DynamicParabolaGraph(
  params: QuadraticParams,
  modifier: Modifier = Modifier,
  height: Dp = 250.dp,
  xRange: ClosedFloatingPointRange<Float> = -6f..6f,
  yRange: ClosedFloatingPointRange<Float> = -6f..6f,
  targetOverlay: QuadraticParams? = null,
  xAxisLabel: String = "x",
  yAxisLabel: String = "y",
  showLegend: Boolean = true,
) {
  val animA by animateFloatAsState(
    targetValue = params.a,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "animA",
  )
  val animB by animateFloatAsState(
    targetValue = params.b,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "animB",
  )
  val animC by animateFloatAsState(
    targetValue = params.c,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "animC",
  )

  val animatedParams = QuadraticParams(animA, animB, animC)
  val textMeasurer = rememberTextMeasurer()

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
  val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
  val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
  val surfaceBg = MaterialTheme.colorScheme.surface

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(height)
        .clip(RoundedCornerShape(20.dp))
        .background(surfaceBg)
        .border(
          width = 1.5.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
          shape = RoundedCornerShape(20.dp),
        )
        .padding(8.dp),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val xMin = xRange.start
        val xMax = xRange.endInclusive
        val yMin = yRange.start
        val yMax = yRange.endInclusive

        fun toScreenX(x: Float): Float = ((x - xMin) / (xMax - xMin)) * w
        fun toScreenY(y: Float): Float = h - ((y - yMin) / (yMax - yMin)) * h

        // 1. Grid lines
        val startGridX = ceil(xMin).toInt()
        val endGridX = floor(xMax).toInt()
        for (gx in startGridX..endGridX) {
          val sx = toScreenX(gx.toFloat())
          drawLine(
            color = gridColor,
            start = Offset(sx, 0f),
            end = Offset(sx, h),
            strokeWidth = if (gx == 0) 0f else 1.dp.toPx(),
          )
          if (gx != 0 && gx % 2 == 0) {
            val axisY = toScreenY(0f).coerceIn(14f, h - 20f)
            val measured = textMeasurer.measure(
              text = gx.toString(),
              style = TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                color = labelColor,
              ),
            )
            drawText(
              textLayoutResult = measured,
              topLeft = Offset(sx - measured.size.width / 2f, axisY + 4f),
            )
          }
        }

        val startGridY = ceil(yMin).toInt()
        val endGridY = floor(yMax).toInt()
        for (gy in startGridY..endGridY) {
          val sy = toScreenY(gy.toFloat())
          drawLine(
            color = gridColor,
            start = Offset(0f, sy),
            end = Offset(w, sy),
            strokeWidth = if (gy == 0) 0f else 1.dp.toPx(),
          )
          if (gy != 0 && gy % 2 == 0) {
            val axisX = toScreenX(0f).coerceIn(4f, w - 24f)
            val measured = textMeasurer.measure(
              text = gy.toString(),
              style = TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                color = labelColor,
              ),
            )
            drawText(
              textLayoutResult = measured,
              topLeft = Offset(axisX + 6f, sy - measured.size.height / 2f),
            )
          }
        }

        // 2. X and Y Axes
        if (0f in xMin..xMax) {
          val ox = toScreenX(0f)
          drawLine(
            color = axisColor,
            start = Offset(ox, 0f),
            end = Offset(ox, h),
            strokeWidth = 2.dp.toPx(),
          )
          val yTitle = textMeasurer.measure(
            text = yAxisLabel,
            style = TextStyle(
              fontFamily = MonoFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = axisColor,
            ),
          )
          drawText(yTitle, topLeft = Offset((ox + 6f).coerceAtMost(w - yTitle.size.width), 4f))
        }
        if (0f in yMin..yMax) {
          val oy = toScreenY(0f)
          drawLine(
            color = axisColor,
            start = Offset(0f, oy),
            end = Offset(w, oy),
            strokeWidth = 2.dp.toPx(),
          )
          val xTitle = textMeasurer.measure(
            text = xAxisLabel,
            style = TextStyle(
              fontFamily = MonoFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = axisColor,
            ),
          )
          drawText(xTitle, topLeft = Offset((w - xTitle.size.width - 6f).coerceAtLeast(0f), (oy - xTitle.size.height - 4f).coerceAtLeast(0f)))
        }

        // 3. Optional target parabola overlay (dashed)
        if (targetOverlay != null) {
          val targetPath = Path()
          val samples = 140
          var started = false
          for (i in 0..samples) {
            val xVal = xMin + (xMax - xMin) * (i.toFloat() / samples)
            val yVal = targetOverlay.evaluate(xVal)
            val sx = toScreenX(xVal)
            val sy = toScreenY(yVal)
            if (yVal in (yMin - 3f)..(yMax + 3f)) {
              if (!started) {
                targetPath.moveTo(sx, sy)
                started = true
              } else {
                targetPath.lineTo(sx, sy)
              }
            } else {
              started = false
            }
          }
          drawPath(
            path = targetPath,
            color = AmberTertiary.copy(alpha = 0.85f),
            style = Stroke(
              width = 3.dp.toPx(),
              cap = StrokeCap.Round,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
            ),
          )
        }

        // 4. Symmetry axis dashed line
        if (animatedParams.isQuadratic) {
          val xp = animatedParams.axisOfSymmetry
          if (xp in xMin..xMax) {
            val sxp = toScreenX(xp)
            drawLine(
              color = CyanAccent.copy(alpha = 0.65f),
              start = Offset(sxp, 0f),
              end = Offset(sxp, h),
              strokeWidth = 1.6.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
          }
        }

        // 5. Main active parabola curve
        val path = Path()
        val samples = 180
        var started = false
        for (i in 0..samples) {
          val xVal = xMin + (xMax - xMin) * (i.toFloat() / samples)
          val yVal = animatedParams.evaluate(xVal)
          val sx = toScreenX(xVal)
          val sy = toScreenY(yVal)
          if (yVal in (yMin - 4f)..(yMax + 4f)) {
            if (!started) {
              path.moveTo(sx, sy)
              started = true
            } else {
              path.lineTo(sx, sy)
            }
          } else {
            started = false
          }
        }
        drawPath(
          path = path,
          brush = Brush.horizontalGradient(
            colors = listOf(IndigoPrimary, TealSecondary),
          ),
          style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )

        // 6. Highlight key points: Y-intercept, Roots, Vertex
        // Y-intercept (0, c)
        if (0f in xMin..xMax && animatedParams.c in yMin..yMax) {
          val pt = Offset(toScreenX(0f), toScreenY(animatedParams.c))
          drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
          drawCircle(color = TealSecondary, radius = 4.5.dp.toPx(), center = pt)
        }

        // Roots (X-intercepts)
        animatedParams.roots.forEach { rx ->
          if (rx in xMin..xMax && 0f in yMin..yMax) {
            val pt = Offset(toScreenX(rx), toScreenY(0f))
            drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
            drawCircle(color = CoralAccent, radius = 4.5.dp.toPx(), center = pt)
          }
        }

        // Vertex (xp, yp)
        if (animatedParams.isQuadratic) {
          val xp = animatedParams.axisOfSymmetry
          val yp = animatedParams.vertexY
          if (xp in xMin..xMax && yp in yMin..yMax) {
            val pt = Offset(toScreenX(xp), toScreenY(yp))
            drawCircle(color = AmberTertiary.copy(alpha = 0.25f), radius = 11.dp.toPx(), center = pt)
            drawCircle(color = Color.White, radius = 6.5.dp.toPx(), center = pt)
            drawCircle(color = AmberTertiary, radius = 5.dp.toPx(), center = pt)

            val vxLabel = "(${formatCoord(xp)}, ${formatCoord(yp)})"
            val measured = textMeasurer.measure(
              text = vxLabel,
              style = TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = IndigoPrimary,
              ),
            )
            val labelX = (pt.x - measured.size.width / 2f).coerceIn(4f, w - measured.size.width - 4f)
            val labelY = if (animatedParams.a >= 0) {
              (pt.y + 10f).coerceAtMost(h - measured.size.height - 4f)
            } else {
              (pt.y - measured.size.height - 10f).coerceAtLeast(4f)
            }
            drawText(measured, topLeft = Offset(labelX, labelY))
          }
        }
      }
    }

    if (showLegend) {
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
      ) {
        GraphLegendDot(color = AmberTertiary, label = "Titik Puncak")
        GraphLegendDot(color = CoralAccent, label = "Akar (Sb-X)")
        GraphLegendDot(color = TealSecondary, label = "Potong Sb-Y")
        if (targetOverlay != null) {
          GraphLegendDot(color = AmberTertiary.copy(alpha = 0.7f), label = "Target (---)")
        }
      }
    }
  }
}

@Composable
private fun GraphLegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

private fun formatCoord(v: Float): String {
  val r = (v * 10f).roundToInt() / 10f
  return if (r == r.roundToInt().toFloat()) r.roundToInt().toString() else r.toString()
}

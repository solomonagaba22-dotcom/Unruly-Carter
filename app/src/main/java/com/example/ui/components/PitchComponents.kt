package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FormResult
import com.example.model.PredictionResult
import com.example.model.Team
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PitchTheme
import java.util.Locale
import kotlin.math.roundToInt

fun formatXg(xg: Double): String = String.format(Locale.US, "%.2f", xg)

fun formatPercent(prob: Double): String = "${(prob * 100.0).roundToInt()}%"

fun formatPercentDecimal(prob: Double): String = String.format(Locale.US, "%.1f%%", prob * 100.0)

@Composable
fun TeamCrestBadge(
  team: Team,
  modifier: Modifier = Modifier,
  size: Dp = 46.dp,
) {
  val accentColor = Color(team.colorHex)
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(13.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.10f))
          )
        )
        .border(
          width = 1.dp,
          color = accentColor.copy(alpha = 0.55f),
          shape = RoundedCornerShape(13.dp),
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = team.shortCode,
      style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
      color = MaterialTheme.colorScheme.onBackground,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun FormDotsRow(
  recentForm: List<FormResult>,
  teamName: String,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  val formSummary = recentForm.joinToString(", ") { it.code }
  Row(
    modifier =
      modifier.semantics(mergeDescendants = true) {
        contentDescription = "$teamName recent form: $formSummary"
      },
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    recentForm.forEach { result ->
      val dotColor =
        when (result) {
          FormResult.W -> colors.emerald
          FormResult.D -> colors.amber
          FormResult.L -> colors.rose
        }
      Box(
        modifier =
          Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(dotColor)
      )
    }
  }
}

@Composable
fun ProbabilitySplitBar(
  prediction: PredictionResult,
  homeLabel: String,
  awayLabel: String,
  modifier: Modifier = Modifier,
  barHeight: Dp = 10.dp,
) {
  val colors = PitchTheme.colors
  val hWeight by animateFloatAsState(
    targetValue = prediction.homeWinProb.toFloat().coerceAtLeast(0.02f),
    animationSpec = spring(),
    label = "homeProbWeight",
  )
  val dWeight by animateFloatAsState(
    targetValue = prediction.drawProb.toFloat().coerceAtLeast(0.02f),
    animationSpec = spring(),
    label = "drawProbWeight",
  )
  val aWeight by animateFloatAsState(
    targetValue = prediction.awayWinProb.toFloat().coerceAtLeast(0.02f),
    animationSpec = spring(),
    label = "awayProbWeight",
  )

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "$homeLabel ${formatPercent(prediction.homeWinProb)}",
        style = MaterialTheme.typography.labelSmall,
        color = colors.emeraldBright,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "Draw ${formatPercent(prediction.drawProb)}",
        style = MaterialTheme.typography.labelSmall,
        color = colors.amberLight,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "$awayLabel ${formatPercent(prediction.awayWinProb)}",
        style = MaterialTheme.typography.labelSmall,
        color = colors.blueLight,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(barHeight)
          .clip(CircleShape)
          .background(colors.surfaceSubtle),
    ) {
      Box(modifier = Modifier.weight(hWeight).fillMaxHeight().background(colors.emerald))
      Box(modifier = Modifier.weight(dWeight).fillMaxHeight().background(colors.amber))
      Box(modifier = Modifier.weight(aWeight).fillMaxHeight().background(colors.blue))
    }
  }
}

@Composable
fun InsightsMetricStrip(
  prediction: PredictionResult,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = colors.surfaceSubtle,
    border = BorderStroke(1.dp, colors.borderSubtle),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      InsightCell(
        label = "Over 2.5",
        value = formatPercent(prediction.over25Prob),
        modifier = Modifier.weight(1f),
      )
      InsightCell(
        label = "Under 2.5",
        value = formatPercent(prediction.under25Prob),
        modifier = Modifier.weight(1f),
      )
      InsightCell(
        label = "BTTS Yes",
        value = formatPercent(prediction.bttsProb),
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun InsightCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = colors.textMuted,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style =
        MaterialTheme.typography.titleSmall.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 14.sp,
        ),
      color = MaterialTheme.colorScheme.onBackground,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun KpiTile(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, colors.border),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = colors.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun PickToggleButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  val containerColor by animateColorAsState(
    targetValue = if (selected) colors.emerald else colors.surfaceSubtle,
    label = "pickBg",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) colors.onEmerald else MaterialTheme.colorScheme.onBackground,
    label = "pickFg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) colors.emerald else colors.border,
    label = "pickBorder",
  )

  Surface(
    onClick = onClick,
    modifier = modifier.height(48.dp),
    shape = RoundedCornerShape(10.dp),
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

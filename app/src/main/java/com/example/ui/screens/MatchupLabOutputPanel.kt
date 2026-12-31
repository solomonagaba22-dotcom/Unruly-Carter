package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MatchPick
import com.example.ui.LabState
import com.example.ui.components.InsightsMetricStrip
import com.example.ui.components.ProbabilitySplitBar
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatPercentDecimal
import com.example.ui.components.formatXg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PitchTheme
import java.util.Locale

@Composable
fun SimulationOutputPanel(
  labState: LabState,
  onSelectMatrixCell: (Int, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  val pred = labState.prediction
  val home = labState.homeTeam
  val away = labState.awayTeam

  val verdictText =
    when (pred.recommendedPick) {
      MatchPick.HOME -> "${home.shortCode} Favored (${pred.confidencePercent}%)"
      MatchPick.DRAW -> "Tight Draw (${pred.confidencePercent}%)"
      MatchPick.AWAY -> "${away.shortCode} Favored (${pred.confidencePercent}%)"
    }

  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, colors.border),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Live Simulation Output",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.emeraldSoft,
          border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.45f)),
        ) {
          Text(
            text = verdictText,
            style = MaterialTheme.typography.labelSmall,
            color = colors.emeraldBright,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      // xG Readout
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          TeamCrestBadge(team = home)
          Text(
            text = home.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = formatXg(pred.homeXg),
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = colors.emeraldBright,
          )
          Text(
            text = "Home xG",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted,
          )
        }

        Text(
          text = "VS",
          style = MaterialTheme.typography.titleSmall,
          color = colors.textMuted,
        )

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          TeamCrestBadge(team = away)
          Text(
            text = away.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = formatXg(pred.awayXg),
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = colors.blueLight,
          )
          Text(
            text = "Away xG",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted,
          )
        }
      }

      ProbabilitySplitBar(
        prediction = pred,
        homeLabel = home.shortCode,
        awayLabel = away.shortCode,
        barHeight = 12.dp,
      )

      InsightsMetricStrip(prediction = pred)

      // Exact Score Probability Matrix Heatmap
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Exact Score Probability Matrix (Rows = ${home.shortCode}, Cols = ${away.shortCode})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        ScoreProbabilityMatrix(
          matrix = pred.scoreMatrix,
          selectedCell = labState.selectedMatrixCell,
          onSelectCell = onSelectMatrixCell,
        )
        val selected = labState.selectedMatrixCell
        if (selected != null) {
          val prob = pred.scoreMatrix[selected.first][selected.second]
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.emeraldSoft,
            border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.5f)),
          ) {
            Text(
              text = "${home.shortCode} ${selected.first} - ${selected.second} ${away.shortCode} • ${formatPercentDecimal(prob)} exact probability",
              style = MaterialTheme.typography.labelMedium,
              color = colors.emeraldBright,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Top Likely Scores
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Most Likely Scorelines",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          pred.topScores.forEach { score ->
            Surface(
              onClick = { onSelectMatrixCell(score.homeGoals, score.awayGoals) },
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              shape = RoundedCornerShape(10.dp),
              color = colors.surfaceSubtle,
              border = BorderStroke(1.dp, colors.border),
            ) {
              Column(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = score.label,
                  style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                  color = colors.emeraldBright,
                )
                Text(
                  text = formatPercentDecimal(score.probability),
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textMuted,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScoreProbabilityMatrix(
  matrix: List<List<Double>>,
  selectedCell: Pair<Int, Int>?,
  onSelectCell: (Int, Int) -> Unit,
) {
  val colors = PitchTheme.colors
  val maxCellProb = remember(matrix) { matrix.flatten().maxOrNull()?.coerceAtLeast(0.01) ?: 0.15 }

  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.width(28.dp).height(28.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "H\\A",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textMuted,
          fontSize = 10.sp,
        )
      }
      for (a in 0 until 5) {
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(28.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(colors.surfaceSubtle),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "$a",
            style = MaterialTheme.typography.labelSmall,
            color = colors.blueLight,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    for (h in 0 until 5) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier
              .width(28.dp)
              .height(48.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(colors.surfaceSubtle),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "$h",
            style = MaterialTheme.typography.labelSmall,
            color = colors.emeraldBright,
            fontWeight = FontWeight.Bold,
          )
        }
        for (a in 0 until 5) {
          val prob = matrix.getOrNull(h)?.getOrNull(a) ?: 0.0
          val intensity = (prob / maxCellProb).toFloat().coerceIn(0.05f, 1f)
          val isSelected = selectedCell == (h to a)
          val cellBg = colors.emerald.copy(alpha = 0.08f + intensity * 0.42f)
          val cellBorder = if (isSelected) colors.emeraldBright else colors.borderSubtle

          Box(
            modifier =
              Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cellBg)
                .border(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = cellBorder,
                  shape = RoundedCornerShape(8.dp),
                )
                .clickable { onSelectCell(h, a) }
                .testTag("matrix_cell_${h}_${a}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = String.format(Locale.US, "%.1f%%", prob * 100.0),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = if (intensity > 0.65f) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

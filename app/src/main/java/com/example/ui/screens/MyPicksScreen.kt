package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AnalyzedFixture
import com.example.model.MatchPick
import com.example.ui.components.KpiTile
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatXg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PitchTheme

@Composable
fun MyPicksScreen(
  savedPicks: List<AnalyzedFixture>,
  onRemovePick: (String) -> Unit,
  onClearAll: () -> Unit,
  onOpenInLab: (AnalyzedFixture) -> Unit,
  onBrowseFixtures: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors

  if (savedPicks.isEmpty()) {
    EmptyPicksView(
      onBrowseFixtures = onBrowseFixtures,
      modifier = modifier,
    )
    return
  }

  val alignedCount = savedPicks.count { it.userPick == it.prediction.recommendedPick }
  val contrarianCount = savedPicks.size - alignedCount

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Your Match Predictions",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Compared side-by-side with the Poisson xG model",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
          onClick = onClearAll,
          modifier = Modifier.heightIn(min = 48.dp).testTag("clear_all_picks_button"),
          border = BorderStroke(1.dp, colors.rose.copy(alpha = 0.55f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.roseLight),
        ) {
          Text(text = "Clear All", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        KpiTile(
          label = "Aligned with AI",
          value = "$alignedCount",
          accentColor = colors.emeraldBright,
          modifier = Modifier.weight(1f),
        )
        KpiTile(
          label = "Contrarian Value",
          value = "$contrarianCount",
          accentColor = colors.amberLight,
          modifier = Modifier.weight(1f),
        )
      }
    }

    items(
      items = savedPicks,
      key = { it.fixture.id },
    ) { analyzed ->
      SavedPickCard(
        analyzed = analyzed,
        onRemove = { onRemovePick(analyzed.fixture.id) },
        onOpenInLab = { onOpenInLab(analyzed) },
      )
    }
  }
}

@Composable
private fun SavedPickCard(
  analyzed: AnalyzedFixture,
  onRemove: () -> Unit,
  onOpenInLab: () -> Unit,
) {
  val colors = PitchTheme.colors
  val home = analyzed.homeTeam
  val away = analyzed.awayTeam
  val pred = analyzed.prediction
  val userPick = analyzed.userPick ?: return
  val isAligned = userPick == pred.recommendedPick

  val userPickText =
    when (userPick) {
      MatchPick.HOME -> "${home.name} Win"
      MatchPick.DRAW -> "Draw"
      MatchPick.AWAY -> "${away.name} Win"
    }
  val aiPickText =
    when (pred.recommendedPick) {
      MatchPick.HOME -> "${home.shortCode} (${pred.confidencePercent}%)"
      MatchPick.DRAW -> "Draw (${pred.confidencePercent}%)"
      MatchPick.AWAY -> "${away.shortCode} (${pred.confidencePercent}%)"
    }

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("saved_pick_card_${analyzed.fixture.id}"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, colors.border),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${analyzed.fixture.league.displayName} • ${analyzed.fixture.kickoff}",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = if (isAligned) colors.emeraldSoft else colors.amberSoft,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Insights,
              contentDescription = null,
              tint = if (isAligned) colors.emeraldBright else colors.amberLight,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = if (isAligned) "Aligned with AI" else "Contrarian Pick",
              style = MaterialTheme.typography.labelSmall,
              color = if (isAligned) colors.emeraldBright else colors.amberLight,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TeamCrestBadge(team = home, size = 38.dp)
          Text(
            text = "${home.shortCode} vs ${away.shortCode}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          TeamCrestBadge(team = away, size = 38.dp)
        }
        Text(
          text = "${formatXg(pred.homeXg)} - ${formatXg(pred.awayXg)} xG",
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
          color = colors.emeraldBright,
        )
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surfaceSubtle,
        border = BorderStroke(1.dp, colors.borderSubtle),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "YOUR PICK",
              style = MaterialTheme.typography.labelMedium,
              color = colors.textMuted,
            )
            Text(
              text = userPickText,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "AI MODEL FAVORITE",
              style = MaterialTheme.typography.labelMedium,
              color = colors.textMuted,
            )
            Text(
              text = aiPickText,
              style = MaterialTheme.typography.titleSmall,
              color = colors.emeraldBright,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onOpenInLab,
          modifier = Modifier.heightIn(min = 48.dp).testTag("pick_open_lab_${analyzed.fixture.id}"),
          border = BorderStroke(1.dp, colors.border),
        ) {
          Icon(
            imageVector = Icons.Filled.Science,
            contentDescription = null,
            tint = colors.emeraldBright,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Analyze in Lab",
            style = MaterialTheme.typography.labelLarge,
            color = colors.emeraldBright,
          )
        }

        IconButton(
          onClick = onRemove,
          modifier = Modifier.testTag("remove_pick_${analyzed.fixture.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Remove pick for ${home.name} vs ${away.name}",
            tint = colors.roseLight,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyPicksView(
  onBrowseFixtures: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_picks) else null

  Column(
    modifier = modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceVariant,
      border = BorderStroke(1.dp, colors.border),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AsyncImage(
          model = R.drawable.img_empty_picks,
          contentDescription = "Tactical pitch strategy board illustration",
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(4f / 3f)
              .clip(MaterialTheme.shapes.medium),
        )
        Text(
          text = "No Match Picks Saved",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Lock in Home, Draw, or Away predictions on upcoming fixtures to compare your calls against the Poisson xG model.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textMuted,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onBrowseFixtures,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("empty_picks_browse_button"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = colors.emerald,
              contentColor = colors.onEmerald,
            ),
        ) {
          Text(
            text = "Browse Match Predictions",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

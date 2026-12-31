package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AnalyzedFixture
import com.example.model.FixtureSort
import com.example.model.LeagueFilter
import com.example.model.MatchPick
import com.example.ui.PitchIqUiState
import com.example.ui.components.FormDotsRow
import com.example.ui.components.InsightsMetricStrip
import com.example.ui.components.KpiTile
import com.example.ui.components.PickToggleButton
import com.example.ui.components.ProbabilitySplitBar
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatXg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PitchTheme

@Composable
fun FixturesScreen(
  uiState: PitchIqUiState,
  onSelectLeague: (LeagueFilter) -> Unit,
  onSelectSort: (FixtureSort) -> Unit,
  onTogglePick: (String, MatchPick) -> Unit,
  onOpenInLab: (AnalyzedFixture) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val columns = if (maxWidth >= 720.dp) 2 else 1

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Banner
      item(span = { GridItemSpan(columns) }) {
        HeroAnalyticsBanner(
          fixturesCount = uiState.totalFixturesCount,
          avgXg = uiState.averageExpectedGoals,
        )
      }

      // KPI Summary Strip
      item(span = { GridItemSpan(columns) }) {
        val kpiItems =
          listOf(
            Triple("Model", "Poisson xG", colors.emeraldBright),
            Triple("Fixtures", "${uiState.totalFixturesCount}", MaterialTheme.colorScheme.onBackground),
            Triple("Avg Match xG", formatXg(uiState.averageExpectedGoals), colors.blueLight),
            Triple("Saved Picks", "${uiState.savedPicksCount}", colors.amberLight),
          )
        if (maxWidth >= 640.dp) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            kpiItems.forEach { (label, value, accent) ->
              KpiTile(label = label, value = value, accentColor = accent, modifier = Modifier.weight(1f))
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              KpiTile(label = kpiItems[0].first, value = kpiItems[0].second, accentColor = kpiItems[0].third, modifier = Modifier.weight(1f))
              KpiTile(label = kpiItems[1].first, value = kpiItems[1].second, accentColor = kpiItems[1].third, modifier = Modifier.weight(1f))
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              KpiTile(label = kpiItems[2].first, value = kpiItems[2].second, accentColor = kpiItems[2].third, modifier = Modifier.weight(1f))
              KpiTile(label = kpiItems[3].first, value = kpiItems[3].second, accentColor = kpiItems[3].third, modifier = Modifier.weight(1f))
            }
          }
        }
      }

      // League Filters & Sort Toolbar
      item(span = { GridItemSpan(columns) }) {
        FilterAndSortToolbar(
          selectedLeague = uiState.selectedLeague,
          sortOrder = uiState.sortOrder,
          onSelectLeague = onSelectLeague,
          onSelectSort = onSelectSort,
        )
      }

      // Match Prediction Cards
      items(
        items = uiState.filteredFixtures,
        key = { it.fixture.id },
      ) { analyzed ->
        MatchPredictionCard(
          analyzed = analyzed,
          onTogglePick = { pick -> onTogglePick(analyzed.fixture.id, pick) },
          onOpenInLab = { onOpenInLab(analyzed) },
        )
      }

      // Disclaimer Footer
      item(span = { GridItemSpan(columns) }) {
        Text(
          text = stringResource(R.string.disclaimer_note),
          style = MaterialTheme.typography.bodySmall,
          color = colors.textMuted,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
        )
      }
    }
  }
}

@Composable
private fun HeroAnalyticsBanner(
  fixturesCount: Int,
  avgXg: Double,
) {
  val colors = PitchTheme.colors
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_pitch_hero) else null

  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .heightIn(min = 148.dp, max = 190.dp)
        .clip(MaterialTheme.shapes.large)
        .background(MaterialTheme.colorScheme.surfaceVariant),
  ) {
    AsyncImage(
      model = R.drawable.img_pitch_hero,
      contentDescription = "Night stadium pitch with expected goals analytics grid",
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
    )
    Box(
      modifier =
        Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                  MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                )
            )
          )
    )
    Column(
      modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.emeraldSoft,
        border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.5f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.AutoGraph,
            contentDescription = null,
            tint = colors.emeraldBright,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "BIVARIATE POISSON ENGINE",
            style = MaterialTheme.typography.labelSmall,
            color = colors.emeraldBright,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      Text(
        text = "Matchweek Probabilities & xG",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "$fixturesCount top-flight fixtures modeled • ${formatXg(avgXg)} avg combined xG",
        style = MaterialTheme.typography.bodyMedium,
        color = colors.textSecondary,
      )
    }
  }
}

@Composable
private fun FilterAndSortToolbar(
  selectedLeague: LeagueFilter,
  sortOrder: FixtureSort,
  onSelectLeague: (LeagueFilter) -> Unit,
  onSelectSort: (FixtureSort) -> Unit,
) {
  val colors = PitchTheme.colors
  var sortMenuExpanded by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(LeagueFilter.entries) { league ->
        val isSelected = league == selectedLeague
        FilterChip(
          selected = isSelected,
          onClick = { onSelectLeague(league) },
          modifier = Modifier.heightIn(min = 48.dp).testTag("league_filter_${league.name.lowercase()}"),
          label = {
            Text(
              text = league.displayName,
              style = MaterialTheme.typography.labelLarge,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              labelColor = colors.textMuted,
              selectedContainerColor = colors.emeraldSoft,
              selectedLabelColor = colors.emeraldBright,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = isSelected,
              borderColor = colors.border,
              selectedBorderColor = colors.emerald,
            ),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Upcoming Fixtures",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Box {
        Surface(
          onClick = { sortMenuExpanded = true },
          modifier = Modifier.heightIn(min = 48.dp).testTag("sort_dropdown_button"),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, colors.border),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Sort,
              contentDescription = "Sort fixtures",
              tint = colors.emeraldBright,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = sortOrder.displayName,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
        DropdownMenu(
          expanded = sortMenuExpanded,
          onDismissRequest = { sortMenuExpanded = false },
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          FixtureSort.entries.forEach { option ->
            DropdownMenuItem(
              text = {
                Text(
                  text = option.displayName,
                  color =
                    if (option == sortOrder) colors.emeraldBright
                    else MaterialTheme.colorScheme.onBackground,
                )
              },
              trailingIcon = {
                if (option == sortOrder) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = colors.emeraldBright,
                  )
                }
              },
              onClick = {
                onSelectSort(option)
                sortMenuExpanded = false
              },
              modifier = Modifier.testTag("sort_option_${option.name.lowercase()}"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MatchPredictionCard(
  analyzed: AnalyzedFixture,
  onTogglePick: (MatchPick) -> Unit,
  onOpenInLab: () -> Unit,
) {
  val colors = PitchTheme.colors
  val fixture = analyzed.fixture
  val home = analyzed.homeTeam
  val away = analyzed.awayTeam
  val pred = analyzed.prediction

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("fixture_card_${fixture.id}"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, colors.border),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Meta Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = colors.blueSoft,
        ) {
          Text(
            text = fixture.league.displayName,
            style = MaterialTheme.typography.labelMedium,
            color = colors.blueLight,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "${fixture.kickoff} • ${fixture.venue}",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Teams + xG Centerpiece
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TeamCrestBadge(team = home)
          Text(
            text = home.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          FormDotsRow(recentForm = home.recentForm, teamName = home.name)
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.padding(horizontal = 8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.emeraldSoft,
            border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.35f)),
          ) {
            Text(
              text = "${formatXg(pred.homeXg)} - ${formatXg(pred.awayXg)} xG",
              style = MaterialTheme.typography.labelSmall,
              color = colors.emeraldBright,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          Text(
            text = "VS",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
          )
          val topScore = pred.topScores.firstOrNull()
          if (topScore != null) {
            Text(
              text = "Likely ${topScore.label}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textMuted,
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TeamCrestBadge(team = away)
          Text(
            text = away.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          FormDotsRow(recentForm = away.recentForm, teamName = away.name)
        }
      }

      // 1X2 Probability Split Bar
      ProbabilitySplitBar(
        prediction = pred,
        homeLabel = home.shortCode,
        awayLabel = away.shortCode,
      )

      // Over/Under & BTTS Strip
      InsightsMetricStrip(prediction = pred)

      // User Pick Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PickToggleButton(
          label = "Pick ${home.shortCode}",
          selected = analyzed.userPick == MatchPick.HOME,
          onClick = { onTogglePick(MatchPick.HOME) },
          modifier = Modifier.weight(1f).testTag("pick_home_${fixture.id}"),
        )
        PickToggleButton(
          label = "Pick Draw",
          selected = analyzed.userPick == MatchPick.DRAW,
          onClick = { onTogglePick(MatchPick.DRAW) },
          modifier = Modifier.weight(1f).testTag("pick_draw_${fixture.id}"),
        )
        PickToggleButton(
          label = "Pick ${away.shortCode}",
          selected = analyzed.userPick == MatchPick.AWAY,
          onClick = { onTogglePick(MatchPick.AWAY) },
          modifier = Modifier.weight(1f).testTag("pick_away_${fixture.id}"),
        )
      }

      HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

      // Footer Actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val aiLabel =
          when (pred.recommendedPick) {
            MatchPick.HOME -> "${home.shortCode} Win"
            MatchPick.DRAW -> "Draw"
            MatchPick.AWAY -> "${away.shortCode} Win"
          }
        Text(
          text = "AI Lean: $aiLabel (${pred.confidencePercent}%)",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
          fontWeight = FontWeight.SemiBold,
        )

        TextButton(
          onClick = onOpenInLab,
          modifier = Modifier.heightIn(min = 48.dp).testTag("open_lab_${fixture.id}"),
        ) {
          Text(
            text = "Open in Lab",
            style = MaterialTheme.typography.labelLarge,
            color = colors.emeraldBright,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open ${home.name} vs ${away.name} in Matchup Lab",
            tint = colors.emeraldBright,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

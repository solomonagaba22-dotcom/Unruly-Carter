package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Team
import com.example.ui.LabState
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.PitchTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MatchupLabScreen(
  labState: LabState,
  allTeams: List<Team>,
  onSelectHomeTeam: (Team) -> Unit,
  onSelectAwayTeam: (Team) -> Unit,
  onHomeAttackChange: (Int) -> Unit,
  onHomeDefenseChange: (Int) -> Unit,
  onHomeFormChange: (Int) -> Unit,
  onAwayAttackChange: (Int) -> Unit,
  onAwayDefenseChange: (Int) -> Unit,
  onAwayFormChange: (Int) -> Unit,
  onHomeAdvantageChange: (Double) -> Unit,
  onSelectMatrixCell: (Int, Int) -> Unit,
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isSideBySide = maxWidth >= 860.dp

    if (isSideBySide) {
      Row(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
      ) {
        TacticalControlsPanel(
          labState = labState,
          allTeams = allTeams,
          onSelectHomeTeam = onSelectHomeTeam,
          onSelectAwayTeam = onSelectAwayTeam,
          onHomeAttackChange = onHomeAttackChange,
          onHomeDefenseChange = onHomeDefenseChange,
          onHomeFormChange = onHomeFormChange,
          onAwayAttackChange = onAwayAttackChange,
          onAwayDefenseChange = onAwayDefenseChange,
          onAwayFormChange = onAwayFormChange,
          onHomeAdvantageChange = onHomeAdvantageChange,
          onResetDefaults = onResetDefaults,
          modifier = Modifier.weight(1f),
        )
        SimulationOutputPanel(
          labState = labState,
          onSelectMatrixCell = onSelectMatrixCell,
          modifier = Modifier.weight(1.05f),
        )
      }
    } else {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        SimulationOutputPanel(
          labState = labState,
          onSelectMatrixCell = onSelectMatrixCell,
          modifier = Modifier.fillMaxWidth(),
        )
        TacticalControlsPanel(
          labState = labState,
          allTeams = allTeams,
          onSelectHomeTeam = onSelectHomeTeam,
          onSelectAwayTeam = onSelectAwayTeam,
          onHomeAttackChange = onHomeAttackChange,
          onHomeDefenseChange = onHomeDefenseChange,
          onHomeFormChange = onHomeFormChange,
          onAwayAttackChange = onAwayAttackChange,
          onAwayDefenseChange = onAwayDefenseChange,
          onAwayFormChange = onAwayFormChange,
          onHomeAdvantageChange = onHomeAdvantageChange,
          onResetDefaults = onResetDefaults,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun TacticalControlsPanel(
  labState: LabState,
  allTeams: List<Team>,
  onSelectHomeTeam: (Team) -> Unit,
  onSelectAwayTeam: (Team) -> Unit,
  onHomeAttackChange: (Int) -> Unit,
  onHomeDefenseChange: (Int) -> Unit,
  onHomeFormChange: (Int) -> Unit,
  onAwayAttackChange: (Int) -> Unit,
  onAwayDefenseChange: (Int) -> Unit,
  onAwayFormChange: (Int) -> Unit,
  onHomeAdvantageChange: (Double) -> Unit,
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = PitchTheme.colors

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
          text = "Tactical Adjustments",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        TextButton(
          onClick = onResetDefaults,
          modifier = Modifier.heightIn(min = 48.dp).testTag("lab_reset_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = "Reset club ratings",
            tint = colors.emeraldBright,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Reset",
            style = MaterialTheme.typography.labelLarge,
            color = colors.emeraldBright,
          )
        }
      }

      TeamTacticalControlBox(
        sideTitle = "Home Side",
        sideColor = colors.emeraldBright,
        selectedTeam = labState.homeTeam,
        allTeams = allTeams,
        attack = labState.homeAttack,
        defense = labState.homeDefense,
        form = labState.homeForm,
        onSelectTeam = onSelectHomeTeam,
        onAttackChange = onHomeAttackChange,
        onDefenseChange = onHomeDefenseChange,
        onFormChange = onHomeFormChange,
        testTagPrefix = "lab_home",
      )

      TeamTacticalControlBox(
        sideTitle = "Away Side",
        sideColor = colors.blueLight,
        selectedTeam = labState.awayTeam,
        allTeams = allTeams,
        attack = labState.awayAttack,
        defense = labState.awayDefense,
        form = labState.awayForm,
        onSelectTeam = onSelectAwayTeam,
        onAttackChange = onAwayAttackChange,
        onDefenseChange = onAwayDefenseChange,
        onFormChange = onAwayFormChange,
        testTagPrefix = "lab_away",
      )

      // Home Crowd / Advantage Slider
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceSubtle,
        border = BorderStroke(1.dp, colors.border),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Home Crowd Advantage",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textSecondary,
            )
            val advLabel =
              if (labState.homeAdvantage <= 0.005) "Neutral Venue"
              else String.format(Locale.US, "+%.2f xG", labState.homeAdvantage)
            Text(
              text = advLabel,
              style = MaterialTheme.typography.labelSmall,
              color = colors.emeraldBright,
              fontWeight = FontWeight.Bold,
            )
          }
          Slider(
            value = labState.homeAdvantage.toFloat(),
            onValueChange = { onHomeAdvantageChange(((it * 100f).roundToInt() / 100.0)) },
            valueRange = 0f..0.50f,
            colors =
              SliderDefaults.colors(
                thumbColor = colors.emerald,
                activeTrackColor = colors.emerald,
                inactiveTrackColor = colors.border,
              ),
            modifier = Modifier.testTag("lab_home_advantage_slider"),
          )
        }
      }
    }
  }
}

@Composable
private fun TeamTacticalControlBox(
  sideTitle: String,
  sideColor: Color,
  selectedTeam: Team,
  allTeams: List<Team>,
  attack: Int,
  defense: Int,
  form: Int,
  onSelectTeam: (Team) -> Unit,
  onAttackChange: (Int) -> Unit,
  onDefenseChange: (Int) -> Unit,
  onFormChange: (Int) -> Unit,
  testTagPrefix: String,
) {
  val colors = PitchTheme.colors
  var menuExpanded by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = colors.surfaceSubtle,
    border = BorderStroke(1.dp, colors.border),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = sideTitle.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = sideColor,
      )

      Box {
        Surface(
          onClick = { menuExpanded = true },
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("${testTagPrefix}_team_select"),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, colors.border),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              TeamCrestBadge(team = selectedTeam, size = 32.dp)
              Text(
                text = selectedTeam.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
            Icon(
              imageVector = Icons.Filled.ArrowDropDown,
              contentDescription = "Select $sideTitle club",
              tint = colors.textMuted,
            )
          }
        }
        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false },
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          allTeams.forEach { team ->
            DropdownMenuItem(
              text = {
                Text(
                  text = "${team.shortCode} • ${team.name}",
                  color =
                    if (team.id == selectedTeam.id) colors.emeraldBright
                    else MaterialTheme.colorScheme.onBackground,
                )
              },
              onClick = {
                onSelectTeam(team)
                menuExpanded = false
              },
            )
          }
        }
      }

      RatingSliderRow(
        label = "Attack Rating",
        value = attack,
        range = 50f..98f,
        accent = sideColor,
        onValueChange = onAttackChange,
        testTag = "${testTagPrefix}_attack_slider",
      )
      RatingSliderRow(
        label = "Defense Rating",
        value = defense,
        range = 50f..98f,
        accent = sideColor,
        onValueChange = onDefenseChange,
        testTag = "${testTagPrefix}_defense_slider",
      )
      RatingSliderRow(
        label = "Recent Form",
        value = form,
        range = 10f..100f,
        accent = sideColor,
        onValueChange = onFormChange,
        testTag = "${testTagPrefix}_form_slider",
      )
    }
  }
}

@Composable
private fun RatingSliderRow(
  label: String,
  value: Int,
  range: ClosedFloatingPointRange<Float>,
  accent: Color,
  onValueChange: (Int) -> Unit,
  testTag: String,
) {
  val colors = PitchTheme.colors
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textMuted,
      )
      Text(
        text = "$value",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
      )
    }
    Slider(
      value = value.toFloat(),
      onValueChange = { onValueChange(it.roundToInt()) },
      valueRange = range,
      colors =
        SliderDefaults.colors(
          thumbColor = accent,
          activeTrackColor = accent,
          inactiveTrackColor = colors.border,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

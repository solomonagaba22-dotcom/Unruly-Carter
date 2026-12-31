package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PitchIqViewModel
import com.example.ui.PitchTab
import com.example.ui.screens.FixturesScreen
import com.example.ui.screens.MatchupLabScreen
import com.example.ui.screens.MyPicksScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PitchBg
import com.example.ui.theme.PitchIqTheme
import com.example.ui.theme.PitchTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(PitchBg.toArgb()),
      navigationBarStyle = SystemBarStyle.dark(PitchBg.toArgb()),
    )
    setContent {
      PitchIqTheme {
        PitchIqApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PitchIqApp(viewModel: PitchIqViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val colors = PitchTheme.colors

  BackHandler(enabled = uiState.activeTab != PitchTab.FIXTURES) {
    viewModel.selectTab(PitchTab.FIXTURES)
  }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        Column {
          TopAppBar(
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                titleContentColor = MaterialTheme.colorScheme.onBackground,
              ),
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(34.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(
                        Brush.linearGradient(
                          colors = listOf(colors.emerald, colors.emeraldBright)
                        )
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "IQ",
                    style =
                      MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily
                      ),
                    color = colors.onEmerald,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }
                Column {
                  Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                  )
                }
              }
            },
          )
          HorizontalDivider(color = colors.borderSubtle)
        }
      },
      bottomBar = {
        if (!useNavigationRail) {
          Column {
            HorizontalDivider(color = colors.borderSubtle)
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              PitchNavigationItems(
                activeTab = uiState.activeTab,
                savedPicksCount = uiState.savedPicksCount,
                onSelectTab = viewModel::selectTab,
                isRail = false,
                onRenderBarItem = { tab, selected, icon, label ->
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    icon = icon,
                    label = label,
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onEmerald,
                        selectedTextColor = colors.emeraldBright,
                        indicatorColor = colors.emerald,
                        unselectedIconColor = colors.textMuted,
                        unselectedTextColor = colors.textMuted,
                      ),
                  )
                },
                onRenderRailItem = { _, _, _, _ -> },
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding)
      ) {
        if (useNavigationRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Spacer(modifier = Modifier.size(12.dp))
            PitchNavigationItems(
              activeTab = uiState.activeTab,
              savedPicksCount = uiState.savedPicksCount,
              onSelectTab = viewModel::selectTab,
              isRail = true,
              onRenderBarItem = { _, _, _, _ -> },
              onRenderRailItem = { tab, selected, icon, label ->
                NavigationRailItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(tab) },
                  icon = icon,
                  label = label,
                  modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = colors.onEmerald,
                      selectedTextColor = colors.emeraldBright,
                      indicatorColor = colors.emerald,
                      unselectedIconColor = colors.textMuted,
                      unselectedTextColor = colors.textMuted,
                    ),
                )
              },
            )
          }
          Box(
            modifier =
              Modifier.fillMaxHeight().width(1.dp).background(colors.borderSubtle)
          )
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          when (uiState.activeTab) {
            PitchTab.FIXTURES ->
              FixturesScreen(
                uiState = uiState,
                onSelectLeague = viewModel::selectLeague,
                onSelectSort = viewModel::selectSort,
                onTogglePick = viewModel::togglePick,
                onOpenInLab = viewModel::openFixtureInLab,
              )
            PitchTab.LAB ->
              MatchupLabScreen(
                labState = uiState.labState,
                allTeams = uiState.allTeams,
                onSelectHomeTeam = viewModel::selectLabHomeTeam,
                onSelectAwayTeam = viewModel::selectLabAwayTeam,
                onHomeAttackChange = viewModel::updateHomeAttack,
                onHomeDefenseChange = viewModel::updateHomeDefense,
                onHomeFormChange = viewModel::updateHomeForm,
                onAwayAttackChange = viewModel::updateAwayAttack,
                onAwayDefenseChange = viewModel::updateAwayDefense,
                onAwayFormChange = viewModel::updateAwayForm,
                onHomeAdvantageChange = viewModel::updateHomeAdvantage,
                onSelectMatrixCell = viewModel::selectMatrixCell,
                onResetDefaults = viewModel::resetLabToTeamDefaults,
              )
            PitchTab.MY_PICKS ->
              MyPicksScreen(
                savedPicks = uiState.savedPickFixtures,
                onRemovePick = viewModel::removePick,
                onClearAll = viewModel::clearAllPicks,
                onOpenInLab = viewModel::openFixtureInLab,
                onBrowseFixtures = { viewModel.selectTab(PitchTab.FIXTURES) },
              )
          }
        }
      }
    }
  }
}

@Composable
private fun PitchNavigationItems(
  activeTab: PitchTab,
  savedPicksCount: Int,
  onSelectTab: (PitchTab) -> Unit,
  isRail: Boolean,
  onRenderBarItem: @Composable (PitchTab, Boolean, @Composable () -> Unit, @Composable () -> Unit) -> Unit,
  onRenderRailItem: @Composable (PitchTab, Boolean, @Composable () -> Unit, @Composable () -> Unit) -> Unit,
) {
  val colors = PitchTheme.colors
  val tabs =
    listOf(
      Triple(PitchTab.FIXTURES, stringResource(R.string.nav_fixtures), Icons.Filled.SportsSoccer to Icons.Outlined.SportsSoccer),
      Triple(PitchTab.LAB, stringResource(R.string.nav_lab), Icons.Filled.Science to Icons.Outlined.Science),
      Triple(PitchTab.MY_PICKS, stringResource(R.string.nav_picks), Icons.Filled.Bookmark to Icons.Outlined.BookmarkBorder),
    )

  tabs.forEach { (tab, labelText, icons) ->
    val selected = activeTab == tab
    val iconComposable: @Composable () -> Unit = {
      val vec = if (selected) icons.first else icons.second
      if (tab == PitchTab.MY_PICKS && savedPicksCount > 0) {
        BadgedBox(
          badge = {
            Badge(
              containerColor = colors.amber,
              contentColor = colors.onEmerald,
            ) {
              Text(text = "$savedPicksCount")
            }
          }
        ) {
          Icon(imageVector = vec, contentDescription = labelText)
        }
      } else {
        Icon(imageVector = vec, contentDescription = labelText)
      }
    }
    val labelComposable: @Composable () -> Unit = {
      Text(text = labelText, maxLines = 1)
    }

    if (isRail) {
      onRenderRailItem(tab, selected, iconComposable, labelComposable)
    } else {
      onRenderBarItem(tab, selected, iconComposable, labelComposable)
    }
  }
}

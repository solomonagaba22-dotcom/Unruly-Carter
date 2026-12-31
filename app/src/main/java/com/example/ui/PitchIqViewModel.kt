package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PicksRepository
import com.example.data.SoccerCatalog
import com.example.domain.PoissonPredictor
import com.example.model.AnalyzedFixture
import com.example.model.FixtureSort
import com.example.model.LeagueFilter
import com.example.model.MatchPick
import com.example.model.PredictionResult
import com.example.model.Team
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PitchTab {
  FIXTURES,
  LAB,
  MY_PICKS,
}

data class LabState(
  val homeTeam: Team = SoccerCatalog.getTeam("ARS"),
  val awayTeam: Team = SoccerCatalog.getTeam("MCI"),
  val homeAttack: Int = 87,
  val homeDefense: Int = 86,
  val homeForm: Int = 82,
  val awayAttack: Int = 89,
  val awayDefense: Int = 84,
  val awayForm: Int = 78,
  val homeAdvantage: Double = 0.25,
  val selectedMatrixCell: Pair<Int, Int>? = null,
) {
  val prediction: PredictionResult
    get() =
      PoissonPredictor.predict(
        homeAttack = homeAttack,
        homeDefense = homeDefense,
        homeForm = homeForm,
        awayAttack = awayAttack,
        awayDefense = awayDefense,
        awayForm = awayForm,
        homeAdvantage = homeAdvantage,
      )
}

data class PitchIqUiState(
  val activeTab: PitchTab = PitchTab.FIXTURES,
  val selectedLeague: LeagueFilter = LeagueFilter.ALL,
  val sortOrder: FixtureSort = FixtureSort.FEATURED,
  val allTeams: List<Team> = SoccerCatalog.teams,
  val filteredFixtures: List<AnalyzedFixture> = emptyList(),
  val savedPickFixtures: List<AnalyzedFixture> = emptyList(),
  val totalFixturesCount: Int = 0,
  val averageExpectedGoals: Double = 0.0,
  val savedPicksCount: Int = 0,
  val labState: LabState = LabState(),
)

private data class FilterNavState(
  val activeTab: PitchTab = PitchTab.FIXTURES,
  val selectedLeague: LeagueFilter = LeagueFilter.ALL,
  val sortOrder: FixtureSort = FixtureSort.FEATURED,
)

class PitchIqViewModel(application: Application) : AndroidViewModel(application) {

  private val picksRepository = PicksRepository(application.applicationContext)

  private val filterNavState = MutableStateFlow(FilterNavState())
  private val labStateFlow = MutableStateFlow(LabState())

  val uiState: StateFlow<PitchIqUiState> =
    combine(
      filterNavState,
      labStateFlow,
      picksRepository.userPicksFlow,
    ) { nav, lab, picksMap ->
      val allAnalyzed =
        SoccerCatalog.fixtures.map { fixture ->
          val home = SoccerCatalog.getTeam(fixture.homeTeamId)
          val away = SoccerCatalog.getTeam(fixture.awayTeamId)
          val prediction =
            PoissonPredictor.predict(
              homeAttack = home.attack,
              homeDefense = home.defense,
              homeForm = home.form,
              awayAttack = away.attack,
              awayDefense = away.defense,
              awayForm = away.form,
              homeAdvantage = fixture.homeAdvantage,
            )
          AnalyzedFixture(
            fixture = fixture,
            homeTeam = home,
            awayTeam = away,
            prediction = prediction,
            userPick = picksMap[fixture.id],
          )
        }

      val leagueFiltered =
        if (nav.selectedLeague == LeagueFilter.ALL) {
          allAnalyzed
        } else {
          allAnalyzed.filter { it.fixture.league == nav.selectedLeague }
        }

      val sorted =
        when (nav.sortOrder) {
          FixtureSort.FEATURED -> leagueFiltered
          FixtureSort.HIGHEST_CONFIDENCE ->
            leagueFiltered.sortedByDescending { it.prediction.confidencePercent }
          FixtureSort.HIGHEST_XG ->
            leagueFiltered.sortedByDescending { it.prediction.totalXg }
        }

      val avgXg =
        if (allAnalyzed.isNotEmpty()) {
          allAnalyzed.sumOf { it.prediction.totalXg } / allAnalyzed.size
        } else {
          0.0
        }

      val savedPicks = allAnalyzed.filter { it.userPick != null }

      PitchIqUiState(
        activeTab = nav.activeTab,
        selectedLeague = nav.selectedLeague,
        sortOrder = nav.sortOrder,
        allTeams = SoccerCatalog.teams,
        filteredFixtures = sorted,
        savedPickFixtures = savedPicks,
        totalFixturesCount = allAnalyzed.size,
        averageExpectedGoals = avgXg,
        savedPicksCount = savedPicks.size,
        labState = lab,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = PitchIqUiState(),
    )

  fun selectTab(tab: PitchTab) {
    filterNavState.update { it.copy(activeTab = tab) }
  }

  fun selectLeague(league: LeagueFilter) {
    filterNavState.update { it.copy(selectedLeague = league) }
  }

  fun selectSort(sort: FixtureSort) {
    filterNavState.update { it.copy(sortOrder = sort) }
  }

  fun togglePick(fixtureId: String, pick: MatchPick) {
    viewModelScope.launch { picksRepository.togglePick(fixtureId, pick) }
  }

  fun removePick(fixtureId: String) {
    viewModelScope.launch { picksRepository.removePick(fixtureId) }
  }

  fun clearAllPicks() {
    viewModelScope.launch { picksRepository.clearAllPicks() }
  }

  fun openFixtureInLab(analyzed: AnalyzedFixture) {
    labStateFlow.value =
      LabState(
        homeTeam = analyzed.homeTeam,
        awayTeam = analyzed.awayTeam,
        homeAttack = analyzed.homeTeam.attack,
        homeDefense = analyzed.homeTeam.defense,
        homeForm = analyzed.homeTeam.form,
        awayAttack = analyzed.awayTeam.attack,
        awayDefense = analyzed.awayTeam.defense,
        awayForm = analyzed.awayTeam.form,
        homeAdvantage = analyzed.fixture.homeAdvantage,
        selectedMatrixCell = null,
      )
    filterNavState.update { it.copy(activeTab = PitchTab.LAB) }
  }

  fun selectLabHomeTeam(team: Team) {
    labStateFlow.update {
      it.copy(
        homeTeam = team,
        homeAttack = team.attack,
        homeDefense = team.defense,
        homeForm = team.form,
        selectedMatrixCell = null,
      )
    }
  }

  fun selectLabAwayTeam(team: Team) {
    labStateFlow.update {
      it.copy(
        awayTeam = team,
        awayAttack = team.attack,
        awayDefense = team.defense,
        awayForm = team.form,
        selectedMatrixCell = null,
      )
    }
  }

  fun updateHomeAttack(value: Int) {
    labStateFlow.update { it.copy(homeAttack = value) }
  }

  fun updateHomeDefense(value: Int) {
    labStateFlow.update { it.copy(homeDefense = value) }
  }

  fun updateHomeForm(value: Int) {
    labStateFlow.update { it.copy(homeForm = value) }
  }

  fun updateAwayAttack(value: Int) {
    labStateFlow.update { it.copy(awayAttack = value) }
  }

  fun updateAwayDefense(value: Int) {
    labStateFlow.update { it.copy(awayDefense = value) }
  }

  fun updateAwayForm(value: Int) {
    labStateFlow.update { it.copy(awayForm = value) }
  }

  fun updateHomeAdvantage(value: Double) {
    labStateFlow.update { it.copy(homeAdvantage = value) }
  }

  fun selectMatrixCell(homeGoals: Int, awayGoals: Int) {
    labStateFlow.update { current ->
      val target = homeGoals to awayGoals
      val next = if (current.selectedMatrixCell == target) null else target
      current.copy(selectedMatrixCell = next)
    }
  }

  fun resetLabToTeamDefaults() {
    labStateFlow.update { current ->
      current.copy(
        homeAttack = current.homeTeam.attack,
        homeDefense = current.homeTeam.defense,
        homeForm = current.homeTeam.form,
        awayAttack = current.awayTeam.attack,
        awayDefense = current.awayTeam.defense,
        awayForm = current.awayTeam.form,
        homeAdvantage = 0.25,
        selectedMatrixCell = null,
      )
    }
  }
}

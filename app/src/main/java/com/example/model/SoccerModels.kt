package com.example.model

enum class FormResult(val code: String) {
  W("W"),
  D("D"),
  L("L"),
}

enum class MatchPick(val label: String, val shortLabel: String) {
  HOME("Home Win", "1"),
  DRAW("Draw", "X"),
  AWAY("Away Win", "2"),
}

enum class LeagueFilter(val displayName: String) {
  ALL("All Leagues"),
  PREMIER_LEAGUE("Premier League"),
  CHAMPIONS_LEAGUE("Champions League"),
  LA_LIGA("La Liga"),
  SERIE_A("Serie A"),
}

enum class FixtureSort(val displayName: String) {
  FEATURED("Featured"),
  HIGHEST_CONFIDENCE("Highest AI Confidence"),
  HIGHEST_XG("Highest Expected Goals"),
}

data class Team(
  val id: String,
  val name: String,
  val shortCode: String,
  val colorHex: Long,
  val league: LeagueFilter,
  val attack: Int,
  val defense: Int,
  val form: Int,
  val recentForm: List<FormResult>,
)

data class Fixture(
  val id: String,
  val league: LeagueFilter,
  val kickoff: String,
  val venue: String,
  val homeTeamId: String,
  val awayTeamId: String,
  val homeAdvantage: Double = 0.25,
)

data class ScoreProbability(
  val homeGoals: Int,
  val awayGoals: Int,
  val probability: Double,
) {
  val label: String
    get() = "$homeGoals - $awayGoals"
}

data class PredictionResult(
  val homeXg: Double,
  val awayXg: Double,
  val homeWinProb: Double,
  val drawProb: Double,
  val awayWinProb: Double,
  val over25Prob: Double,
  val under25Prob: Double,
  val bttsProb: Double,
  val scoreMatrix: List<List<Double>>,
  val topScores: List<ScoreProbability>,
  val recommendedPick: MatchPick,
  val confidencePercent: Int,
) {
  val totalXg: Double
    get() = homeXg + awayXg
}

data class AnalyzedFixture(
  val fixture: Fixture,
  val homeTeam: Team,
  val awayTeam: Team,
  val prediction: PredictionResult,
  val userPick: MatchPick?,
)

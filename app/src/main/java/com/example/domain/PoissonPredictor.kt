package com.example.domain

import com.example.model.MatchPick
import com.example.model.PredictionResult
import com.example.model.ScoreProbability
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Bivariate Poisson goal expectation and exact score probability model.
 * Uses team attack/defense strength relative to an 80-rated baseline,
 * recent form weighting, home advantage xG boost, and subtle Dixon-Coles
 * low-score correlation adjustment.
 */
object PoissonPredictor {

  private const val MAX_EVALUATED_GOALS = 8
  private const val DISPLAY_MATRIX_SIZE = 5 // 0..4 goals per side
  private const val BASE_LEAGUE_XG = 1.28
  private const val DIXON_COLES_RHO = -0.05

  fun predict(
    homeAttack: Int,
    homeDefense: Int,
    homeForm: Int,
    awayAttack: Int,
    awayDefense: Int,
    awayForm: Int,
    homeAdvantage: Double = 0.25,
  ): PredictionResult {
    val homeAttFactor = homeAttack.coerceIn(40, 99) / 80.0
    val awayDefFactor = 80.0 / awayDefense.coerceIn(40, 99)
    val homeFormMultiplier = 1.0 + (homeForm.coerceIn(10, 100) - 70.0) * 0.0028

    val awayAttFactor = awayAttack.coerceIn(40, 99) / 80.0
    val homeDefFactor = 80.0 / homeDefense.coerceIn(40, 99)
    val awayFormMultiplier = 1.0 + (awayForm.coerceIn(10, 100) - 70.0) * 0.0028

    val homeXg =
      (BASE_LEAGUE_XG * homeAttFactor * awayDefFactor * homeFormMultiplier + homeAdvantage)
        .coerceIn(0.30, 4.20)
    val awayXg =
      (BASE_LEAGUE_XG * awayAttFactor * homeDefFactor * awayFormMultiplier)
        .coerceIn(0.28, 3.90)

    val rawMatrix =
      Array(MAX_EVALUATED_GOALS + 1) { h ->
        DoubleArray(MAX_EVALUATED_GOALS + 1) { a ->
          val baseProb = poissonPmf(h, homeXg) * poissonPmf(a, awayXg)
          baseProb * lowScoreTau(h, a, homeXg, awayXg)
        }
      }

    var totalMass = 0.0
    for (h in 0..MAX_EVALUATED_GOALS) {
      for (a in 0..MAX_EVALUATED_GOALS) {
        totalMass += rawMatrix[h][a]
      }
    }

    var homeWin = 0.0
    var draw = 0.0
    var awayWin = 0.0
    var over25 = 0.0
    var btts = 0.0

    val allScoreProbs = mutableListOf<ScoreProbability>()

    for (h in 0..MAX_EVALUATED_GOALS) {
      for (a in 0..MAX_EVALUATED_GOALS) {
        val p = if (totalMass > 0.0) rawMatrix[h][a] / totalMass else 0.0
        when {
          h > a -> homeWin += p
          h == a -> draw += p
          else -> awayWin += p
        }
        if (h + a >= 3) over25 += p
        if (h >= 1 && a >= 1) btts += p
        if (h < DISPLAY_MATRIX_SIZE && a < DISPLAY_MATRIX_SIZE) {
          allScoreProbs.add(ScoreProbability(homeGoals = h, awayGoals = a, probability = p))
        }
      }
    }

    val displayMatrix =
      List(DISPLAY_MATRIX_SIZE) { h ->
        List(DISPLAY_MATRIX_SIZE) { a ->
          if (totalMass > 0.0) rawMatrix[h][a] / totalMass else 0.0
        }
      }

    val topScores = allScoreProbs.sortedByDescending { it.probability }.take(4)

    val recommendedPick =
      when {
        homeWin >= draw && homeWin >= awayWin -> MatchPick.HOME
        awayWin >= homeWin && awayWin >= draw -> MatchPick.AWAY
        else -> MatchPick.DRAW
      }
    val maxProb = maxOf(homeWin, draw, awayWin)

    return PredictionResult(
      homeXg = homeXg,
      awayXg = awayXg,
      homeWinProb = homeWin,
      drawProb = draw,
      awayWinProb = awayWin,
      over25Prob = over25,
      under25Prob = (1.0 - over25).coerceIn(0.0, 1.0),
      bttsProb = btts,
      scoreMatrix = displayMatrix,
      topScores = topScores,
      recommendedPick = recommendedPick,
      confidencePercent = (maxProb * 100.0).roundToInt(),
    )
  }

  private fun poissonPmf(k: Int, lambda: Double): Double {
    var factorial = 1.0
    for (i in 2..k) factorial *= i
    return (lambda.pow(k) * exp(-lambda)) / factorial
  }

  private fun lowScoreTau(h: Int, a: Int, lambdaH: Double, lambdaA: Double): Double {
    return when {
      h == 0 && a == 0 -> (1.0 - lambdaH * lambdaA * DIXON_COLES_RHO).coerceAtLeast(0.5)
      h == 0 && a == 1 -> (1.0 + lambdaH * DIXON_COLES_RHO).coerceAtLeast(0.5)
      h == 1 && a == 0 -> (1.0 + lambdaA * DIXON_COLES_RHO).coerceAtLeast(0.5)
      h == 1 && a == 1 -> (1.0 - DIXON_COLES_RHO).coerceAtLeast(0.5)
      else -> 1.0
    }
  }
}

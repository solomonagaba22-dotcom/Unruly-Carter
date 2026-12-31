package com.example

import com.example.domain.PoissonPredictor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PoissonPredictorTest {

  @Test
  fun probabilitiesSumToOneAndMatrixDimensionsMatch() {
    val result =
      PoissonPredictor.predict(
        homeAttack = 87,
        homeDefense = 86,
        homeForm = 82,
        awayAttack = 89,
        awayDefense = 84,
        awayForm = 78,
        homeAdvantage = 0.25,
      )

    val outcomeSum = result.homeWinProb + result.drawProb + result.awayWinProb
    assertEquals(1.0, outcomeSum, 0.0001)
    assertEquals(1.0, result.over25Prob + result.under25Prob, 0.0001)
    assertEquals(5, result.scoreMatrix.size)
    assertTrue(result.scoreMatrix.all { it.size == 5 })
    assertEquals(4, result.topScores.size)
  }

  @Test
  fun homeAdvantageIncreasesHomeExpectedGoals() {
    val neutral =
      PoissonPredictor.predict(
        homeAttack = 84,
        homeDefense = 82,
        homeForm = 75,
        awayAttack = 84,
        awayDefense = 82,
        awayForm = 75,
        homeAdvantage = 0.0,
      )
    val boosted =
      PoissonPredictor.predict(
        homeAttack = 84,
        homeDefense = 82,
        homeForm = 75,
        awayAttack = 84,
        awayDefense = 82,
        awayForm = 75,
        homeAdvantage = 0.35,
      )

    assertTrue(boosted.homeXg > neutral.homeXg)
    assertTrue(boosted.homeWinProb > neutral.homeWinProb)
  }
}

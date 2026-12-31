package com.example.data

import com.example.model.Fixture
import com.example.model.FormResult
import com.example.model.FormResult.D
import com.example.model.FormResult.L
import com.example.model.FormResult.W
import com.example.model.LeagueFilter
import com.example.model.Team

object SoccerCatalog {

  val teams: List<Team> =
    listOf(
      Team("ARS", "Arsenal", "ARS", 0xFFEF4444, LeagueFilter.PREMIER_LEAGUE, 87, 86, 82, listOf(W, W, D, W, W)),
      Team("MCI", "Man City", "MCI", 0xFF38BDF8, LeagueFilter.PREMIER_LEAGUE, 89, 84, 78, listOf(W, D, W, W, L)),
      Team("LIV", "Liverpool", "LIV", 0xFFDC2626, LeagueFilter.PREMIER_LEAGUE, 88, 85, 86, listOf(W, W, W, D, W)),
      Team("CHE", "Chelsea", "CHE", 0xFF2563EB, LeagueFilter.PREMIER_LEAGUE, 83, 78, 72, listOf(W, L, W, D, W)),
      Team("MUN", "Man United", "MUN", 0xFFB91C1C, LeagueFilter.PREMIER_LEAGUE, 79, 76, 60, listOf(L, W, D, L, W)),
      Team("AVL", "Aston Villa", "AVL", 0xFF9333EA, LeagueFilter.PREMIER_LEAGUE, 82, 79, 75, listOf(W, D, W, L, W)),
      Team("RMA", "Real Madrid", "RMA", 0xFFE2E8F0, LeagueFilter.LA_LIGA, 91, 84, 84, listOf(W, W, W, L, W)),
      Team("BAR", "Barcelona", "BAR", 0xFF3B82F6, LeagueFilter.LA_LIGA, 90, 81, 82, listOf(W, W, D, W, W)),
      Team("ATM", "Atletico Madrid", "ATM", 0xFFE11D48, LeagueFilter.LA_LIGA, 82, 85, 76, listOf(W, D, W, D, W)),
      Team("ATH", "Athletic Club", "ATH", 0xFFEA580C, LeagueFilter.LA_LIGA, 80, 81, 74, listOf(D, W, W, L, D)),
      Team("INT", "Inter Milan", "INT", 0xFF1D4ED8, LeagueFilter.SERIE_A, 87, 86, 84, listOf(W, W, D, W, W)),
      Team("ACM", "AC Milan", "ACM", 0xFFDC2626, LeagueFilter.SERIE_A, 83, 79, 71, listOf(W, L, D, W, W)),
      Team("JUV", "Juventus", "JUV", 0xFFCBD5E1, LeagueFilter.SERIE_A, 81, 85, 73, listOf(D, W, D, W, D)),
      Team("NAP", "Napoli", "NAP", 0xFF0EA5E9, LeagueFilter.SERIE_A, 84, 82, 79, listOf(W, W, L, W, D)),
      Team("BAY", "Bayern Munich", "BAY", 0xFFEF4444, LeagueFilter.CHAMPIONS_LEAGUE, 90, 82, 83, listOf(W, W, W, D, W)),
      Team("PSG", "Paris SG", "PSG", 0xFF6366F1, LeagueFilter.CHAMPIONS_LEAGUE, 88, 80, 80, listOf(W, D, W, W, W)),
      Team("LEV", "Leverkusen", "LEV", 0xFFF43F5E, LeagueFilter.CHAMPIONS_LEAGUE, 85, 81, 78, listOf(W, W, D, L, W)),
      Team("BVB", "Dortmund", "BVB", 0xFFFACC15, LeagueFilter.CHAMPIONS_LEAGUE, 83, 77, 70, listOf(L, W, W, D, L)),
    )

  private val teamMap: Map<String, Team> = teams.associateBy { it.id }

  fun getTeam(id: String): Team = teamMap[id] ?: teams.first()

  val fixtures: List<Fixture> =
    listOf(
      Fixture("f1", LeagueFilter.PREMIER_LEAGUE, "Sat • 17:30", "Emirates Stadium", "ARS", "MCI", 0.25),
      Fixture("f2", LeagueFilter.CHAMPIONS_LEAGUE, "Tue • 20:00", "Santiago Bernabéu", "RMA", "BAY", 0.28),
      Fixture("f3", LeagueFilter.PREMIER_LEAGUE, "Sun • 16:30", "Anfield", "LIV", "CHE", 0.28),
      Fixture("f4", LeagueFilter.LA_LIGA, "Sat • 20:00", "Camp Nou", "BAR", "ATM", 0.24),
      Fixture("f5", LeagueFilter.SERIE_A, "Sun • 19:45", "San Siro", "INT", "NAP", 0.24),
      Fixture("f6", LeagueFilter.CHAMPIONS_LEAGUE, "Wed • 20:00", "Parc des Princes", "PSG", "LIV", 0.22),
      Fixture("f7", LeagueFilter.PREMIER_LEAGUE, "Sat • 15:00", "Villa Park", "AVL", "MUN", 0.23),
      Fixture("f8", LeagueFilter.SERIE_A, "Sat • 18:00", "Allianz Stadium", "JUV", "ACM", 0.22),
      Fixture("f9", LeagueFilter.LA_LIGA, "Sun • 18:30", "Santiago Bernabéu", "RMA", "ATH", 0.26),
      Fixture("f10", LeagueFilter.CHAMPIONS_LEAGUE, "Wed • 20:00", "BayArena", "LEV", "ARS", 0.20),
      Fixture("f11", LeagueFilter.CHAMPIONS_LEAGUE, "Tue • 20:00", "Signal Iduna Park", "BVB", "BAR", 0.27),
      Fixture("f12", LeagueFilter.PREMIER_LEAGUE, "Sun • 14:00", "Etihad Stadium", "MCI", "AVL", 0.26),
    )
}

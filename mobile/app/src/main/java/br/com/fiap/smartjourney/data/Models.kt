package br.com.fiap.smartjourney.data

// Espelho dos JSONs da API. Campos que a API pode omitir (nulos) são opcionais aqui.

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String, val user: User)
data class User(val id: Int, val name: String, val email: String, val role: String)
data class ErrorResponse(val status: Int, val error: String)

data class Trip(
    val id: Int,
    val company: String,
    val origin: String,
    val destination: String,
    val departureTime: String,
    val delayMinutes: Int,
    val platformId: Int,
    val platformNumber: Int,
    val minutesLeft: Int
)

data class Risk(val score: Int?, val level: String, val factors: List<String>, val recommendation: String)
// turn: START, STRAIGHT, LEFT ou RIGHT
data class RouteStep(val turn: String, val label: String, val distanceM: Int)
data class Route(
    val steps: List<RouteStep>,
    val sectorIds: List<Int>,
    val platformId: Int,
    val distanceM: Int,
    val walkMinutes: Int
)
data class PassengerPosition(
    val inTerminal: Boolean,
    val sectorId: Int?,
    val sectorName: String?,
    val distanceToTerminalM: Int?,
    val source: String
)
data class Notice(val id: Int, val sectorId: Int?, val tripId: Int?, val message: String, val time: String)

data class Journey(
    val ticketCode: String,
    val seat: Int,
    val status: String,
    val passengerName: String,
    val trip: Trip,
    val boardingOpen: Boolean,
    val position: PassengerPosition?,
    val risk: Risk,
    val route: Route?,
    val notices: List<Notice>
)

data class PositionRequest(val inTerminal: Boolean, val sectorId: Int? = null, val distanceToTerminalM: Int? = null)

data class Sector(
    val id: Int, val code: String, val name: String, val entrance: Boolean,
    val mapX: Int, val mapY: Int, val people: Int, val capacity: Int, val occupancyPct: Int
)
data class Platform(
    val id: Int, val number: Int, val sectorId: Int, val mapX: Int, val mapY: Int,
    val people: Int, val capacity: Int, val occupancyPct: Int
)
data class SectorLink(val fromSectorId: Int, val toSectorId: Int, val distanceM: Int)
data class TerminalInfo(val id: Int, val name: String, val city: String, val state: String)
data class TerminalMap(
    val terminal: TerminalInfo,
    val sectors: List<Sector>,
    val links: List<SectorLink>,
    val platforms: List<Platform>
)

data class Departure(val trip: Trip, val tickets: Int, val boarded: Int, val atRisk: Int, val noLocation: Int)
data class PassengerRisk(
    val ticketCode: String, val passengerName: String, val tripId: Int, val destination: String,
    val departureTime: String, val platformNumber: Int, val score: Int, val level: String, val where: String
)
data class NoticeDraft(val sectorId: Int?, val tripId: Int?, val message: String)
data class Recommendation(
    val kind: String, val title: String, val detail: String, val actionLabel: String?,
    val notices: List<NoticeDraft>
)
data class Dashboard(
    val terminalName: String,
    val peopleInTerminal: Int,
    val trackedPassengers: Int,
    val atRiskCount: Int,
    val departures: List<Departure>,
    val atRisk: List<PassengerRisk>,
    val platforms: List<Platform>,
    val recommendations: List<Recommendation>,
    val recentNotices: List<Notice>
)

data class TripUpdateRequest(val platformId: Int?, val delayMinutes: Int?)

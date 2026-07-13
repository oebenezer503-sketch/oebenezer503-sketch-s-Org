package com.example.data

enum class City(val displayName: String) {
    ACCRA("Accra"),
    KUMASI("Kumasi")
}

enum class TransportType(val displayName: String, val iconRes: String) {
    BUS("Bus", "🚌"),
    TROTRO("Trotro", "🚐"),
    TAXI("Taxi", "🚖"),
    OKADA("Okada", "🛺")
}

enum class CrowdLevel(val colorHex: String, val displayName: String) {
    LOW("#4CAF50", "Few passengers"),
    MEDIUM("#FFC107", "Moderate crowd"),
    HIGH("#F44336", "Very crowded")
}

data class Station(
    val id: String,
    val name: String,
    val city: City,
    val distanceMeters: Int,
    val walkingTimeMinutes: Int,
    val availableVehicles: List<TransportType>,
    val crowdLevel: CrowdLevel,
    val safetyRating: Float,
    val vehicleStatus: String, // e.g., "3 Trotros waiting"
    val waitingTimeMinutes: Int,
    val estimatedOccupancy: String, // e.g., "Few seats left"
    val hourlyCrowdPrediction: Map<String, CrowdLevel> = mapOf(
        "06:00" to CrowdLevel.LOW,
        "07:00" to CrowdLevel.MEDIUM,
        "08:00" to CrowdLevel.HIGH,
        "12:00" to CrowdLevel.LOW,
        "17:30" to CrowdLevel.HIGH,
        "20:00" to CrowdLevel.LOW
    )
)

data class FareEstimation(
    val fromStation: String,
    val toStation: String,
    val transportType: TransportType,
    val fareGhs: Double,
    val distanceKm: Double,
    val travelTimeMinutes: Int
)

object TransitDatabase {
    val stations = listOf(
        // Accra Stations
        Station(
            id = "accra_circle",
            name = "Circle (VIP Terminal)",
            city = City.ACCRA,
            distanceMeters = 350,
            walkingTimeMinutes = 5,
            availableVehicles = listOf(TransportType.BUS, TransportType.TROTRO, TransportType.TAXI),
            crowdLevel = CrowdLevel.HIGH,
            safetyRating = 4.2f,
            vehicleStatus = "2 Buses & 4 Trotros waiting",
            waitingTimeMinutes = 3,
            estimatedOccupancy = "Almost Full"
        ),
        Station(
            id = "accra_kaneshie",
            name = "Kaneshie Station",
            city = City.ACCRA,
            distanceMeters = 850,
            walkingTimeMinutes = 11,
            availableVehicles = listOf(TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.MEDIUM,
            safetyRating = 4.5f,
            vehicleStatus = "5 Trotros waiting",
            waitingTimeMinutes = 4,
            estimatedOccupancy = "Many seats available"
        ),
        Station(
            id = "accra_madina",
            name = "Madina Zongo Junction",
            city = City.ACCRA,
            distanceMeters = 1200,
            walkingTimeMinutes = 15,
            availableVehicles = listOf(TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.HIGH,
            safetyRating = 3.9f,
            vehicleStatus = "1 Trotro, Okada active",
            waitingTimeMinutes = 8,
            estimatedOccupancy = "Standing room only"
        ),
        Station(
            id = "accra_37",
            name = "37 Military Station",
            city = City.ACCRA,
            distanceMeters = 400,
            walkingTimeMinutes = 6,
            availableVehicles = listOf(TransportType.BUS, TransportType.TROTRO, TransportType.TAXI),
            crowdLevel = CrowdLevel.LOW,
            safetyRating = 4.8f,
            vehicleStatus = "Buses every 5 min",
            waitingTimeMinutes = 2,
            estimatedOccupancy = "Spacious"
        ),
        Station(
            id = "accra_central",
            name = "Accra Central Market",
            city = City.ACCRA,
            distanceMeters = 1500,
            walkingTimeMinutes = 18,
            availableVehicles = listOf(TransportType.BUS, TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.HIGH,
            safetyRating = 4.0f,
            vehicleStatus = "Trotros departing constantly",
            waitingTimeMinutes = 5,
            estimatedOccupancy = "Few seats left"
        ),

        // Kumasi Stations
        Station(
            id = "kumasi_kejetia",
            name = "Kejetia Terminal (New)",
            city = City.KUMASI,
            distanceMeters = 250,
            walkingTimeMinutes = 3,
            availableVehicles = listOf(TransportType.BUS, TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.HIGH,
            safetyRating = 4.6f,
            vehicleStatus = "8 Trotros, 3 Buses waiting",
            waitingTimeMinutes = 2,
            estimatedOccupancy = "Few seats left"
        ),
        Station(
            id = "kumasi_knust",
            name = "KNUST Tech Junction",
            city = City.KUMASI,
            distanceMeters = 350,
            walkingTimeMinutes = 5,
            availableVehicles = listOf(TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.MEDIUM,
            safetyRating = 4.7f,
            vehicleStatus = "3 Trotros waiting",
            waitingTimeMinutes = 4,
            estimatedOccupancy = "Many seats available"
        ),
        Station(
            id = "kumasi_adum",
            name = "Adum Station",
            city = City.KUMASI,
            distanceMeters = 700,
            walkingTimeMinutes = 9,
            availableVehicles = listOf(TransportType.TROTRO, TransportType.TAXI),
            crowdLevel = CrowdLevel.LOW,
            safetyRating = 4.3f,
            vehicleStatus = "2 Trotros active",
            waitingTimeMinutes = 6,
            estimatedOccupancy = "Spacious"
        ),
        Station(
            id = "kumasi_sofoline",
            name = "Sofoline Terminal",
            city = City.KUMASI,
            distanceMeters = 1100,
            walkingTimeMinutes = 14,
            availableVehicles = listOf(TransportType.BUS, TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.MEDIUM,
            safetyRating = 4.4f,
            vehicleStatus = "1 Bus, 3 Trotros waiting",
            waitingTimeMinutes = 5,
            estimatedOccupancy = "Few seats left"
        ),
        Station(
            id = "kumasi_bantama",
            name = "Bantama High Street",
            city = City.KUMASI,
            distanceMeters = 550,
            walkingTimeMinutes = 7,
            availableVehicles = listOf(TransportType.TROTRO, TransportType.TAXI, TransportType.OKADA),
            crowdLevel = CrowdLevel.LOW,
            safetyRating = 4.5f,
            vehicleStatus = "Okadas active",
            waitingTimeMinutes = 3,
            estimatedOccupancy = "Spacious"
        )
    )

    // Route Fare Matrix
    val fares = listOf(
        // Accra Routes
        createFareList("Circle (VIP Terminal)", "Madina Zongo Junction", 12.5, 25),
        createFareList("Circle (VIP Terminal)", "Kaneshie Station", 5.2, 12),
        createFareList("Circle (VIP Terminal)", "37 Military Station", 4.1, 10),
        createFareList("Circle (VIP Terminal)", "Accra Central Market", 3.8, 11),
        createFareList("Kaneshie Station", "Madina Zongo Junction", 16.2, 35),
        createFareList("37 Military Station", "Madina Zongo Junction", 9.8, 20),
        createFareList("Kaneshie Station", "Accra Central Market", 4.5, 13),

        // Kumasi Routes
        createFareList("Kejetia Terminal (New)", "KNUST Tech Junction", 7.2, 15),
        createFareList("Kejetia Terminal (New)", "Adum Station", 1.8, 6),
        createFareList("Kejetia Terminal (New)", "Sofoline Terminal", 4.5, 11),
        createFareList("Kejetia Terminal (New)", "Bantama High Street", 2.3, 8),
        createFareList("KNUST Tech Junction", "Sofoline Terminal", 11.2, 28),
        createFareList("KNUST Tech Junction", "Adum Station", 6.8, 16),
        createFareList("Bantama High Street", "KNUST Tech Junction", 9.1, 22)
    ).flatten()

    private fun createFareList(from: String, to: String, dist: Double, timeMin: Int): List<FareEstimation> {
        return listOf(
            // Trotro is standard, Okada is fast but pricey, Taxi is premium, Bus is economical
            FareEstimation(from, to, TransportType.TROTRO, Math.round(dist * 1.1 + 3.0) * 1.0, dist, timeMin),
            FareEstimation(from, to, TransportType.BUS, Math.round(dist * 0.8 + 2.0) * 1.0, dist, (timeMin * 1.2).toInt()),
            FareEstimation(from, to, TransportType.OKADA, Math.round(dist * 2.0 + 5.0) * 1.0, dist, (timeMin * 0.7).toInt()),
            FareEstimation(from, to, TransportType.TAXI, Math.round(dist * 3.5 + 10.0) * 1.0, dist, (timeMin * 0.9).toInt()),
            
            // Return routes
            FareEstimation(to, from, TransportType.TROTRO, Math.round(dist * 1.1 + 3.0) * 1.0, dist, timeMin),
            FareEstimation(to, from, TransportType.BUS, Math.round(dist * 0.8 + 2.0) * 1.0, dist, (timeMin * 1.2).toInt()),
            FareEstimation(to, from, TransportType.OKADA, Math.round(dist * 2.0 + 5.0) * 1.0, dist, (timeMin * 0.7).toInt()),
            FareEstimation(to, from, TransportType.TAXI, Math.round(dist * 3.5 + 10.0) * 1.0, dist, (timeMin * 0.9).toInt())
        )
    }

    fun getEstimatedFare(from: String, to: String, type: TransportType): FareEstimation? {
        return fares.firstOrNull { 
            (it.fromStation.equals(from, ignoreCase = true) && it.toStation.equals(to, ignoreCase = true) && it.transportType == type)
        }
    }
}

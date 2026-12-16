package com.lalampah.display.data.model

import com.lalampah.display.R

object DummyTransitData {

    val tmb01Stops = listOf(
        HalteStop(
            id = 1,
            name = "Terminal Cibiru",
            sequenceOrder = 1,
            latitude = -6.932821,
            longitude = 107.716182,
            zone = HalteZone.EDUKASI_PINGGIRAN,
            anthemTitle = "Angklung Priangan",
            chimeResId = R.raw.chime_angklung
        ),
        HalteStop(
            id = 2,
            name = "Halte UIN Sunan Gunung Djati",
            sequenceOrder = 2,
            latitude = -6.930412,
            longitude = 107.701234,
            zone = HalteZone.EDUKASI_PINGGIRAN,
            anthemTitle = "Angklung Priangan",
            chimeResId = R.raw.chime_angklung
        ),
        HalteStop(
            id = 3,
            name = "Halte Metro Margahayu",
            sequenceOrder = 3,
            latitude = -6.938910,
            longitude = 107.674120,
            zone = HalteZone.PERDAGANGAN,
            anthemTitle = "Gamelan Degung Niaga",
            chimeResId = R.raw.chime_degung
        ),
        HalteStop(
            id = 4,
            name = "Halte Cicaheum",
            sequenceOrder = 4,
            latitude = -6.902340,
            longitude = 107.656780,
            zone = HalteZone.BUDAYA,
            anthemTitle = "Anthem Lagu Es Lilin",
            chimeResId = R.raw.chime_es_lilin
        ),
        HalteStop(
            id = 5,
            name = "Halte Kosambi / Ahmad Yani",
            sequenceOrder = 5,
            latitude = -6.918230,
            longitude = 107.623410,
            zone = HalteZone.BUDAYA,
            anthemTitle = "Anthem Manuk Dadali",
            chimeResId = R.raw.chime_manuk_dadali
        ),
        HalteStop(
            id = 6,
            name = "Halte Alun-Alun Bandung",
            sequenceOrder = 6,
            latitude = -6.921865,
            longitude = 107.606978,
            zone = HalteZone.HERITAGE,
            anthemTitle = "Anthem Halo-Halo Bandung",
            chimeResId = R.raw.chime_halo_halo_bandung
        ),
        HalteStop(
            id = 7,
            name = "Halte Stasiun Hall Bandung",
            sequenceOrder = 7,
            latitude = -6.914210,
            longitude = 107.601240,
            zone = HalteZone.HERITAGE,
            anthemTitle = "Anthem Halo-Halo Bandung",
            chimeResId = R.raw.chime_halo_halo_bandung
        ),
        HalteStop(
            id = 8,
            name = "Halte Pasar Andir / Sudirman",
            sequenceOrder = 8,
            latitude = -6.917450,
            longitude = 107.587890,
            zone = HalteZone.PERDAGANGAN,
            anthemTitle = "Gamelan Degung Niaga",
            chimeResId = R.raw.chime_degung
        ),
        HalteStop(
            id = 9,
            name = "Terminal Elang",
            sequenceOrder = 9,
            latitude = -6.915670,
            longitude = 107.568910,
            zone = HalteZone.EDUKASI_PINGGIRAN,
            anthemTitle = "Angklung Priangan",
            chimeResId = R.raw.chime_angklung
        )
    )

    val defaultRoute = RouteInfo(
        id = 1,
        code = "TMB-01",
        name = "Koridor 1 (Cibiru - Elang)",
        origin = "Terminal Cibiru",
        destination = "Terminal Elang",
        fare = 5000L,
        colorHex = "#10B981",
        stops = tmb01Stops
    )

    val routeTmb01 = defaultRoute

    val routeTmb02 = RouteInfo(
        id = 2,
        code = "TMB-02",
        name = "Koridor 2 (Cicaheum - Cibeureum)",
        origin = "Terminal Cicaheum",
        destination = "Cibeureum",
        fare = 5000L,
        colorHex = "#2563EB",
        stops = listOf(
            HalteStop(1, "Terminal Cicaheum", 1, -6.902340, 107.656780, zone = HalteZone.BUDAYA, anthemTitle = "Anthem Lagu Es Lilin", chimeResId = R.raw.chime_es_lilin),
            HalteStop(2, "Halte Ahmad Yani", 2, -6.911234, 107.634567, zone = HalteZone.BUDAYA, anthemTitle = "Anthem Manuk Dadali", chimeResId = R.raw.chime_manuk_dadali),
            HalteStop(3, "Halte Kosambi", 3, -6.918230, 107.623410, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Manuk Dadali", chimeResId = R.raw.chime_manuk_dadali),
            HalteStop(4, "Halte Alun-Alun Bandung", 4, -6.921865, 107.606978, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Halo-Halo Bandung", chimeResId = R.raw.chime_halo_halo_bandung),
            HalteStop(5, "Halte Sudirman", 5, -6.917450, 107.587890, zone = HalteZone.PERDAGANGAN, anthemTitle = "Gamelan Degung Niaga", chimeResId = R.raw.chime_degung),
            HalteStop(6, "Halte Cibeureum", 6, -6.913456, 107.561234, zone = HalteZone.PERDAGANGAN, anthemTitle = "Angklung Priangan", chimeResId = R.raw.chime_angklung)
        )
    )

    val routeTmp04D = RouteInfo(
        id = 3,
        code = "TMP-04D",
        name = "Koridor 4D (Leuwipanjang - Dago)",
        origin = "Terminal Leuwipanjang",
        destination = "Dago Atas",
        fare = 4900L,
        colorHex = "#D97706",
        stops = listOf(
            HalteStop(1, "Terminal Leuwipanjang", 1, -6.946321, 107.594231, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Halo-Halo Bandung", chimeResId = R.raw.chime_halo_halo_bandung),
            HalteStop(2, "Halte RS Immanuel", 2, -6.937812, 107.599124, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Halo-Halo Bandung", chimeResId = R.raw.chime_halo_halo_bandung),
            HalteStop(3, "Halte Balai Kota Bandung", 3, -6.911456, 107.609876, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Halo-Halo Bandung", chimeResId = R.raw.chime_halo_halo_bandung),
            HalteStop(4, "Halte ITB Ganesha", 4, -6.891234, 107.610543, zone = HalteZone.EDUKASI_PINGGIRAN, anthemTitle = "Angklung Priangan", chimeResId = R.raw.chime_angklung),
            HalteStop(5, "Halte Simpang Dago", 5, -6.884567, 107.614890, zone = HalteZone.EDUKASI_PINGGIRAN, anthemTitle = "Angklung Priangan", chimeResId = R.raw.chime_angklung),
            HalteStop(6, "Halte Dago Atas", 6, -6.866700, 107.621400, zone = HalteZone.EDUKASI_PINGGIRAN, anthemTitle = "Angklung Priangan", chimeResId = R.raw.chime_angklung)
        )
    )

    val routeTmp02D = RouteInfo(
        id = 4,
        code = "TMP-02D",
        name = "Koridor 2D (IKEA KBP - Alun-Alun)",
        origin = "IKEA KBP",
        destination = "Alun-Alun Bandung",
        fare = 4900L,
        colorHex = "#7C3AED",
        stops = listOf(
            HalteStop(1, "Halte IKEA Kota Baru Parahyangan", 1, -6.845678, 107.489012, zone = HalteZone.PERDAGANGAN, anthemTitle = "Gamelan Degung Niaga", chimeResId = R.raw.chime_degung),
            HalteStop(2, "Halte Cimahi Mall", 2, -6.871234, 107.543210, zone = HalteZone.PERDAGANGAN, anthemTitle = "Gamelan Degung Niaga", chimeResId = R.raw.chime_degung),
            HalteStop(3, "Halte Rajawali Barat", 3, -6.902345, 107.571234, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Manuk Dadali", chimeResId = R.raw.chime_manuk_dadali),
            HalteStop(4, "Halte Alun-Alun Bandung", 4, -6.921865, 107.606978, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Halo-Halo Bandung", chimeResId = R.raw.chime_halo_halo_bandung)
        )
    )

    val routeTmb05 = RouteInfo(
        id = 5,
        code = "TMB-05",
        name = "Koridor 5 (Antapani - Stasiun Hall)",
        origin = "Terminal Antapani",
        destination = "Stasiun Hall Bandung",
        fare = 5000L,
        colorHex = "#059669",
        stops = listOf(
            HalteStop(1, "Terminal Antapani", 1, -6.918765, 107.654321, zone = HalteZone.EDUKASI_PINGGIRAN, anthemTitle = "Angklung Priangan", chimeResId = R.raw.chime_angklung),
            HalteStop(2, "Halte Kiara Condong", 2, -6.923456, 107.643210, zone = HalteZone.PERDAGANGAN, anthemTitle = "Gamelan Degung Niaga", chimeResId = R.raw.chime_degung),
            HalteStop(3, "Halte Kosambi", 3, -6.918230, 107.623410, zone = HalteZone.BUDAYA, anthemTitle = "Anthem Manuk Dadali", chimeResId = R.raw.chime_manuk_dadali),
            HalteStop(4, "Halte Stasiun Hall Bandung", 4, -6.914210, 107.601240, zone = HalteZone.HERITAGE, anthemTitle = "Anthem Halo-Halo Bandung", chimeResId = R.raw.chime_halo_halo_bandung)
        )
    )

    val defaultBus = BusInfo(
        id = 1,
        plateNumber = "D 7812 AB",
        operatorName = "DAMRI Bandung",
        driverName = "BUDI SANDRA",
        driverId = 7L,
        currentShift = "Shift 1 - Pagi (05:30 - 13:00)",
        capacity = 40,
        currentPassengers = 24,
        status = "active",
        currentLat = -6.920500,
        currentLng = 107.612000,
        route = defaultRoute
    )

    val allBuses = listOf(
        BusInfo(
            id = 1,
            plateNumber = "D 7812 AB",
            operatorName = "DAMRI Bandung",
            driverName = "BUDI SANDRA",
            driverId = 7L,
            currentShift = "Shift 1 - Pagi (05:30 - 13:00)",
            capacity = 40,
            currentPassengers = 24,
            status = "active",
            currentLat = -6.921865,
            currentLng = 107.606978,
            route = routeTmb01
        ),
        BusInfo(
            id = 4,
            plateNumber = "D 7202 BB",
            operatorName = "TMB Operator",
            driverName = "Hendra Gunawan",
            driverId = 4L,
            currentShift = "Shift 1 - Pagi (05:30 - 13:00)",
            capacity = 45,
            currentPassengers = 18,
            status = "active",
            currentLat = -6.903120,
            currentLng = 107.656789,
            route = routeTmb02
        ),
        BusInfo(
            id = 2,
            plateNumber = "D 7922 AA",
            operatorName = "Trans Metro Pasundan",
            driverName = "Dadang Suherman",
            driverId = 8L,
            currentShift = "Shift 2 - Siang (13:00 - 20:30)",
            capacity = 45,
            currentPassengers = 22,
            status = "active",
            currentLat = -6.905123,
            currentLng = 107.618456,
            route = routeTmp04D
        ),
        BusInfo(
            id = 3,
            plateNumber = "D 7101 AB",
            operatorName = "DAMRI Bandung",
            driverName = "Dadang Wahyudi",
            driverId = 9L,
            currentShift = "Shift 2 - Siang (13:00 - 20:30)",
            capacity = 40,
            currentPassengers = 15,
            status = "active",
            currentLat = -6.914567,
            currentLng = 107.568912,
            route = routeTmb01
        ),
        BusInfo(
            id = 5,
            plateNumber = "D 7303 CB",
            operatorName = "Trans Metro Pasundan",
            driverName = "Agus Mulyana",
            driverId = 10L,
            currentShift = "Shift 3 - Cadangan (20:30 - 23:00)",
            capacity = 40,
            currentPassengers = 12,
            status = "active",
            currentLat = -6.871234,
            currentLng = 107.498765,
            route = routeTmp02D
        ),
        BusInfo(
            id = 6,
            plateNumber = "D 7404 DB",
            operatorName = "DAMRI Bandung",
            driverName = "Ujang Sutisna",
            driverId = 11L,
            currentShift = "Shift 3 - Cadangan (20:30 - 23:00)",
            capacity = 40,
            currentPassengers = 14,
            status = "active",
            currentLat = -6.918765,
            currentLng = 107.634567,
            route = routeTmb05
        )
    )

    /**
     * Mendeteksi armada bus yang ditugaskan secara resmi sesuai profil login driver
     */
    fun getBusForDriver(driver: DriverProfile): BusInfo {
        val nip = driver.nip.uppercase().trim()
        val name = driver.name.lowercase().trim()
        val shift = driver.defaultShift

        return when {
            // DRV-3273-001 (Hendra Gunawan) -> D 7202 BB (TMB-02)
            nip.contains("001") || name.contains("hendra") -> allBuses[1].copy(
                driverName = driver.name,
                driverId = driver.id,
                currentShift = shift
            )
            // DRV-3273-003 (Dadang Suherman) -> D 7922 AA (TMP-04D)
            nip.contains("003") || name.contains("suherman") -> allBuses[2].copy(
                driverName = driver.name,
                driverId = driver.id,
                currentShift = shift
            )
            // DRV-3273-004 (Dadang Wahyudi) -> D 7101 AB (TMB-01)
            nip.contains("004") || name.contains("wahyudi") -> allBuses[3].copy(
                driverName = driver.name,
                driverId = driver.id,
                currentShift = shift
            )
            // DRV-3273-005 (Agus Mulyana) -> D 7303 CB (TMP-02D)
            nip.contains("005") || name.contains("agus") -> allBuses[4].copy(
                driverName = driver.name,
                driverId = driver.id,
                currentShift = shift
            )
            // DRV-3273-006 (Ujang Sutisna) -> D 7404 DB (TMB-05)
            nip.contains("006") || name.contains("ujang") -> allBuses[5].copy(
                driverName = driver.name,
                driverId = driver.id,
                currentShift = shift
            )
            // DRV-3273-002 (Budi Sandra) & DRV-TMB-001 -> D 7812 AB (TMB-01)
            else -> allBuses[0].copy(
                driverName = driver.name,
                driverId = driver.id,
                currentShift = shift
            )
        }
    }

    val registeredDrivers = listOf(
        DriverProfile(
            id = 4L,
            nip = "DRV-3273-001",
            name = "Hendra Gunawan",
            phone = "0812-3273-0001",
            pin = "1234",
            defaultShift = "Shift 1 - Pagi (05:30 - 13:00)",
            avatarInitials = "HG"
        ),
        DriverProfile(
            id = 7L,
            nip = "DRV-3273-002",
            name = "BUDI SANDRA",
            phone = "0812-3273-0002",
            pin = "1234",
            defaultShift = "Shift 1 - Pagi (05:30 - 13:00)",
            avatarInitials = "BS"
        ),
        DriverProfile(
            id = 8L,
            nip = "DRV-3273-003",
            name = "Dadang Suherman",
            phone = "0812-3273-0003",
            pin = "1234",
            defaultShift = "Shift 2 - Siang (13:00 - 20:30)",
            avatarInitials = "DS"
        ),
        DriverProfile(
            id = 9L,
            nip = "DRV-3273-004",
            name = "Dadang Wahyudi",
            phone = "0812-3273-0004",
            pin = "1234",
            defaultShift = "Shift 2 - Siang (13:00 - 20:30)",
            avatarInitials = "DW"
        ),
        DriverProfile(
            id = 10L,
            nip = "DRV-3273-005",
            name = "Agus Mulyana",
            phone = "0812-3273-0005",
            pin = "1234",
            defaultShift = "Shift 3 - Cadangan (20:30 - 23:00)",
            avatarInitials = "AM"
        ),
        DriverProfile(
            id = 11L,
            nip = "DRV-3273-006",
            name = "Ujang Sutisna",
            phone = "0812-3273-0006",
            pin = "1234",
            defaultShift = "Shift 3 - Cadangan (20:30 - 23:00)",
            avatarInitials = "US"
        ),
        DriverProfile(
            id = 1L,
            nip = "DRV-TMB-001",
            name = "Asep Sunandar, S.Tr",
            phone = "0812-2233-4455",
            pin = "1234",
            defaultShift = "Shift 1 - Pagi (05:30 - 13:00)",
            avatarInitials = "AS"
        ),
        DriverProfile(
            id = 2L,
            nip = "DRV-TMB-002",
            name = "Dadang Hidayat",
            phone = "0813-9876-5432",
            pin = "2345",
            defaultShift = "Shift 2 - Siang (13:00 - 20:30)",
            avatarInitials = "DH"
        ),
        DriverProfile(
            id = 3L,
            nip = "DRV-TMB-003",
            name = "Cecep Supriatna",
            phone = "0857-1122-3344",
            pin = "3456",
            defaultShift = "Shift 3 - Cadangan (20:30 - 23:00)",
            avatarInitials = "CS"
        )
    )

    val availableShifts = listOf(
        "Shift 1 - Pagi (05:30 - 13:00)",
        "Shift 2 - Siang (13:00 - 20:30)",
        "Shift 3 - Cadangan / Malam (20:30 - 23:00)"
    )

    val initialTransactions = listOf(
        OnboardTransaction(
            id = "tx-01",
            ticketCode = "LLP-8921",
            passengerName = "Siti Rahmawati",
            paymentMethod = "GoPay",
            fare = 5000L,
            timestamp = "18:41:12",
            halteName = "Halte Alun-Alun Bandung"
        ),
        OnboardTransaction(
            id = "tx-02",
            ticketCode = "LLP-8919",
            passengerName = "Rian Pratama",
            paymentMethod = "BCA",
            fare = 5000L,
            timestamp = "18:38:45",
            halteName = "Halte Alun-Alun Bandung"
        ),
        OnboardTransaction(
            id = "tx-03",
            ticketCode = "LLP-8916",
            passengerName = "Dede Kurniawan",
            paymentMethod = "Mandiri",
            fare = 5000L,
            timestamp = "18:35:20",
            halteName = "Halte Stasiun Hall Bandung"
        ),
        OnboardTransaction(
            id = "tx-04",
            ticketCode = "LLP-8914",
            passengerName = "Annisa Fitri",
            paymentMethod = "Dana",
            fare = 5000L,
            timestamp = "18:31:05",
            halteName = "Halte Stasiun Hall Bandung"
        ),
        OnboardTransaction(
            id = "tx-05",
            ticketCode = "LLP-8910",
            passengerName = "Gilang Ramadhan",
            paymentMethod = "ShopeePay",
            fare = 5000L,
            timestamp = "18:24:50",
            halteName = "Halte Kosambi / Ahmad Yani"
        ),
        OnboardTransaction(
            id = "tx-06",
            ticketCode = "LLP-8908",
            passengerName = "Budi Santoso",
            paymentMethod = "OVO",
            fare = 5000L,
            timestamp = "18:18:15",
            halteName = "Halte Kosambi / Ahmad Yani"
        ),
        OnboardTransaction(
            id = "tx-07",
            ticketCode = "LLP-8902",
            passengerName = "Lestari Handayani",
            paymentMethod = "BJB",
            fare = 5000L,
            timestamp = "18:12:00",
            halteName = "Halte Cicaheum"
        )
    )
}

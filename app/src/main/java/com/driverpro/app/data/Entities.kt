package com.driverpro.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "driver_profile")
data class DriverProfile(
@PrimaryKey val id: Int = 1,
val name: String = "",
val city: String = "",
val photoUri: String? = null,
val vehicleType: String = "Carro",
val brand: String = "",
val model: String = "",
val year: String = "",
val fuelPrice: Double = 0.0,
val consumption: Double = 0.0,
val monthlyMaintenance: Double = 0.0,
val otherMonthlyCosts: Double = 0.0
)

@Entity(tableName = "goals")
data class Goals(
@PrimaryKey val id: Int = 1,
val daily: Double = 200.0,
val weekly: Double = 1200.0,
val monthly: Double = 5000.0
)

@Entity(tableName = "earnings")
data class Earning(
@PrimaryKey(autoGenerate = true) val id: Long = 0,

val platform: String = "Uber",

val rideType: String = "",

val amount: Double = 0.0,

val dateMillis: Long = 0L,

val hour: Int = 0,
val minute: Int = 0,

val km: Double = 0.0,

val minutes: Int = 0,

val note: String = ""

) {

val perKm: Double
    get() =
        if (km > 0)
            amount / km
        else
            0.0

val perHour: Double
    get() =
        if (minutes > 0)
            amount / (minutes / 60.0)
        else
            0.0

}

@Entity(tableName = "expenses")
data class Expense(
@PrimaryKey(autoGenerate = true) val id: Long = 0,

// Combustivel | Manutencao | Alimentacao | Lavagem | Outros
val category: String = "Combustivel",

val amount: Double = 0.0,

val dateMillis: Long = 0L,

val note: String = ""

)
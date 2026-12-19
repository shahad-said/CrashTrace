package om.edu.unizwa.aiac.crashtrace.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skid_cases")
data class SkidCaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val caseTitle: String,
    val timestamp: Long,
    val roadCondition: String,
    val frictionCoeff: Double,
    val tireWidthCm: Double,
    val skidLengthM: Double,
    val estimatedSpeedKmh: Double,
    val latitude: Double?,
    val longitude: Double?,
    val maskImagePath: String
)
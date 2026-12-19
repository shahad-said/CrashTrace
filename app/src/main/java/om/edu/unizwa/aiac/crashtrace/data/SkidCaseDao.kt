package om.edu.unizwa.aiac.crashtrace.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SkidCaseDao {
    @Query("SELECT * FROM skid_cases ORDER BY timestamp DESC")
    fun getAllCases(): Flow<List<SkidCaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(skidCase: SkidCaseEntity): Long

    @Delete
    suspend fun deleteCase(skidCase: SkidCaseEntity)

    @Query("DELETE FROM skid_cases WHERE id = :id")
    suspend fun deleteCaseById(id: Int)
}
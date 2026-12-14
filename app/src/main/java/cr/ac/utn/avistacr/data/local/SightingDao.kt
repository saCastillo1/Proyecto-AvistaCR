package cr.ac.utn.avistacr.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface SightingDao {
    @Query("SELECT * FROM tbl_sightings")
    suspend fun getAll(): List<SightingEntity>

    @Query("SELECT * FROM tbl_sightings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SightingEntity?

    @Insert
    suspend fun insert(entity: SightingEntity)

    @Update
    suspend fun update(entity: SightingEntity)

    @Query("DELETE FROM tbl_sightings WHERE id = :id")
    suspend fun deleteById(id: Long)
}

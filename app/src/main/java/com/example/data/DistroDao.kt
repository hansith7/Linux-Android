package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DistroDao {
    @Query("SELECT * FROM built_distros ORDER BY timestamp DESC")
    fun getAllDistros(): Flow<List<DistroEntity>>

    @Query("SELECT * FROM built_distros WHERE id = :id")
    fun getDistroById(id: Int): Flow<DistroEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDistro(distro: DistroEntity): Long

    @Delete
    suspend fun deleteDistro(distro: DistroEntity)

    @Query("DELETE FROM built_distros WHERE id = :id")
    suspend fun deleteDistroById(id: Int)
}

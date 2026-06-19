package com.nabilakhairunnisa0028.picory.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MomentDao {

    @Query("SELECT * FROM moments WHERE user_email = :userEmail AND sync_status != :pendingDelete ORDER BY id DESC")
    fun getMoments(
        userEmail: String,
        pendingDelete: String = PENDING_DELETE
    ): Flow<List<MomentEntity>>

    @Query("SELECT * FROM moments WHERE sync_status != :synced")
    suspend fun getPendingMoments(
        synced: String = SYNCED
    ): List<MomentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoments(moments: List<MomentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoment(moment: MomentEntity)

    @Query("UPDATE moments SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(
        id: Long,
        syncStatus: String
    )

    @Query("DELETE FROM moments WHERE id = :id")
    suspend fun deleteMoment(id: Long)

    @Query("DELETE FROM moments WHERE user_email = :userEmail AND sync_status = :synced")
    suspend fun deleteSyncedByUser(
        userEmail: String,
        synced: String = SYNCED
    )

    @Query("DELETE FROM moments WHERE user_email = :userEmail")
    suspend fun deleteAllByUser(userEmail: String)

    @Query("SELECT * FROM moments WHERE id = :id LIMIT 1")
    suspend fun getMomentById(id: Long): MomentEntity?
}
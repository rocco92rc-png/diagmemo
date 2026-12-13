package com.roccoapps.diagmemo.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ComponenteDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(componenti: List<Componente>)

    @Update
    suspend fun update(componente: Componente)

    @Query("SELECT * FROM componenti WHERE nextReviewEpochDay <= :oggi ORDER BY nextReviewEpochDay ASC")
    fun daRipassareOggi(oggi: Long): Flow<List<Componente>>

    @Query("SELECT * FROM componenti WHERE sistema = :sistema")
    fun perSistema(sistema: String): Flow<List<Componente>>

    @Query("SELECT * FROM componenti ORDER BY sistema ASC, nome ASC")
    fun tutti(): Flow<List<Componente>>

    @Query("SELECT COUNT(*) FROM componenti")
    suspend fun conteggio(): Int
}

@Dao
interface CasoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(casi: List<Caso>)

    @Update
    suspend fun update(caso: Caso)

    @Query("SELECT * FROM casi WHERE nextReviewEpochDay <= :oggi ORDER BY nextReviewEpochDay ASC")
    fun daRipassareOggi(oggi: Long): Flow<List<Caso>>

    @Query("SELECT * FROM casi WHERE sistema = :sistema")
    fun perSistema(sistema: String): Flow<List<Caso>>

    @Query("SELECT COUNT(*) FROM casi")
    suspend fun conteggio(): Int
}

package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlotDao {
    @Query("SELECT * FROM plots ORDER BY isFeatured DESC, createdAtMillis DESC")
    fun observeAllPlots(): Flow<List<PlotEntity>>

    @Query("SELECT * FROM plots WHERE id = :plotId")
    fun observePlotById(plotId: Long): Flow<PlotEntity?>

    @Query("SELECT COUNT(*) FROM plots")
    suspend fun getPlotCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlot(plot: PlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlots(plots: List<PlotEntity>)

    @Query("UPDATE plots SET status = :status WHERE id = :plotId")
    suspend fun updatePlotStatus(plotId: Long, status: String)

    @Query("UPDATE plots SET isSaved = :isSaved WHERE id = :plotId")
    suspend fun updateSaved(plotId: Long, isSaved: Boolean)

    @Query("UPDATE plots SET isFeatured = :isFeatured WHERE id = :plotId")
    suspend fun updateFeatured(plotId: Long, isFeatured: Boolean)

    @Query("DELETE FROM plots WHERE id = :plotId")
    suspend fun deletePlot(plotId: Long)
}

@Dao
interface LeadDao {
    @Query("SELECT * FROM leads ORDER BY createdAtMillis DESC")
    fun observeAllLeads(): Flow<List<LeadEntity>>

    @Query("SELECT COUNT(*) FROM leads WHERE plotId = :plotId")
    fun observeLeadCountForPlot(plotId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM leads")
    suspend fun getLeadCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeads(leads: List<LeadEntity>)

    @Query("UPDATE leads SET status = :status WHERE id = :leadId")
    suspend fun updateLeadStatus(leadId: Long, status: String)

    @Query("DELETE FROM leads WHERE id = :leadId")
    suspend fun deleteLead(leadId: Long)
}

package com.example.data

import kotlinx.coroutines.flow.Flow

class TerraPlotsRepository(
    private val plotDao: PlotDao,
    private val leadDao: LeadDao,
) {
    val allPlots: Flow<List<PlotEntity>> = plotDao.observeAllPlots()
    val allLeads: Flow<List<LeadEntity>> = leadDao.observeAllLeads()

    fun observePlot(plotId: Long): Flow<PlotEntity?> = plotDao.observePlotById(plotId)

    fun observeLeadCountForPlot(plotId: Long): Flow<Int> = leadDao.observeLeadCountForPlot(plotId)

    suspend fun ensureSeeded() {
        if (plotDao.getPlotCount() == 0) {
            plotDao.insertPlots(SeedData.initialPlots)
        }
        if (leadDao.getLeadCount() == 0) {
            leadDao.insertLeads(SeedData.initialLeads)
        }
    }

    suspend fun submitLandListing(plot: PlotEntity): Long {
        return plotDao.insertPlot(plot)
    }

    suspend fun submitLead(lead: LeadEntity): Long {
        return leadDao.insertLead(lead)
    }

    suspend fun toggleSaved(plotId: Long, currentSaved: Boolean) {
        plotDao.updateSaved(plotId, !currentSaved)
    }

    suspend fun updatePlotStatus(plotId: Long, status: String) {
        plotDao.updatePlotStatus(plotId, status)
    }

    suspend fun toggleFeatured(plotId: Long, currentFeatured: Boolean) {
        plotDao.updateFeatured(plotId, !currentFeatured)
    }

    suspend fun updateLeadStatus(leadId: Long, status: String) {
        leadDao.updateLeadStatus(leadId, status)
    }

    suspend fun deletePlot(plotId: Long) {
        plotDao.deletePlot(plotId)
    }
}

package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LeadEntity
import com.example.data.LeadStatus
import com.example.data.PlotEntity
import com.example.data.PlotStatus
import com.example.data.TerraPlotsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    SIZE_LARGE("Largest Plot"),
}

data class ExploreFilterState(
    val query: String = "",
    val selectedCity: String = "All",
    val selectedApproval: String = "All",
    val selectedFacing: String = "All",
    val maxBudgetLakhs: Float = 300f,
    val minSqYards: Int = 0,
    val cornerOnly: Boolean = false,
    val savedOnly: Boolean = false,
    val sortBy: SortOption = SortOption.FEATURED,
    val isMapView: Boolean = false,
    val selectedMapPlotId: Long? = null,
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (selectedCity != "All") count++
            if (selectedApproval != "All") count++
            if (selectedFacing != "All") count++
            if (maxBudgetLakhs < 300f) count++
            if (minSqYards > 0) count++
            if (cornerOnly) count++
            if (savedOnly) count++
            return count
        }
}

data class AdminDashboardStats(
    val totalListings: Int = 0,
    val approvedCount: Int = 0,
    val pendingCount: Int = 0,
    val soldCount: Int = 0,
    val totalLeads: Int = 0,
    val newLeadsCount: Int = 0,
    val portfolioValue: Double = 0.0,
)

class TerraPlotsViewModel(
    private val repository: TerraPlotsRepository,
) : ViewModel() {

    private val _filterState = MutableStateFlow(ExploreFilterState())
    val filterState: StateFlow<ExploreFilterState> = _filterState.asStateFlow()

    private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

    val allPlots: StateFlow<List<PlotEntity>> = repository.allPlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLeads: StateFlow<List<LeadEntity>> = repository.allLeads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlockedPlotIds: StateFlow<Set<Long>> = allLeads
        .map { leads -> leads.filter { it.unlockedContact }.map { it.plotId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val filteredPlots: StateFlow<List<PlotEntity>> = combine(allPlots, filterState) { plots, filter ->
        val publicPlots = plots.filter {
            it.status == PlotStatus.APPROVED || it.status == PlotStatus.SOLD
        }
        val filtered = publicPlots.filter { plot ->
            val matchesQuery = filter.query.isBlank() ||
                plot.title.contains(filter.query, ignoreCase = true) ||
                plot.locality.contains(filter.query, ignoreCase = true) ||
                plot.city.contains(filter.query, ignoreCase = true) ||
                plot.plotCode.contains(filter.query, ignoreCase = true)

            val matchesCity = filter.selectedCity == "All" || plot.city.equals(filter.selectedCity, ignoreCase = true)
            val matchesApproval = filter.selectedApproval == "All" || plot.approvalType.equals(filter.selectedApproval, ignoreCase = true)
            val matchesFacing = filter.selectedFacing == "All" || plot.facing.equals(filter.selectedFacing, ignoreCase = true)
            val matchesBudget = filter.maxBudgetLakhs >= 300f || (plot.totalPrice / 100_000.0) <= filter.maxBudgetLakhs
            val matchesMinArea = plot.areaSqYards >= filter.minSqYards
            val matchesCorner = !filter.cornerOnly || plot.isCornerPlot
            val matchesSaved = !filter.savedOnly || plot.isSaved

            matchesQuery && matchesCity && matchesApproval && matchesFacing &&
                matchesBudget && matchesMinArea && matchesCorner && matchesSaved
        }

        when (filter.sortBy) {
            SortOption.FEATURED -> filtered.sortedWith(
                compareByDescending<PlotEntity> { it.status == PlotStatus.APPROVED }
                    .thenByDescending { it.isFeatured }
                    .thenByDescending { it.createdAtMillis }
            )
            SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.totalPrice }
            SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.totalPrice }
            SortOption.SIZE_LARGE -> filtered.sortedByDescending { it.areaSqYards }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableCities: StateFlow<List<String>> = allPlots
        .map { plots ->
            listOf("All") + plots
                .filter { it.status == PlotStatus.APPROVED || it.status == PlotStatus.SOLD }
                .map { it.city }
                .distinct()
                .sorted()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val adminStats: StateFlow<AdminDashboardStats> = combine(allPlots, allLeads) { plots, leads ->
        val activePlots = plots.filter { it.status == PlotStatus.APPROVED }
        AdminDashboardStats(
            totalListings = plots.size,
            approvedCount = activePlots.size,
            pendingCount = plots.count { it.status == PlotStatus.PENDING },
            soldCount = plots.count { it.status == PlotStatus.SOLD },
            totalLeads = leads.size,
            newLeadsCount = leads.count { it.status == LeadStatus.NEW },
            portfolioValue = activePlots.sumOf { it.totalPrice },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardStats())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observePlot(plotId: Long) = repository.observePlot(plotId)

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun updateCity(city: String) {
        _filterState.update { it.copy(selectedCity = city) }
    }

    fun updateApproval(approval: String) {
        _filterState.update { it.copy(selectedApproval = approval) }
    }

    fun updateFacing(facing: String) {
        _filterState.update { it.copy(selectedFacing = facing) }
    }

    fun updateMaxBudgetLakhs(lakhs: Float) {
        _filterState.update { it.copy(maxBudgetLakhs = lakhs) }
    }

    fun updateMinSqYards(sqYards: Int) {
        _filterState.update { it.copy(minSqYards = sqYards) }
    }

    fun toggleCornerOnly() {
        _filterState.update { it.copy(cornerOnly = !it.cornerOnly) }
    }

    fun toggleSavedOnly() {
        _filterState.update { it.copy(savedOnly = !it.savedOnly) }
    }

    fun updateSortOption(option: SortOption) {
        _filterState.update { it.copy(sortBy = option) }
    }

    fun resetFilters() {
        _filterState.update {
            ExploreFilterState(isMapView = it.isMapView)
        }
    }

    fun setMapView(isMap: Boolean) {
        _filterState.update { state ->
            val currentPlots = filteredPlots.value
            val selectedId = if (isMap) {
                state.selectedMapPlotId?.takeIf { id -> currentPlots.any { it.id == id } }
                    ?: currentPlots.firstOrNull()?.id
            } else {
                state.selectedMapPlotId
            }
            state.copy(isMapView = isMap, selectedMapPlotId = selectedId)
        }
    }

    fun selectMapPlot(plotId: Long) {
        _filterState.update { it.copy(selectedMapPlotId = plotId) }
    }

    fun toggleSavedPlot(plot: PlotEntity) {
        viewModelScope.launch {
            repository.toggleSaved(plot.id, plot.isSaved)
            val msg = if (!plot.isSaved) "Saved ${plot.plotCode} to shortlist" else "Removed ${plot.plotCode} from shortlist"
            _uiMessages.tryEmit(msg)
        }
    }

    fun submitLead(
        plot: PlotEntity,
        buyerName: String,
        buyerPhone: String,
        buyerEmail: String,
        purpose: String,
        budgetNote: String,
    ) {
        viewModelScope.launch {
            repository.submitLead(
                LeadEntity(
                    plotId = plot.id,
                    plotTitle = plot.title,
                    plotCode = plot.plotCode,
                    buyerName = buyerName.trim(),
                    buyerPhone = buyerPhone.trim(),
                    buyerEmail = buyerEmail.trim(),
                    purpose = purpose,
                    budgetNote = budgetNote.trim(),
                    status = LeadStatus.NEW,
                    unlockedContact = true,
                )
            )
            _uiMessages.tryEmit("Owner contact & dossier unlocked for ${plot.plotCode}")
        }
    }

    fun submitLandListing(
        title: String,
        locality: String,
        city: String,
        areaSqYards: Double,
        pricePerSqYard: Double,
        dimensions: String,
        facing: String,
        roadWidthFt: Int,
        approvalType: String,
        plotCategory: String,
        isCornerPlot: Boolean,
        description: String,
        amenities: String,
        ownerName: String,
        ownerPhone: String,
        ownerEmail: String,
        imageKey: String,
    ) {
        viewModelScope.launch {
            val nextNum = 109 + (allPlots.value.size)
            val code = "TP-$nextNum"
            // Deterministic map position spread across the parcel grid
            val hash = (title.hashCode() and 0x7fffffff)
            val mx = 0.14f + ((hash % 72) / 100f)
            val my = 0.16f + (((hash / 73) % 68) / 100f)

            repository.submitLandListing(
                PlotEntity(
                    plotCode = code,
                    title = title.trim(),
                    locality = locality.trim(),
                    city = city.trim(),
                    areaSqYards = areaSqYards,
                    pricePerSqYard = pricePerSqYard,
                    dimensions = dimensions.trim().ifEmpty { "Standard Rectangular" },
                    facing = facing,
                    roadWidthFt = roadWidthFt,
                    approvalType = approvalType,
                    plotCategory = plotCategory,
                    isCornerPlot = isCornerPlot,
                    isFeatured = false,
                    isSaved = false,
                    status = PlotStatus.PENDING,
                    description = description.trim(),
                    amenities = amenities.trim().ifEmpty { "Clear Title,Paved Access" },
                    ownerName = ownerName.trim(),
                    ownerPhone = ownerPhone.trim(),
                    ownerEmail = ownerEmail.trim(),
                    imageKey = imageKey,
                    mapX = mx,
                    mapY = my,
                )
            )
            _uiMessages.tryEmit("Submitted $code for Admin review")
        }
    }

    fun updatePlotStatus(plotId: Long, status: String) {
        viewModelScope.launch {
            repository.updatePlotStatus(plotId, status)
            _uiMessages.tryEmit("Plot status updated to $status")
        }
    }

    fun toggleFeatured(plot: PlotEntity) {
        viewModelScope.launch {
            repository.toggleFeatured(plot.id, plot.isFeatured)
        }
    }

    fun updateLeadStatus(leadId: Long, status: String) {
        viewModelScope.launch {
            repository.updateLeadStatus(leadId, status)
        }
    }

    fun deletePlot(plotId: Long) {
        viewModelScope.launch {
            repository.deletePlot(plotId)
            _uiMessages.tryEmit("Listing removed")
        }
    }

    class Factory(private val repository: TerraPlotsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TerraPlotsViewModel(repository) as T
        }
    }
}

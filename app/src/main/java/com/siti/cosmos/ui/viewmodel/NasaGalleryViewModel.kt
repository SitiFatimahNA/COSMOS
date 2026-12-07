package com.siti.cosmos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.siti.cosmos.data.model.GalleryItem
import com.siti.cosmos.data.repository.GalleryErrorType
import com.siti.cosmos.data.repository.NasaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NasaGalleryUiState(
    val isLoading: Boolean = false,
    val items: List<GalleryItem> = emptyList(),
    val activeQuery: String = "nebula",
    val searchQuery: String = "",
    val fromCache: Boolean = false,
    val cachedAt: Long = 0L,
    val errorType: GalleryErrorType? = null
)

class NasaGalleryViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = NasaRepository(app)

    private val _state = MutableStateFlow(NasaGalleryUiState())
    val state: StateFlow<NasaGalleryUiState> = _state.asStateFlow()

    // In-memory index for fast, safe detail lookup across query changes
    private val itemCache = LinkedHashMap<String, GalleryItem>()
    private var fetchJob: Job? = null

    init {
        loadImages(query = "nebula")
    }

    fun onSearchQueryChange(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun selectTopic(topicQuery: String) {
        _state.value = _state.value.copy(searchQuery = "")
        loadImages(query = topicQuery, forceRefresh = false)
    }

    fun submitSearch() {
        val q = _state.value.searchQuery.trim()
        if (q.isEmpty()) {
            loadImages(query = "nebula", forceRefresh = false)
        } else {
            loadImages(query = q, forceRefresh = false)
        }
    }

    fun clearSearch() {
        _state.value = _state.value.copy(searchQuery = "")
        loadImages(query = "nebula", forceRefresh = false)
    }

    fun retry() {
        loadImages(query = _state.value.activeQuery, forceRefresh = true)
    }

    fun loadImages(query: String, forceRefresh: Boolean = false) {
        val normalized = query.trim().ifEmpty { "nebula" }
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                activeQuery = normalized,
                errorType = null
            )

            val result = repository.getGalleryImages(
                query = normalized,
                forceRefresh = forceRefresh
            )
            result.items.forEach { item ->
                itemCache[item.id] = item
            }

            _state.value = _state.value.copy(
                isLoading = false,
                items = result.items,
                fromCache = result.fromCache,
                cachedAt = result.cachedAt,
                errorType = result.errorType
            )
        }
    }

    fun getItemById(id: String): GalleryItem? {
        return itemCache[id] ?: _state.value.items.firstOrNull { it.id == id }
    }
}

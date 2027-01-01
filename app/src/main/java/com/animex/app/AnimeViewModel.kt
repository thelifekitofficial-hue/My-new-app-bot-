package com.animex.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class UiState(
    val query: String = "",
    val results: List<Anime> = emptyList(),
    val loading: Boolean = false,
    val selected: Anime? = null,
    val favorited: Boolean = false
)

class AnimeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AnimeRepository(app.applicationContext)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun onQueryChange(q: String) {
        _state.value = _state.value.copy(query = q)
    }

    fun search() {
        val q = _state.value.query.trim()
        if (q.isEmpty()) return
        _state.value = _state.value.copy(loading = true)
        viewModelScope.launch {
            val res = repo.search(q)
            _state.value = _state.value.copy(loading = false, results = res)
        }
    }

    fun select(a: Anime) {
        _state.value = _state.value.copy(selected = a)
    }

    fun clearSelection() {
        _state.value = _state.value.copy(selected = null)
    }

    fun markFavorite() {
        _state.value = _state.value.copy(favorited = true)
    }
}

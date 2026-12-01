package ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ui.Data.Match
import ui.Data.repository.MatchRepository
import com.example.juggerml_ia_generativa.ui.screens.EnfrentamientoItem

data class EnfrentamientosUiState(
    val items: List<EnfrentamientoItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class EnfrentamientosViewModel(
    private val repository: MatchRepository = MatchRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnfrentamientosUiState())
    val uiState: StateFlow<EnfrentamientosUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeMatches().collect { result ->
                result
                    .onSuccess { matchesList ->
                        _uiState.update {
                            it.copy(
                                items = matchesList.map { match -> match.toEnfrentamientoItem() },
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = e.message ?: "Error al cargar los partidos"
                            )
                        }
                    }
            }
        }
    }

    private fun Match.toEnfrentamientoItem(): EnfrentamientoItem {
        val nombreA = teamA.name.ifBlank { "Equipo A" }
        val nombreB = teamB.name.ifBlank { "Equipo B" }
        val totalJugadores = teamA.starters.size + teamA.substitutes.size +
                teamB.starters.size + teamB.substitutes.size

        return EnfrentamientoItem(
            id = id,
            titulo = "$nombreA vs $nombreB",
            tipo = "Partido",
            detalle = "$status · $totalJugadores jugadores"
        )
    }
}
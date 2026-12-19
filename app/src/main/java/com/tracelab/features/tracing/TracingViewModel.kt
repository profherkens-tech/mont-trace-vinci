package com.tracelab.features.tracing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracelab.core.geometry.PieceCalculationEngine
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TracingUiState(
    val params: PieceParams,
    val result: GeometryResult? = null,
    val error: String? = null,
    val loading: Boolean = false,
    val selectedGeneratrix: Int? = null,
    val showFormulas: Boolean = false,
)

class TracingViewModel(
    private val engine: PieceCalculationEngine = PieceCalculationEngine(),
    initialType: PieceType = PieceType.CONE_FRUSTUM,
) : ViewModel() {

    private val _state = MutableStateFlow(
        TracingUiState(params = PieceParams(type = initialType)),
    )
    val state: StateFlow<TracingUiState> = _state.asStateFlow()

    init {
        recalculate()
    }

    fun updateParams(transform: (PieceParams) -> PieceParams) {
        _state.update { it.copy(params = transform(it.params), loading = true, error = null) }
        recalculate()
    }

    fun setGenerators(n: Int) = updateParams {
        val v = n.coerceAtLeast(4)
        it.copy(generators = if (v % 2 != 0) v + 1 else v)
    }

    fun selectGeneratrix(index: Int?) {
        _state.update { it.copy(selectedGeneratrix = index) }
    }

    fun toggleFormulas(show: Boolean) {
        _state.update { it.copy(showFormulas = show) }
    }

    private fun recalculate() {
        viewModelScope.launch {
            val p = _state.value.params
            runCatching { engine.calculate(p) }
                .onSuccess { r -> _state.update { it.copy(result = r, loading = false) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }
}

package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.QuoteDraft
import com.example.lou_araya_macram.model.QuoteErrors
import com.example.lou_araya_macram.model.QuoteInput
import com.example.lou_araya_macram.model.QuoteOptions
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.model.validateQuote
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuoteUiState(
    val loading: Boolean = true,
    val isClient: Boolean = true,
    val productId: String? = null,
    val productName: String? = null,
    val measureHint: String? = null,
    val materialOptions: List<String> = QuoteOptions.materials,
    val eventType: String = "",
    val measurements: String = "",
    val material: String = "",
    val colors: String = "",
    val requiredDate: LocalDate? = null,
    val notes: String = "",
    val errors: QuoteErrors = QuoteErrors(),
    val submitting: Boolean = false,
    val confirmationId: String? = null,
    val formError: String? = null,
)

class QuoteViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val requestedProductId: String? = savedStateHandle.get<String>("productId")?.takeIf { it.isNotBlank() }
    private val _uiState = MutableStateFlow(
        QuoteUiState(isClient = session.role.value == UserRole.CLIENTE),
    )
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (session.role.value != UserRole.CLIENTE) {
                _uiState.update { it.copy(loading = false, isClient = false) }
                return@launch
            }
            val product = requestedProductId?.let { id ->
                runCatching { repository.getProduct(id) }.getOrNull()
            }
            val eventType = when (product?.category) {
                ProductCategory.MATRIMONIOS -> "Matrimonio"
                ProductCategory.FESTIVALES -> "Festival"
                ProductCategory.INTERIORES -> "Decoración interior"
                ProductCategory.MUEBLES_ESPECIALES -> "Otro"
                null -> ""
            }
            val materialOptions = buildList {
                val material = product?.materials
                if (!material.isNullOrBlank() && material !in QuoteOptions.materials) add(material)
                addAll(QuoteOptions.materials)
            }
            _uiState.update {
                it.copy(
                    loading = false,
                    isClient = true,
                    productId = product?.id,
                    productName = product?.name,
                    measureHint = product?.let { piece ->
                        "La pieza publicada mide ${piece.widthCm} × ${piece.heightCm} cm."
                    },
                    materialOptions = materialOptions,
                    eventType = eventType,
                    material = product?.materials.orEmpty(),
                )
            }
        }
    }

    fun onEventType(value: String) = _uiState.update {
        it.copy(eventType = value, errors = it.errors.copy(eventType = null))
    }

    fun onMeasurements(value: String) = _uiState.update {
        it.copy(measurements = value, errors = it.errors.copy(measurements = null))
    }

    fun onMaterial(value: String) = _uiState.update {
        it.copy(material = value, errors = it.errors.copy(material = null))
    }

    fun onColors(value: String) = _uiState.update {
        it.copy(colors = value, errors = it.errors.copy(colors = null))
    }

    fun onDate(value: LocalDate) = _uiState.update {
        it.copy(requiredDate = value, errors = it.errors.copy(requiredDate = null))
    }

    fun onNotes(value: String) = _uiState.update {
        it.copy(notes = value.take(500), errors = it.errors.copy(notes = null))
    }

    fun submit() {
        val current = _uiState.value
        if (!current.isClient || current.submitting || current.confirmationId != null) return
        val errors = validateQuote(
            QuoteInput(
                eventType = current.eventType,
                measurements = current.measurements,
                material = current.material,
                colors = current.colors,
                requiredDate = current.requiredDate,
                notes = current.notes,
            ),
            LocalDate.now(),
        )
        if (!errors.isValid) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        val date = current.requiredDate ?: return
        _uiState.update { it.copy(submitting = true, formError = null, errors = QuoteErrors()) }
        viewModelScope.launch {
            try {
                val id = repository.submitQuote(
                    QuoteDraft(
                        profileId = session.activeProfileId(),
                        clientName = session.userName,
                        productId = current.productId,
                        eventType = current.eventType,
                        measurements = current.measurements,
                        material = current.material,
                        colors = current.colors,
                        requiredDate = date,
                        notes = current.notes,
                    ),
                )
                _uiState.update { it.copy(submitting = false, confirmationId = id) }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        submitting = false,
                        formError = "No pudimos registrar la solicitud. Inténtalo de nuevo.",
                    )
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                QuoteViewModel(
                    repository = container.repository,
                    session = container.session,
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }
}

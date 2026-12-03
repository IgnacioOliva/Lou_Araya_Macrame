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
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val loading: Boolean = true,
    val isAdmin: Boolean = false,
    val missing: Boolean = false,
    val name: String = "",
    val description: String = "",
    val categoryLabel: String = ProductCategory.MATRIMONIOS.label,
    val availabilityLabel: String = Availability.DISPONIBLE.label,
    val priceText: String = "",
    val widthText: String = "",
    val heightText: String = "",
    val materials: String = "",
    val nameError: String? = null,
    val descriptionError: String? = null,
    val priceError: String? = null,
    val widthError: String? = null,
    val heightError: String? = null,
    val materialsError: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
)

class ProductEditViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val productId: String = savedStateHandle.get<String>("productId").orEmpty()
    private var original: Product? = null
    private val _uiState = MutableStateFlow(
        EditUiState(isAdmin = session.role.value == UserRole.ADMINISTRADOR),
    )
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (session.role.value != UserRole.ADMINISTRADOR) {
                _uiState.update { it.copy(loading = false, isAdmin = false) }
                return@launch
            }
            val product = try {
                repository.getProduct(productId)
            } catch (_: Exception) {
                null
            }
            if (product == null) {
                _uiState.update { it.copy(loading = false, isAdmin = true, missing = true) }
            } else {
                original = product
                _uiState.update {
                    it.copy(
                        loading = false,
                        isAdmin = true,
                        name = product.name,
                        description = product.description,
                        categoryLabel = product.category.label,
                        availabilityLabel = product.availability.label,
                        priceText = product.priceClp.toString(),
                        widthText = product.widthCm.toString(),
                        heightText = product.heightCm.toString(),
                        materials = product.materials,
                    )
                }
            }
        }
    }

    fun onName(value: String) = _uiState.update { it.copy(name = value, nameError = null) }

    fun onDescription(value: String) = _uiState.update { it.copy(description = value, descriptionError = null) }

    fun onCategory(value: String) = _uiState.update { it.copy(categoryLabel = value) }

    fun onAvailability(value: String) = _uiState.update { it.copy(availabilityLabel = value) }

    fun onPrice(value: String) = _uiState.update {
        it.copy(priceText = value.filter(Char::isDigit).take(9), priceError = null)
    }

    fun onWidth(value: String) = _uiState.update {
        it.copy(widthText = value.filter(Char::isDigit).take(4), widthError = null)
    }

    fun onHeight(value: String) = _uiState.update {
        it.copy(heightText = value.filter(Char::isDigit).take(4), heightError = null)
    }

    fun onMaterials(value: String) = _uiState.update { it.copy(materials = value, materialsError = null) }

    fun save() {
        val current = _uiState.value
        val source = original ?: return
        if (!current.isAdmin || current.saving) return
        val price = current.priceText.toIntOrNull() ?: 0
        val width = current.widthText.toIntOrNull() ?: 0
        val height = current.heightText.toIntOrNull() ?: 0
        val category = ProductCategory.entries.firstOrNull { it.label == current.categoryLabel }
        val availability = Availability.entries.firstOrNull { it.label == current.availabilityLabel }
        val next = current.copy(
            nameError = if (current.name.isBlank()) "Escribe el nombre." else null,
            descriptionError = if (current.description.isBlank()) "Escribe la descripción." else null,
            priceError = if (price <= 0) "Indica un precio mayor que cero." else null,
            widthError = if (width <= 0) "Indica el ancho en centímetros." else null,
            heightError = if (height <= 0) "Indica el alto en centímetros." else null,
            materialsError = if (current.materials.isBlank()) "Indica los materiales." else null,
        )
        val hasFieldError = listOf(
            next.nameError,
            next.descriptionError,
            next.priceError,
            next.widthError,
            next.heightError,
            next.materialsError,
        ).any { it != null }
        if (hasFieldError || category == null || availability == null) {
            _uiState.value = next
            return
        }
        _uiState.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = repository.updateProduct(
                source.copy(
                    name = current.name.trim(),
                    description = current.description.trim(),
                    category = category,
                    availability = availability,
                    priceClp = price,
                    widthCm = width,
                    heightCm = height,
                    materials = current.materials.trim(),
                ),
            )
            _uiState.update {
                if (result.isSuccess) {
                    it.copy(saving = false, saved = true)
                } else {
                    it.copy(
                        saving = false,
                        saved = false,
                        nameError = "Sin conexión con el servidor. No se pudo guardar.",
                    )
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                ProductEditViewModel(
                    repository = container.repository,
                    session = container.session,
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }
}

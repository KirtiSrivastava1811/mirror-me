package com.example.mirrormeai.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mirrormeai.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MirrorMeUiState(
    val isLoading: Boolean = false,
    val user: User = User(),
    val twin: DigitalTwin? = null,
    val bodyProfile: BodyProfile = BodyProfile(),
    val selfieUri: String? = null,
    val wardrobe: List<WardrobeItem> = emptyList(),
    val stylistMessages: List<StylistMessage> = emptyList(),
    val importedProduct: Product? = null,
    val notice: String? = null,
    val error: String? = null
)

@HiltViewModel
class MirrorMeViewModel @Inject constructor(
    private val twinRepository: TwinRepository,
    private val stylistRepository: StylistRepository,
    private val shoppingRepository: ShoppingRepository,
    private val wardrobeRepository: WardrobeRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MirrorMeUiState())
    val state: StateFlow<MirrorMeUiState> = combine(_state, wardrobeRepository.observeItems()) { state, wardrobe ->
        state.copy(wardrobe = wardrobe)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MirrorMeUiState())

    fun setSelfie(uri: String?) { _state.update { it.copy(selfieUri = uri, notice = "Selfie selected. No full-body photo is required.") } }
    fun updateProfile(profile: BodyProfile) { _state.update { it.copy(bodyProfile = profile) } }
    fun generateTwin() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { twinRepository.generateTwin(_state.value.selfieUri, _state.value.bodyProfile) }
                .onSuccess { _state.update { s -> s.copy(twin = it, isLoading = false, notice = "Digital twin generated with approximate proportions.") } }
                .onFailure { _state.update { s -> s.copy(isLoading = false, error = it.message ?: "Could not generate twin.") } }
        }
    }
    fun saveProduct(product: Product) {
        viewModelScope.launch { wardrobeRepository.save(WardrobeItem(product.id, product.name, product.category, product.color, "Mock import")); _state.update { it.copy(notice = "Saved to wardrobe.") } }
    }
    fun toggleFavorite(id: String) {
        viewModelScope.launch { wardrobeRepository.toggleFavorite(id) }
    }
    fun deleteItem(item: WardrobeItem) { viewModelScope.launch { wardrobeRepository.delete(item) } }
    fun clearWardrobe() { viewModelScope.launch { wardrobeRepository.clear(); _state.update { it.copy(notice = "Wardrobe cleared.") } } }
    fun sendStylist(message: String, occasion: String, budget: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(stylistMessages = it.stylistMessages + StylistMessage(true, message), isLoading = true) }
            val reply = stylistRepository.reply(message, occasion, budget)
            _state.update { it.copy(stylistMessages = it.stylistMessages + StylistMessage(false, reply), isLoading = false) }
        }
    }
    fun importProduct(input: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val product = shoppingRepository.importProduct(input)
            _state.update { it.copy(importedProduct = product, isLoading = false, notice = "Mock product imported. Connect a backend for real URL/image parsing.") }
        }
    }
    fun clearNotice() { _state.update { it.copy(notice = null, error = null) } }
}

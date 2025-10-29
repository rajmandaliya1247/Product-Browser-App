package com.revest.productbrowser.presentation

import com.revest.productbrowser.DI
import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.usecase.GetProductDetailUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProductDetailViewModel(
    private val getProductDetailUseCase: GetProductDetailUseCase = DI.getProductDetailUseCase
) : KMMViewModel() {

    private val _state = MutableStateFlow(ProductDetailState(isLoading = true))
    val state: StateFlow<ProductDetailState> = _state

    fun loadProductDetail(productId: Int) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            getProductDetailUseCase(productId).onSuccess { product ->
                _state.update { it.copy(product = product, isLoading = false) }
            }.onFailure { error ->
                _state.update { it.copy(error = error.message, isLoading = false) }
            }
        }
    }
}

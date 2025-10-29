package com.revest.productbrowser.presentation

import com.revest.productbrowser.DI
import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.usecase.GetProductsUseCase
import com.revest.productbrowser.domain.usecase.SearchProductsUseCase
import com.revest.productbrowser.domain.usecase.GetCategoriesUseCase
import com.revest.productbrowser.domain.usecase.GetProductsByCategoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductListState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSearchBarVisible: Boolean = false,
    val searchQuery: String = "",
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null
)

class ProductListViewModel(
    private val getProductsUseCase: GetProductsUseCase = DI.getProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase = DI.searchProductsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase = DI.getCategoriesUseCase,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase = DI.getProductsByCategoryUseCase
) : KMMViewModel() {

    private val _state = MutableStateFlow(ProductListState())
    val state: StateFlow<ProductListState> = _state

    init {
        loadProducts()
        loadCategories()
    }

    fun loadProducts() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = if (_state.value.selectedCategory != null) {
                getProductsByCategoryUseCase(_state.value.selectedCategory!!)
            } else {
                getProductsUseCase()
            }

            result.onSuccess { products: List<Product> ->
                _state.update { it.copy(products = products, isLoading = false) }
            }.onFailure { error: Throwable ->
                _state.update { it.copy(error = error.message, isLoading = false) }
            }
        }
    }

    fun toggleSearchBar() {
        _state.update { it.copy(isSearchBarVisible = !it.isSearchBarVisible, searchQuery = "") }
        if (!_state.value.isSearchBarVisible) {
            loadProducts() // Reload products when search is closed
        }
    }

    fun onSearchQueryChange(query: String) {
        println("onSearchQueryChange Log: $query")
        _state.update { it.copy(searchQuery = query) }
        println("onSearchQueryChange Log: ${_state.value.searchQuery}")
        if (query.isNotEmpty()){
            searchProducts()
        }
    }

    fun searchProducts() {
        println("onSearchQueryChange Log: ${_state.value.searchQuery}")
        val query = _state.value.searchQuery
        if (query.isBlank()) {
            println("query Log: $query")
            loadProducts()
            return
        }

        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            searchProductsUseCase(query).onSuccess { products: List<Product> ->
                _state.update { it.copy(products = products, isLoading = false) }
            }.onFailure { error: Throwable ->
                _state.update { it.copy(error = error.message, isLoading = false) }
            }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            getCategoriesUseCase().onSuccess { categories: List<String> ->
                _state.update { it.copy(categories = categories) }
            }.onFailure { error: Throwable ->
                // Log error but don't stop the app
                println("Failed to load categories: ${error.message}")
            }
        }
    }

    fun selectCategory(category: String?) {
        _state.update { it.copy(selectedCategory = category, searchQuery = "") }
        loadProducts()
    }
}

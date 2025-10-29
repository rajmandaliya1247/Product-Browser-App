package com.revest.productbrowser.domain.usecase

import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.repository.ProductRepository

class SearchProductsUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(
        query: String,
        skip: Int = 0,
        limit: Int = 30
    ): Result<List<Product>> {
        return try {
            val products = repository.searchProducts(query, skip, limit)
            Result.success(products)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

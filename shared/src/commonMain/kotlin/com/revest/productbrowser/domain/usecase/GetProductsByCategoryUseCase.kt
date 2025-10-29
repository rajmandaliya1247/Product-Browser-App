package com.revest.productbrowser.domain.usecase

import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.repository.ProductRepository

class GetProductsByCategoryUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(category: String): Result<List<Product>> {
        return try {
            val products = repository.getProductsByCategory(category)
            Result.success(products)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

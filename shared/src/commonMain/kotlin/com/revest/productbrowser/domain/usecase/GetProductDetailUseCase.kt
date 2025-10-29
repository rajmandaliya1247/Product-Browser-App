package com.revest.productbrowser.domain.usecase

import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.repository.ProductRepository

class GetProductDetailUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(id: Int): Result<Product> {
        return try {
            val product = repository.getProductDetail(id)
            Result.success(product)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

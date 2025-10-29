package com.revest.productbrowser.domain.usecase

import com.revest.productbrowser.domain.repository.ProductRepository

class GetCategoriesUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Result<List<String>> {
        return try {
            val categories = repository.getCategories()
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

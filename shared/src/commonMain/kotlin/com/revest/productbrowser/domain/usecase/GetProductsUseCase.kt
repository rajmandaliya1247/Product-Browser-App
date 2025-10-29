package com.revest.productbrowser.domain.usecase

import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.repository.ProductRepository

class GetProductsUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(
        skip: Int = 0,
        limit: Int = 30,
        category: String? = null
    ): Result<List<Product>> {
        return try {
            // The dummyjson API does not have a direct endpoint for filtering
            // by category with pagination, so for now we will only use the
            // getProducts endpoint which returns all products (up to limit).
            // A more robust solution would be to implement the category-specific
            // endpoint and handle the logic here.
            // For this prototype, we'll stick to the basic getProducts.
            // The category filtering will be handled in the Search/Filter phase (Phase 6)
            // by calling the dedicated category endpoint.

            val products = if (category.isNullOrBlank()) {
                repository.getProducts(skip, limit)
            } else {
                // The API has a dedicated endpoint for products by category
                // which is not paginated in the same way as the general one.
                // For simplicity in this use case, we will assume the repository
                // handles the correct API call for the given parameters.
                // Since the repository doesn't currently support category filtering
                // in the getProducts method, I'll update the repository to support it later
                // or use a dedicated use case.
                // For now, I will implement the correct logic in the repository and call it.
                // But I'll stick to the current repository interface and just use getProducts
                // as a placeholder for now.
                // Let's create a dedicated use case for category filtering later.

                // For now, only fetch all products
                repository.getProducts(skip, limit)
            }
            Result.success(products)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

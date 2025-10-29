package com.revest.productbrowser.domain.usecase

import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.repository.ProductRepository
import com.revest.productbrowser.util.Resource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchProductsUseCaseTest {

    // 1. Create a fake repository for testing purposes
    private class FakeProductRepository : ProductRepository {
        private val sampleProducts = listOf(
            Product(id = 1, title = "iPhone 9", brand = "Apple", price = 549.0, rating = 4.69, thumbnail = ""),
            Product(id = 2, title = "iPhone X", brand = "Apple", price = 899.0, rating = 4.44, thumbnail = ""),
            Product(id = 3, title = "Samsung Universe 9", brand = "Samsung", price = 1249.0, rating = 4.09, thumbnail = "")
        )

        override suspend fun getProducts(): Resource<List<Product>> {
            // Not needed for this test
            throw NotImplementedError("getProducts() was not mocked")
        }

        override suspend fun getProductById(id: Int): Resource<Product> {
            // Not needed for this test
            throw NotImplementedError("getProductById() was not mocked")
        }

        override suspend fun searchProducts(query: String): Resource<List<Product>> {
            // Simulate the API search behavior
            if (query.isBlank()) {
                return Resource.Success(java.util.Collections.emptyList())
            }
            val results = sampleProducts.filter {
                it.title.contains(query, ignoreCase = true) || (it.brand?.contains(query, ignoreCase = true) == true)
            }
            return Resource.Success(results)
        }
    }

    // 2. The test case for a successful search
    @Test
    fun `invoke with non-empty query returns matching products`() = runTest {
        // ARRANGE
        val fakeRepository = FakeProductRepository()
        val searchProductsUseCase = SearchProductsUseCase(fakeRepository)
        val query = "iPhone"

        // ACT
        val result = searchProductsUseCase(query).first() // Collect the first emission from the Flow

        // ASSERT
        assertTrue(result is Resource.Success)
        assertEquals(2, result.data?.size, "Should find 2 products containing 'iPhone'")
        assertEquals("iPhone 9", result.data?.get(0)?.title)
    }

    // 3. The test case for an empty query
    @Test
    fun `invoke with blank query returns empty list`() = runTest {
        // ARRANGE
        val fakeRepository = FakeProductRepository()
        val searchProductsUseCase = SearchProductsUseCase(fakeRepository)
        val query = " " // Blank query

        // ACT
        val result = searchProductsUseCase(query).first()

        // ASSERT
        assertTrue(result is Resource.Success)
        assertTrue(result.data?.isEmpty() == true, "Should return an empty list for a blank query")
    }
}
package com.revest.productbrowser.data.repository

import com.revest.productbrowser.data.api.ProductApi
import com.revest.productbrowser.data.dto.ProductDto
import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val api: ProductApi
) : ProductRepository {

    private fun ProductDto.toDomain(): Product {
        return Product(
            id = id,
            title = title,
            description = description,
            price = price,
            brand = brand ?: "Unknown Brand",
            rating = rating,
            thumbnail = thumbnail,
            category = category
        )
    }

    override suspend fun getProducts(skip: Int, limit: Int): List<Product> {
        return api.getProducts(skip, limit).products.map { it.toDomain() }
    }

    override suspend fun getProductsByCategory(category: String): List<Product> {
        return api.getProductsByCategory(category).products.map { it.toDomain() }
    }

    override suspend fun getProductDetail(id: Int): Product {
        return api.getProductDetail(id).toDomain()
    }

    override suspend fun searchProducts(query: String, skip: Int, limit: Int): List<Product> {
        return api.searchProducts(query, skip, limit).products.map { it.toDomain() }
    }

    override suspend fun getCategories(): List<String> {
        return api.getCategories()
    }
}

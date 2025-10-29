package com.revest.productbrowser.domain.repository

import com.revest.productbrowser.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(skip: Int, limit: Int): List<Product>
    suspend fun getProductsByCategory(category: String): List<Product>
    suspend fun getProductDetail(id: Int): Product
    suspend fun searchProducts(query: String, skip: Int, limit: Int): List<Product>
    suspend fun getCategories(): List<String>
}

package com.revest.productbrowser.data.api

import com.revest.productbrowser.data.dto.ProductDto
import com.revest.productbrowser.data.dto.ProductListResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

interface ProductApi {
    suspend fun getProducts(skip: Int, limit: Int): ProductListResponse
    suspend fun getProductDetail(id: Int): ProductDto
    suspend fun searchProducts(query: String, skip: Int, limit: Int): ProductListResponse
    suspend fun getProductsByCategory(category: String): ProductListResponse
    suspend fun getCategories(): List<String>
}

class ProductApiImpl : ProductApi {
    private val BASE_URL = "https://dummyjson.com"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("Ktor API Log: $message")
                }
            }
            level = LogLevel.ALL
        }
    }

    override suspend fun getProducts(skip: Int, limit: Int): ProductListResponse {
        return client.get("$BASE_URL/products") {
            parameter("skip", skip)
            parameter("limit", limit)
        }.body()
    }

    override suspend fun getProductDetail(id: Int): ProductDto {
        return client.get("$BASE_URL/products/$id").body()
    }

    override suspend fun searchProducts(query: String, skip: Int, limit: Int): ProductListResponse {
        return client.get("$BASE_URL/products/search") {
            parameter("q", query)
            parameter("skip", skip)
            parameter("limit", limit)
        }.body()
    }

    override suspend fun getProductsByCategory(category: String): ProductListResponse {
        return client.get("$BASE_URL/products/category/$category").body()
    }

    override suspend fun getCategories(): List<String> {
        return client.get("$BASE_URL/products/categories").body()
    }
}

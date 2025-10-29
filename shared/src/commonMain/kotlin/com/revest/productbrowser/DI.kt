package com.revest.productbrowser

import com.revest.productbrowser.data.api.ProductApiImpl
import com.revest.productbrowser.data.repository.ProductRepositoryImpl
import com.revest.productbrowser.domain.repository.ProductRepository
import com.revest.productbrowser.domain.usecase.*

object DI {
    // Data Layer
    private val productApi by lazy { ProductApiImpl() }
    private val productRepository: ProductRepository by lazy { ProductRepositoryImpl(productApi) }

    // Domain Layer
    val getProductsUseCase by lazy { GetProductsUseCase(productRepository) }
    val getProductDetailUseCase by lazy { GetProductDetailUseCase(productRepository) }
    val searchProductsUseCase by lazy { SearchProductsUseCase(productRepository) }
    val getCategoriesUseCase by lazy { GetCategoriesUseCase(productRepository) }
    val getProductsByCategoryUseCase by lazy { GetProductsByCategoryUseCase(productRepository) }
}

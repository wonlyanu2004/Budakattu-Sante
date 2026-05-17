package com.example.budakattu_sante

import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao,
    private val apiService: ApiService
) {
    // 1. Get all products from local DB (Room handles updates via Flow)
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()

    // 2. Save locally first (Offline-First)
    suspend fun insertProduct(product: ProductEntity) {
        productDao.insertProduct(product)
    }

    // 3. Sync unsynced products with the Node.js backend
    suspend fun syncProducts(): Result<Unit> {
        return try {
            val unsynced = productDao.getUnsyncedProducts()
            for (product in unsynced) {
                val request = ProductRequest(
                    name = product.name,
                    material = product.material,
                    description = product.description,
                    price = product.price,
                    quality = product.quality,
                    sourceFamilyName = product.sourceFamilyName,
                    villageName = product.villageName,
                    stockLimit = product.stockLimit
                )
                
                val response = apiService.addProduct(request)
                if (response.success) {
                    productDao.markAsSynced(product.id)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

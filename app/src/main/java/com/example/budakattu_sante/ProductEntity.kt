package com.example.budakattu_sante

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val material: String = "",
    val description: String,
    val price: String,
    val quality: String,
    val sourceFamilyName: String,
    val villageName: String,
    val stockLimit: Int,
    val imageUri: String? = null, // Path to local image
    val isPreOrder: Boolean = false,
    val isSynced: Boolean = false
)

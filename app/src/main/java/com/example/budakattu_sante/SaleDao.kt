package com.example.budakattu_sante

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Insert
    suspend fun insertSale(sale: SaleEntity)

    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT SUM(totalPrice) FROM sales")
    fun getTotalEarnings(): Flow<Int?>

    @Query("SELECT SUM(quantity) FROM sales")
    fun getTotalProductsSold(): Flow<Int?>
}

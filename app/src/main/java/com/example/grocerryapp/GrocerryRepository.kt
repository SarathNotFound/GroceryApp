package com.example.grocerryapp


class GrocerryRepository(private val db: GrocerryDatabase) {

    suspend fun insert(item: GrocerryItems) = db.getGrocerryDao().insert(item)
    suspend fun update(item: GrocerryItems) = db.getGrocerryDao().update(item)
    suspend fun delete(item: GrocerryItems) = db.getGrocerryDao().delete(item)

    fun allGroceryItems() = db.getGrocerryDao().getAllGrocerryItems()

}
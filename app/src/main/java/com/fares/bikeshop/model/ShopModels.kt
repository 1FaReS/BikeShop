package com.fares.bikeshop.model

import androidx.annotation.DrawableRes
import com.fares.bikeshop.R

enum class ProductCategory(val label: String) {
    All("All"),
    Road("Road"),
    Mountain("Mountain"),
    Helmet("Helmet"),
    Accessories("Accessories"),
}

data class BikeProduct(
    val id: Int,
    val name: String,
    val type: String,
    val price: Double,
    val category: ProductCategory,
    @DrawableRes val image: Int,
    val description: String,
    val specifications: List<Pair<String, String>>,
)

data class CartLine(
    val product: BikeProduct,
    val quantity: Int,
)

data class CompletedOrder(
    val number: String,
    val itemCount: Int,
    val total: Double,
)

data class ShopUiState(
    val products: List<BikeProduct> = sampleProducts,
    val selectedCategory: ProductCategory = ProductCategory.All,
    val searchQuery: String = "",
    val favorites: Set<Int> = emptySet(),
    val cart: Map<Int, Int> = emptyMap(),
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val orderConfirmationVisible: Boolean = false,
    val completedOrders: List<CompletedOrder> = emptyList(),
) {
    val visibleProducts: List<BikeProduct>
        get() = products.filter { product ->
            val matchesCategory = selectedCategory == ProductCategory.All || product.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.type.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }

    val cartLines: List<CartLine>
        get() = cart.mapNotNull { (id, quantity) ->
            products.firstOrNull { it.id == id }?.let { CartLine(it, quantity) }
        }

    val itemCount: Int get() = cart.values.sum()
    val subtotal: Double get() = cartLines.sumOf { it.product.price * it.quantity }
    val delivery: Double get() = if (subtotal == 0.0 || subtotal >= 2_000.0) 0.0 else 49.99
    val discount: Double get() = if (promoApplied) subtotal * 0.30 else 0.0
    val total: Double get() = (subtotal + delivery - discount).coerceAtLeast(0.0)
}

val sampleProducts = listOf(
    BikeProduct(
        id = 1,
        name = "PEUGEOT - LR01",
        type = "Road Bike",
        price = 1_999.99,
        category = ProductCategory.Road,
        image = R.drawable.bike_road,
        description = "The LR01 uses the same design as the most iconic bikes from Peugeot Cycles' 130-year history and combines it with agile, dynamic performance that's perfectly suited to navigating today's cities.",
        specifications = listOf("Frame" to "Vintage steel", "Drivetrain" to "Shimano Claris 16-speed", "Weight" to "11.3 kg"),
    ),
    BikeProduct(
        id = 2,
        name = "PILOT - CHROMOLY 520",
        type = "Mountain Bike",
        price = 3_999.99,
        category = ProductCategory.Mountain,
        image = R.drawable.bike_black,
        description = "A confident all-road machine built around a durable chromoly frame, balanced geometry, and dependable components for everyday rides and weekend escapes.",
        specifications = listOf("Frame" to "Chromoly 520", "Wheels" to "29 inch", "Brakes" to "Hydraulic disc"),
    ),
    BikeProduct(
        id = 3,
        name = "SMITH - Trade",
        type = "Road Helmet",
        price = 120.00,
        category = ProductCategory.Helmet,
        image = R.drawable.helmet,
        description = "A lightweight road helmet with generous airflow, an adjustable fit system, and the coverage you need for daily training.",
        specifications = listOf("Shell" to "Polycarbonate", "Fit" to "Dial adjustment", "Ventilation" to "18 vents"),
    ),
    BikeProduct(
        id = 4,
        name = "KONA - Libre",
        type = "Electric Bike",
        price = 2_849.00,
        category = ProductCategory.Road,
        image = R.drawable.bike_modern,
        description = "A clean, modern city bike with electric assistance, integrated lighting, and a comfortable upright ride.",
        specifications = listOf("Range" to "Up to 80 km", "Motor" to "250 W", "Battery" to "Removable 500 Wh"),
    ),
)

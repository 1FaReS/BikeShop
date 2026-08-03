package com.fares.bikeshop.model

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class BikeShopViewModel : ViewModel() {
    private val screenState = mutableStateOf(ShopUiState())
    val state: State<ShopUiState> = screenState

    fun selectCategory(category: ProductCategory) = updateState { copy(selectedCategory = category) }

    fun updateSearch(query: String) = updateState { copy(searchQuery = query) }

    fun toggleFavorite(productId: Int) = updateState {
        if (products.none { it.id == productId }) return@updateState this
        copy(favorites = if (productId in favorites) favorites - productId else favorites + productId)
    }

    fun addToCart(productId: Int) = updateState {
        if (products.none { it.id == productId }) return@updateState this
        copy(
            cart = cart + (productId to ((cart[productId] ?: 0) + 1)),
            orderConfirmationVisible = false,
        )
    }

    fun increment(productId: Int) = addToCart(productId)

    fun decrement(productId: Int) = updateState {
        val quantity = cart[productId] ?: return@updateState this
        val newCart = if (quantity <= 1) cart - productId else cart + (productId to quantity - 1)
        if (newCart.isEmpty()) {
            copy(cart = emptyMap(), promoCode = "", promoApplied = false)
        } else {
            copy(cart = newCart)
        }
    }

    fun updatePromo(code: String) = updateState { copy(promoCode = code, promoApplied = false) }

    fun applyPromo(): Boolean {
        val accepted = state.value.cart.isNotEmpty() && state.value.promoCode.trim().equals("BIKE30", ignoreCase = true)
        updateState { copy(promoApplied = accepted) }
        return accepted
    }

    fun placeOrder() = updateState {
        if (cart.isEmpty()) return@updateState this
        val order = CompletedOrder(
            number = "BS-${1_001 + completedOrders.size}",
            itemCount = itemCount,
            total = total,
        )
        copy(
            cart = emptyMap(),
            promoCode = "",
            promoApplied = false,
            orderConfirmationVisible = true,
            completedOrders = listOf(order) + completedOrders,
        )
    }

    fun clearOrderConfirmation() = updateState { copy(orderConfirmationVisible = false) }

    private inline fun updateState(transform: ShopUiState.() -> ShopUiState) {
        screenState.value = screenState.value.transform()
    }
}

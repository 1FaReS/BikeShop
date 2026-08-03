package com.fares.bikeshop.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BikeShopViewModelTest {
    @Test
    fun cartQuantitiesAndTotalsStayConsistent() {
        val viewModel = BikeShopViewModel()

        viewModel.addToCart(1)
        viewModel.addToCart(1)
        viewModel.addToCart(3)

        assertEquals(3, viewModel.state.value.itemCount)
        assertEquals(4_119.98, viewModel.state.value.subtotal, 0.01)
        assertEquals(0.0, viewModel.state.value.delivery, 0.01)

        viewModel.decrement(1)
        assertEquals(2, viewModel.state.value.itemCount)
    }

    @Test
    fun onlyBike30AppliesTheDiscount() {
        val viewModel = BikeShopViewModel()
        viewModel.addToCart(1)
        viewModel.updatePromo("nope")
        assertFalse(viewModel.applyPromo())

        viewModel.updatePromo("bike30")
        assertTrue(viewModel.applyPromo())
        assertEquals(599.997, viewModel.state.value.discount, 0.01)
    }

    @Test
    fun placingOrderClearsTheCart() {
        val viewModel = BikeShopViewModel()
        viewModel.addToCart(2)
        viewModel.placeOrder()

        assertTrue(viewModel.state.value.orderConfirmationVisible)
        assertTrue(viewModel.state.value.cart.isEmpty())
        assertEquals(1, viewModel.state.value.completedOrders.size)

        viewModel.clearOrderConfirmation()
        assertFalse(viewModel.state.value.orderConfirmationVisible)
        assertEquals(1, viewModel.state.value.completedOrders.size)
    }

    @Test
    fun emptyingTheCartClearsPromoState() {
        val viewModel = BikeShopViewModel()
        viewModel.addToCart(1)
        viewModel.updatePromo("BIKE30")
        assertTrue(viewModel.applyPromo())

        viewModel.decrement(1)

        assertTrue(viewModel.state.value.cart.isEmpty())
        assertEquals("", viewModel.state.value.promoCode)
        assertFalse(viewModel.state.value.promoApplied)
    }

    @Test
    fun invalidProductsAndEmptyOrdersAreIgnored() {
        val viewModel = BikeShopViewModel()

        viewModel.addToCart(999)
        viewModel.toggleFavorite(999)
        viewModel.placeOrder()

        assertTrue(viewModel.state.value.cart.isEmpty())
        assertTrue(viewModel.state.value.favorites.isEmpty())
        assertTrue(viewModel.state.value.completedOrders.isEmpty())
    }
}

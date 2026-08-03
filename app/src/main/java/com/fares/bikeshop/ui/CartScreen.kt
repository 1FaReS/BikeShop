package com.fares.bikeshop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fares.bikeshop.model.CartLine
import com.fares.bikeshop.model.ShopUiState
import com.fares.bikeshop.ui.theme.Muted
import com.fares.bikeshop.ui.theme.Night
import com.fares.bikeshop.ui.theme.Sky

@Composable
fun CartScreen(
    state: ShopUiState,
    onBack: () -> Unit,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onPromoChange: (String) -> Unit,
    onApplyPromo: () -> Boolean,
    onCheckout: () -> Unit,
    onContinueShopping: () -> Unit,
) {
    var promoFeedback by remember { mutableStateOf<String?>(null) }

    ShopBackdrop(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GradientIconButton(Icons.Rounded.ArrowBackIosNew, "Back", onBack)
                Text(
                    "My Shopping Cart",
                    modifier = Modifier.weight(1f),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (state.cartLines.isEmpty()) {
                EmptyState(
                    title = "Your cart is empty",
                    message = "Choose a bike or piece of gear to get started.",
                    icon = Icons.Rounded.ShoppingCart,
                    modifier = Modifier.weight(1f),
                )
                GradientButton(
                    text = "Continue Shopping",
                    onClick = onContinueShopping,
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.cartLines, key = { it.product.id }) { line ->
                        CartLineItem(line, onIncrement, onDecrement)
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (state.delivery == 0.0) "Your cart qualifies for free shipping" else "Add ${(2_000.0 - state.subtotal).asCurrency()} for free shipping",
                            color = Muted,
                            fontSize = 12.sp,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = state.promoCode,
                                onValueChange = {
                                    onPromoChange(it)
                                    promoFeedback = null
                                },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Bike30", color = Muted) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Night,
                                    unfocusedContainerColor = Night,
                                    focusedIndicatorColor = Sky,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                            )
                            GradientButton(
                                text = "Apply",
                                onClick = { promoFeedback = if (onApplyPromo()) "30% discount applied" else "Promo code not recognized" },
                                modifier = Modifier.size(width = 96.dp, height = 52.dp),
                            )
                        }
                        promoFeedback?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, color = if (state.promoApplied) Sky else Color(0xFFFF8A9B), fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(18.dp))
                        SummaryRow("Subtotal", state.subtotal.asCurrency())
                        SummaryRow("Delivery Fee", if (state.delivery == 0.0) "$0" else state.delivery.asCurrency())
                        SummaryRow("Discount", if (state.discount == 0.0) "$0" else "-${state.discount.asCurrency()}")
                        Spacer(Modifier.height(8.dp))
                        SummaryRow("Total", state.total.asCurrency(), emphasized = true)
                        Spacer(Modifier.height(18.dp))
                    }
                }
                GradientButton(
                    text = "Checkout",
                    onClick = onCheckout,
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun CartLineItem(line: CartLine, onIncrement: (Int) -> Unit, onDecrement: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Night.copy(alpha = 0.8f)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(78.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF313A4C)),
            contentAlignment = Alignment.Center,
        ) {
            ProductArtwork(line.product, Modifier.fillMaxSize().padding(6.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(line.product.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(line.product.price.asCurrency(), color = Sky, fontSize = 13.sp)
        }
        QuantityButton(Icons.Rounded.Add) { onIncrement(line.product.id) }
        Text(line.quantity.toString(), modifier = Modifier.padding(horizontal = 8.dp), color = Color.White, fontWeight = FontWeight.Bold)
        QuantityButton(Icons.Rounded.Remove) { onDecrement(line.product.id) }
    }
}

@Composable
private fun QuantityButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(AccentBrush).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasized: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = if (emphasized) Color.White else Muted, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(value, color = if (emphasized) Sky else Color.White, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
    }
}

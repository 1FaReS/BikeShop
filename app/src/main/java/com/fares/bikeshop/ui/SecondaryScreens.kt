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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fares.bikeshop.model.ShopUiState
import com.fares.bikeshop.model.CompletedOrder
import com.fares.bikeshop.ui.theme.Muted
import com.fares.bikeshop.ui.theme.Night
import com.fares.bikeshop.ui.theme.Sky

@Composable
fun ExploreScreen(state: ShopUiState, onProductSelected: (Int) -> Unit) {
    ShopBackdrop(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Explore", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Four products chosen for city rides and weekend escapes.", color = Muted)
                Spacer(Modifier.height(14.dp))
            }
            items(state.products, key = { it.id }) { product ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Night.copy(alpha = 0.85f)).clickable { onProductSelected(product.id) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProductArtwork(product, Modifier.size(94.dp))
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(product.type, color = Muted, fontSize = 12.sp)
                        Text(product.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(product.price.asCurrency(), color = Sky)
                    }
                    Icon(Icons.Rounded.Explore, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    ShopBackdrop(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Profile", modifier = Modifier.fillMaxWidth(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(34.dp))
            Box(Modifier.size(96.dp).clip(CircleShape).background(AccentBrush), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Fares Rider", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Member since 2026", color = Muted)
            Spacer(Modifier.height(28.dp))
            ProfileRow(Icons.Rounded.LocationOn, "Shipping address", "Add your preferred address")
            ProfileRow(Icons.Rounded.Favorite, "Favorites", "Your saved bikes and gear")
            ProfileRow(Icons.Rounded.Description, "Order history", "Receipts and delivery status")
        }
    }
}

@Composable
private fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp).clip(RoundedCornerShape(18.dp)).background(Night.copy(alpha = 0.82f)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(AccentBrush), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White)
        }
        Column(Modifier.padding(start = 14.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun OrdersScreen(orders: List<CompletedOrder>) {
    ShopBackdrop(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("Orders", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(28.dp))
            if (orders.isNotEmpty()) {
                orders.forEach { order ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(20.dp)).background(Night).padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = Sky, modifier = Modifier.size(38.dp))
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text("Order ${order.number}", fontWeight = FontWeight.Bold)
                            Text("${order.itemCount} items · Preparing for shipment", color = Muted, fontSize = 13.sp)
                        }
                        Text(order.total.asCurrency(), color = Sky, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                EmptyState("No orders yet", "Completed purchases will appear here.", Icons.Rounded.Description)
            }
        }
    }
}

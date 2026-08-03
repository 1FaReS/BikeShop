package com.fares.bikeshop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fares.bikeshop.model.BikeProduct
import com.fares.bikeshop.model.ProductCategory
import com.fares.bikeshop.model.ShopUiState
import com.fares.bikeshop.ui.theme.Muted
import com.fares.bikeshop.ui.theme.Night
import com.fares.bikeshop.ui.theme.Sky

@Composable
fun HomeScreen(
    state: ShopUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (ProductCategory) -> Unit,
    onProductSelected: (Int) -> Unit,
    onFavorite: (Int) -> Unit,
    onCart: () -> Unit,
) {
    var searchVisible by remember { mutableStateOf(false) }

    ShopBackdrop(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Choose Your Bike", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GradientIconButton(Icons.Rounded.ShoppingCart, "Cart", onCart, badge = state.itemCount)
                            GradientIconButton(Icons.Rounded.Search, "Search", { searchVisible = !searchVisible })
                        }
                    }
                    if (searchVisible) {
                        Spacer(Modifier.height(14.dp))
                        TextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                            placeholder = { Text("Search bikes and gear", color = Muted) },
                            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Muted) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Night,
                                unfocusedContainerColor = Night,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    HeroCard(state.products.last(), onProductSelected)
                    Spacer(Modifier.height(18.dp))
                    CategoryRow(state.selectedCategory, onCategorySelected)
                    Spacer(Modifier.height(18.dp))
                }
            }

            if (state.visibleProducts.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState("No matches", "Try another search or category.", Icons.Rounded.Search)
                }
            } else {
                items(state.visibleProducts, key = { product -> product.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = product.id in state.favorites,
                        onClick = { onProductSelected(product.id) },
                        onFavorite = { onFavorite(product.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCard(product: BikeProduct, onProductSelected: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .shadow(16.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Night.copy(alpha = 0.9f))
            .clickable { onProductSelected(product.id) },
    ) {
        ProductArtwork(product, Modifier.fillMaxSize().padding(horizontal = 42.dp, vertical = 8.dp))
        Text(
            "30% Off",
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CategoryRow(selected: ProductCategory, onSelect: (ProductCategory) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ProductCategory.entries.forEach { category ->
            val active = category == selected
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) AccentBrush else androidx.compose.ui.graphics.Brush.linearGradient(listOf(Night, Night)))
                    .clickable { onSelect(category) }
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(category.label, color = if (active) Color.White else Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: BikeProduct,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .shadow(14.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Night.copy(alpha = 0.92f))
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(96.dp)) {
            ProductArtwork(product, Modifier.fillMaxSize().padding(4.dp))
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) Sky else Color.White,
                modifier = Modifier.align(Alignment.TopEnd).size(22.dp).clickable(onClick = onFavorite),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(product.type, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(product.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2)
        Spacer(Modifier.weight(1f))
        Text(product.price.asCurrency(), color = Sky, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

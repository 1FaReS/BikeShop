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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fares.bikeshop.model.BikeProduct
import com.fares.bikeshop.ui.theme.Muted
import com.fares.bikeshop.ui.theme.Night
import com.fares.bikeshop.ui.theme.Sky

@Composable
fun ProductScreen(
    product: BikeProduct,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onAddToCart: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ShopBackdrop(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GradientIconButton(Icons.Rounded.ArrowBackIosNew, "Back", onBack)
                Text(
                    product.name,
                    modifier = Modifier.weight(1f),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Night.copy(alpha = 0.75f)).clickable(onClick = onFavorite),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        "Favorite",
                        tint = if (isFavorite) Sky else Color.White,
                    )
                }
            }

            Box(Modifier.fillMaxWidth().weight(0.48f), contentAlignment = Alignment.Center) {
                ProductArtwork(product, Modifier.fillMaxSize().padding(horizontal = 38.dp, vertical = 12.dp))
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(3) { index ->
                        Box(
                            Modifier
                                .size(if (index == 0) 7.dp else 5.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (index == 0) Color.White else Color.White.copy(alpha = 0.35f)),
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().weight(0.52f),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Night.copy(alpha = 0.97f),
                shadowElevation = 20.dp,
            ) {
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DetailTab("Description", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                        DetailTab("Specification", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                    }
                    Spacer(Modifier.height(18.dp))
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Text(product.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        if (selectedTab == 0) {
                            Text(product.description, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
                        } else {
                            product.specifications.forEach { (label, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(label, color = Muted, fontSize = 14.sp)
                                    Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Text(product.price.asCurrency(), color = Sky, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        GradientButton("Add to Cart", onAddToCart, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTab(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF2D3950), Color(0xFF263044))) else androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF202632), Color(0xFF202632))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) Sky else Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

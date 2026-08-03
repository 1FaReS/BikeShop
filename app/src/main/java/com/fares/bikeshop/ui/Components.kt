package com.fares.bikeshop.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fares.bikeshop.model.BikeProduct
import com.fares.bikeshop.ui.theme.Indigo
import com.fares.bikeshop.ui.theme.Ink
import com.fares.bikeshop.ui.theme.Muted
import com.fares.bikeshop.ui.theme.Night
import com.fares.bikeshop.ui.theme.Sky
import java.text.NumberFormat
import java.util.Locale

val AccentBrush = Brush.linearGradient(
    colors = listOf(Sky, Indigo),
    start = Offset.Zero,
    end = Offset.Infinite,
)

data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

val BottomDestinations = listOf(
    BottomDestination("home", "Shop", Icons.Rounded.PedalBike),
    BottomDestination("explore", "Explore", Icons.Rounded.Explore),
    BottomDestination("cart", "Cart", Icons.Rounded.ShoppingCart),
    BottomDestination("profile", "Profile", Icons.Rounded.Person),
    BottomDestination("orders", "Orders", Icons.Rounded.Description),
)

@Composable
fun ShopBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.background(Ink)) {
        Canvas(Modifier.fillMaxSize()) {
            val accent = Path().apply {
                moveTo(size.width * 0.72f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(size.width * 0.36f, size.height)
                close()
            }
            drawPath(
                path = accent,
                brush = Brush.linearGradient(
                    colors = listOf(Sky.copy(alpha = 0.92f), Indigo.copy(alpha = 0.94f)),
                    start = Offset(size.width, 0f),
                    end = Offset(size.width * 0.48f, size.height),
                ),
            )
        }
        content()
    }
}

@Composable
fun GradientIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Int = 0,
) {
    Box(modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(12.dp, RoundedCornerShape(12.dp), ambientColor = Sky, spotColor = Indigo)
                .clip(RoundedCornerShape(12.dp))
                .background(AccentBrush)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        if (badge > 0) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).size(18.dp),
                shape = RoundedCornerShape(9.dp),
                color = Color(0xFFFF5D73),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(badge.coerceAtMost(9).toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val disabled = Brush.linearGradient(listOf(Color(0xFF465065), Color(0xFF3A4254)))
    Box(
        modifier = modifier
            .height(52.dp)
            .shadow(if (enabled) 12.dp else 0.dp, RoundedCornerShape(14.dp), ambientColor = Sky, spotColor = Indigo)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) AccentBrush else disabled)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ProductArtwork(
    product: BikeProduct,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Image(
        painter = painterResource(product.image),
        contentDescription = product.name,
        modifier = modifier,
        contentScale = contentScale,
    )
}

@Composable
fun BottomNavBar(
    selectedRoute: String,
    cartCount: Int,
    onSelect: (BottomDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = Night.copy(alpha = 0.98f),
        shadowElevation = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomDestinations.forEach { destination ->
                val selected = selectedRoute == destination.route
                val tint by animateColorAsState(if (selected) Color.White else Muted, label = "navTint")
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(if (selected) 10.dp else 0.dp, RoundedCornerShape(13.dp), spotColor = Indigo)
                        .clip(RoundedCornerShape(13.dp))
                        .then(if (selected) Modifier.background(AccentBrush) else Modifier)
                        .clickable { onSelect(destination) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(destination.icon, destination.label, tint = tint, modifier = Modifier.size(21.dp))
                    if (destination.route == "cart" && cartCount > 0) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd).size(17.dp),
                            color = Color(0xFFFF5D73),
                            shape = RoundedCornerShape(9.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(cartCount.coerceAtMost(9).toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState(title: String, message: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(AccentBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(message, color = Muted, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

fun Double.asCurrency(): String = NumberFormat.getCurrencyInstance(Locale.US).format(this)

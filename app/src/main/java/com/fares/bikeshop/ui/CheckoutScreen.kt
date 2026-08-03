package com.fares.bikeshop.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fares.bikeshop.model.ShopUiState
import com.fares.bikeshop.ui.theme.Muted
import com.fares.bikeshop.ui.theme.Night
import com.fares.bikeshop.ui.theme.Sky

@Composable
fun CheckoutScreen(
    state: ShopUiState,
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    onDone: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val valid = name.isNotBlank() && address.isNotBlank() && city.isNotBlank()

    ShopBackdrop(Modifier.fillMaxSize()) {
        if (state.orderConfirmationVisible) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier.size(92.dp).clip(RoundedCornerShape(30.dp)).background(AccentBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(48.dp))
                }
                Spacer(Modifier.height(24.dp))
                Text("Order confirmed", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("Your new ride is being prepared.", color = Muted)
                Spacer(Modifier.height(28.dp))
                GradientButton("Back to Shop", onDone, Modifier.fillMaxWidth())
            }
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GradientIconButton(Icons.Rounded.ArrowBackIosNew, "Back", onBack)
                    Text("Checkout", modifier = Modifier.weight(1f), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text("Shipping details", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    CheckoutField("Full name", name, { name = it }, attempted && name.isBlank())
                    Spacer(Modifier.height(12.dp))
                    CheckoutField("Street address", address, { address = it }, attempted && address.isBlank())
                    Spacer(Modifier.height(12.dp))
                    CheckoutField("City", city, { city = it }, attempted && city.isBlank())
                    Spacer(Modifier.height(24.dp))
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Night).padding(18.dp)) {
                        Column {
                            Text("Order summary", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            Text("${state.itemCount} items", color = Muted)
                            Spacer(Modifier.height(6.dp))
                            Text(state.total.asCurrency(), color = Sky, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                GradientButton(
                    text = "Place Order",
                    onClick = {
                        attempted = true
                        if (valid) onOrderPlaced()
                    },
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun CheckoutField(label: String, value: String, onValueChange: (String) -> Unit, isError: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = isError,
        supportingText = if (isError) ({ Text("Required") }) else null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Night,
            unfocusedContainerColor = Night,
            focusedIndicatorColor = Sky,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

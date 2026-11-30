
package com.shellfood.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shellfood.components.BottomNavigationBar
import com.shellfood.components.CuisineItem
import com.shellfood.components.FoodCard
import com.shellfood.components.OfferBanner
import com.shellfood.data.FoodItem
import com.shellfood.data.Order
import com.shellfood.viewmodel.CartViewModel
import com.shellfood.viewmodel.OrderViewModel
import java.util.UUID
import kotlin.math.roundToInt


//  HOME SCREEN
@Composable
fun HomeScreen(
    favoriteFoods: List<FoodItem>,
    onFavoriteClick: (FoodItem) -> Unit,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    cartViewModel: CartViewModel,
    orderViewModel: OrderViewModel,
    onOrderPlaced: (Order) -> Unit
) {
    val context = LocalContext.current

    var searchQuery by remember {
        mutableStateOf("")
    }
    var selectedFoodType by remember {
        mutableStateOf("All")
    }
    val foodItems = listOf(
        FoodItem(
            "burger_001",
            "Classic Burger",
            "Juicy burger with cheese",
            149,
            "🍔",
            false
        ),
        FoodItem(
            "pizza_001",
            "Veg Pizza",
            "Loaded with fresh vegetables",
            199,
            "🍕",
            true
        ),
        FoodItem(
            "biryani_001",
            "Chicken Biryani",
            "Aromatic dum biryani",
            249,
            "🍛",
            false
        ),
        FoodItem(
            "wrap_001",
            "Paneer Wrap",
            "Paneer with spicy sauces",
            129,
            "🌯",
            true
        )
    )
    val filteredFoods = foodItems.filter { food ->
        val matchesSearch =
            food.name.contains(searchQuery, ignoreCase = true)
        val matchesType = when (selectedFoodType) {
            "Veg" -> food.isVeg
            "Non-Veg" -> !food.isVeg
            else -> true
        }
        matchesSearch && matchesType
    }
    Scaffold(
        containerColor = Color(0xFFFFF8F0),
        bottomBar = {
            BottomNavigationBar(
                selectedItem = selectedTab,
                onItemSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF8F0))
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                // HOME TAB
                "Home" -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "DELIVER TO",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "📍 Your Location",
                                    color = Color(0xFFE86A16),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "👤",
                                fontSize = 28.sp
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text("Search food or restaurants")
                            },
                            leadingIcon = {
                                Text("🔍")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFE86A16),
                                unfocusedBorderColor = Color.LightGray
                            )
                        )
                    }
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Veg", "Non-Veg").forEach { type ->

                                FilterChip(
                                    selected = selectedFoodType == type,
                                    onClick = {
                                        selectedFoodType = type
                                    },
                                    label = {
                                        Text(type)
                                    }
                                )
                            }
                        }
                    }
                    item {
                        OfferBanner()
                    }
                    item {
                        Text(
                            text = "Explore Cuisines",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF292929)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CuisineItem("🍕", "Pizza")
                            CuisineItem("🍔", "Burgers")
                            CuisineItem("🍛", "Biryani")
                            CuisineItem("🍜", "Noodles")
                        }
                    }
                    item {
                        Text(
                            text = "Popular Near You",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF292929)
                        )
                    }
                    if (filteredFoods.isEmpty()) {
                        item {
                            Text(
                                text = "No food items found.",
                                color = Color.Gray
                            )
                        }
                    } else {
                        items(filteredFoods) { food ->
                            FoodCard(
                                food = food,

                                isFavorite = favoriteFoods.any {
                                    it.id == food.id
                                },
                                onFavoriteClick = {
                                    onFavoriteClick(food)
                                },
                                onAddToCart = {
                                    cartViewModel.addToCart(food)
                                }
                            )
                        }
                    }
                }
                // CART TAB
                "Cart" -> {
                    item {
                        CartScreen(
                            cartViewModel = cartViewModel,
                            onCheckoutClick = {
                                onTabSelected("Checkout")
                            }
                        )
                    }
                }
                // CHECKOUT TAB

                "Checkout" -> {
                    item {
                        CheckoutScreen(
                            cartViewModel = cartViewModel,
                            onBackClick = {
                                onTabSelected("Cart")
                            },
                            onPlaceOrder = { paymentMethod ->

                                val cartItems = cartViewModel.cartItems.value

                                if (cartItems.isNotEmpty()) {

                                    val subtotal = cartItems.sumOf {
                                        it.totalPrice
                                    }

                                    val deliveryFee = 30
                                    val tax = (subtotal * 0.05).roundToInt()
                                    val totalAmount = subtotal + deliveryFee + tax

                                    val order = Order(
                                        orderId = UUID.randomUUID()
                                            .toString()
                                            .take(8)
                                            .uppercase(),
                                        items = cartItems,
                                        subtotal = subtotal,
                                        deliveryFee = deliveryFee,
                                        tax = tax,
                                        totalAmount = totalAmount,
                                        paymentMethod = paymentMethod,
                                        orderStatus = "Confirmed"
                                    )

                                    orderViewModel.placeOrder(
                                        order = order,
                                        onSuccess = {
                                            cartViewModel.clearCart()
                                            onOrderPlaced(order)
                                        },
                                        onError = { message ->
                                            Toast.makeText(
                                                context,
                                                message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
                // FAVORITES TAB
                "Favorites" -> {
                    item {
                        Text(
                            text = "My Favorites ❤️",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF292929)
                        )
                        Text(
                            text = "Your saved food items",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                    if (favoriteFoods.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 60.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "💔",
                                    fontSize = 55.sp
                                )
                                Spacer(
                                    modifier = Modifier.height(12.dp)
                                )
                                Text(
                                    text = "No Favorites Yet!",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Add your favorite food from Home.",
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        items(favoriteFoods) { food ->
                            FoodCard(
                                food = food,
                                isFavorite = true,
                                onFavoriteClick = {
                                    onFavoriteClick(food)
                                },
                                onAddToCart = {
                                    cartViewModel.addToCart(food)
                                }
                            )
                        }
                    }
                }
                // ORDERS TAB
                "Orders" -> {
                    item {
                        MyOrdersScreen(
                            orderViewModel = orderViewModel
                        )
                    }
                }
                // PROFILE TAB
                "Profile" -> {
                    item {
                        Text(
                            text = "My Profile",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Your account details will appear here.",
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

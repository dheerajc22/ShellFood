package com.shellfood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shellfood.data.FavoriteDataStore
import com.shellfood.data.FoodItem
import com.shellfood.data.local.ShellFoodDatabase
import com.shellfood.data.repository.CartRepository
import com.shellfood.data.repository.OrderRepository
import com.shellfood.navigation.ShellFoodNavigation
import com.shellfood.ui.theme.ShellFoodTheme
import com.shellfood.viewmodel.CartViewModel
import com.shellfood.viewmodel.CartViewModelFactory
import com.shellfood.viewmodel.OrderViewModel
import com.shellfood.viewmodel.OrderViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShellFoodTheme {
                ShellFoodApp()
            }
        }
    }
    @Composable
    fun ShellFoodApp() {
        // Get application context
        val context = LocalContext.current
        // Initialize DataStore
        val favoriteDataStore = remember(context) {
            FavoriteDataStore(context)
        }
        // Initialize Room Database
        val database = remember(context) {
            ShellFoodDatabase.getDatabase(context)
        }
        // Initialize Cart Repository
        val cartRepository = remember(database) {
            CartRepository(database.cartDao())
        }
        // Initialize Cart ViewModel
        val cartViewModel: CartViewModel = viewModel(
            factory = CartViewModelFactory(cartRepository)
        )
        // Initialize Order Repository
        val orderRepository = remember(database) {
            OrderRepository(database)
        }
        // Initialize Order ViewModel
        val orderViewModel: OrderViewModel = viewModel(
            factory = OrderViewModelFactory(orderRepository)
        )
        // Observe saved favorite IDs
        val favoriteIds by favoriteDataStore.favoriteIds.collectAsState(
            initial = emptySet()
        )
        // Coroutine scope
        val coroutineScope = rememberCoroutineScope()
        // Food catalogue
        val foodItems = listOf(
            FoodItem(
                id = "burger_001",
                name = "Classic Burger",
                description = "Juicy burger with cheese",
                price = 149,
                emoji = "🍔",
                isVeg = false
            ),
            FoodItem(
                id = "pizza_001",
                name = "Veg Pizza",
                description = "Loaded with fresh vegetables",
                price = 199,
                emoji = "🍕",
                isVeg = true
            ),
            FoodItem(
                id = "biryani_001",
                name = "Chicken Biryani",
                description = "Aromatic dum biryani",
                price = 249,
                emoji = "🍛",
                isVeg = false
            ),
            FoodItem(
                id = "wrap_001",
                name = "Paneer Wrap",
                description = "Paneer with spicy sauces",
                price = 129,
                emoji = "🌯",
                isVeg = true
            )
        )
        // Convert saved IDs into food objects
        val favoriteFoods = foodItems.filter { food ->
            food.id in favoriteIds
        }
        // Start navigation
        ShellFoodNavigation(
            favoriteFoods = favoriteFoods,
            onFavoriteClick = { food ->
                coroutineScope.launch {
                    if (food.id in favoriteIds) {
                        favoriteDataStore.removeFavorite(food.id)
                    } else {
                        favoriteDataStore.addFavorite(food.id)
                    }
                }
            },
            cartViewModel = cartViewModel,
            orderViewModel = orderViewModel
        )
    }
}




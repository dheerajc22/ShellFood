package com.shellfood.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shellfood.screens.LoginScreen
import com.shellfood.screens.PhoneNumberScreen
import com.shellfood.screens.OtpScreen
import com.shellfood.screens.LoginSuccessfulScreen
import com.shellfood.data.FoodItem
import com.shellfood.data.Order
import com.shellfood.screens.HomeScreen
import com.shellfood.screens.OrderConfirmationScreen
import com.shellfood.viewmodel.CartViewModel
import com.shellfood.viewmodel.OrderViewModel

sealed class ShellFoodRoute(val route: String) {

    data object Login : ShellFoodRoute("login")
    data object Phone : ShellFoodRoute("phone")
    data object Otp : ShellFoodRoute("otp")
    data object LoginSuccess : ShellFoodRoute("login_success")

    data object Home : ShellFoodRoute("home")
    data object OrderConfirmation :
        ShellFoodRoute("order_confirmation")
}

@Composable
fun ShellFoodNavigation(
    favoriteFoods: List<FoodItem>,
    onFavoriteClick: (FoodItem) -> Unit,
    cartViewModel: CartViewModel,
    orderViewModel: OrderViewModel,
    navController: NavHostController = rememberNavController()
) {
    var phoneNumber by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") }
    var currentOrder by remember { mutableStateOf<Order?>(null) }
    var selectedTab by remember { mutableStateOf("Home") }

    NavHost(
        navController = navController,
        startDestination = ShellFoodRoute.Login.route
    ) {
        composable(ShellFoodRoute.Login.route) {
            LoginScreen(
                onGetStarted = {
                    navController.navigate(ShellFoodRoute.Phone.route)
                }
            )
        }
        composable(ShellFoodRoute.Phone.route) {
            PhoneNumberScreen(
                onBackClick = { navController.popBackStack() },
                onContinue = { enteredNumber ->
                    phoneNumber = enteredNumber
                    generatedOtp = (100000..999999).random().toString()
                    navController.navigate(ShellFoodRoute.Otp.route)
                }
            )
        }
        composable(ShellFoodRoute.Otp.route) {
            OtpScreen(
                phoneNumber = phoneNumber,
                generatedOtp = generatedOtp,
                onBackClick = { navController.popBackStack() },
                onResendOtp = {
                    generatedOtp = (100000..999999).random().toString()
                },
                onVerificationSuccess = {
                    navController.navigate(ShellFoodRoute.LoginSuccess.route) {
                        popUpTo(ShellFoodRoute.Login.route)
                    }
                }
            )
        }
        composable(ShellFoodRoute.LoginSuccess.route) {
            LoginSuccessfulScreen(
                onEnterApplication = {
                    navController.navigate(ShellFoodRoute.Home.route) {
                        popUpTo(ShellFoodRoute.Login.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(ShellFoodRoute.Home.route) {
            HomeScreen(
                favoriteFoods = favoriteFoods,
                onFavoriteClick = onFavoriteClick,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                cartViewModel = cartViewModel,
                orderViewModel = orderViewModel,
                onOrderPlaced = { order ->
                    currentOrder = order
                    selectedTab = "Home     "
                    navController.navigate(ShellFoodRoute.OrderConfirmation.route)
                }
            )
        }
        composable(ShellFoodRoute.OrderConfirmation.route) {
            currentOrder?.let { order ->
                OrderConfirmationScreen(
                    order = order,
                    onContinueShopping = {
                        currentOrder = null
                        selectedTab = "Home"
                        navController.navigate(ShellFoodRoute.Home.route) {
                            popUpTo(ShellFoodRoute.Home.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }
    }
}

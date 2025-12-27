package com.kotlincoders.nftexplorer.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kotlincoders.nftexplorer.home.presentation.coin_detail.CoinDetailScreen
import com.kotlincoders.nftexplorer.home.presentation.home.HomeScreen
import com.kotlincoders.nftexplorer.home.presentation.nft_detail.NftDetailScreen
import com.kotlincoders.nftexplorer.ui.splash.SplashScreen

@Composable
fun NavigationHost(
    navHostController: NavHostController
) {
    NavHost(
        navController = navHostController,
        startDestination = NavigationRoute.Splash.route
    ) {
        //splash
        composable(NavigationRoute.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navHostController.navigate(NavigationRoute.Home.route) {
                        popUpTo(NavigationRoute.Splash.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        //home
        composable(NavigationRoute.Home.route) {
            HomeScreen(onCoinDetail = {
                navHostController.navigate(NavigationRoute.Coindetail.route + "?coinId=$it")
            }, onNftDetail = {
                navHostController.navigate(NavigationRoute.Nftdetail.route + "?nftAddress=$it")
            })
        }
        //coin detail
        composable(
            NavigationRoute.Coindetail.route + "?coinId={coinId}",
            arguments = listOf(navArgument("coinId") {
                type = NavType.StringType
            })
        ) {
            CoinDetailScreen()
        }

        //nft detail
        composable(
            NavigationRoute.Nftdetail.route + "?nftAddress={nftAddress}",
            arguments = listOf(navArgument("nftAddress") {
                type = NavType.StringType
            })
        ) {
            NftDetailScreen()
        }
    }
}


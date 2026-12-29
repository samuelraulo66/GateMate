package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.GateMateRepository
import com.example.data.database.AppDatabase
import com.example.ui.screens.ApartmentSelectionScreen
import com.example.ui.screens.DeveloperDashboardScreen
import com.example.ui.screens.DeveloperLoginScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManageApartmentsScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.OwnerLoginScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TenantStatusScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.UpdateCenterScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GateMateViewModel
import com.example.ui.viewmodel.GateMateViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Force a clean launch (passing null to super.onCreate) in order to bypass
        // stale savedInstanceState unmarshalling crashes during package installs/updates.
        super.onCreate(null)
        
        // Initialize Database, Dao and Core Repository Pattern
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.apartmentDao()
        val repository = GateMateRepository.getInstance(applicationContext, dao)
        val factory = GateMateViewModelFactory(repository)

        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                // Initialize modern ViewModels in parent context
                val viewModel: GateMateViewModel = viewModel(factory = factory)
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onTimeout = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToTenant = {
                                    navController.navigate("apartment_selection")
                                },
                                onNavigateToOwner = {
                                    navController.navigate("owner_login")
                                },
                                onNavigateToDeveloper = {
                                    navController.navigate("developer_login")
                                },
                                onNavigateToSupport = {
                                    navController.navigate("help_support")
                                },
                                onNavigateToUpdateCenter = {
                                    navController.navigate("update_center")
                                }
                            )
                        }

                        composable("owner_login") {
                            OwnerLoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = {
                                    navController.navigate("owner_dashboard") {
                                        popUpTo("home") // Clear previous logins
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("owner_dashboard") {
                            OwnerDashboardScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.onPasswordChange("") // clear password on logout
                                    viewModel.selectApartment(null)
                                    viewModel.resetTenantUpdateState()
                                    navController.navigate("home") {
                                        popUpTo("owner_dashboard") { inclusive = true }
                                    }
                                },
                                onNavigateToManage = {
                                    navController.navigate("manage_apartments")
                                }
                            )
                        }

                        composable("manage_apartments") {
                            ManageApartmentsScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("apartment_selection") {
                            ApartmentSelectionScreen(
                                viewModel = viewModel,
                                onApartmentSelected = { name ->
                                    viewModel.selectApartment(name)
                                    navController.navigate("tenant_status")
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("tenant_status") {
                            TenantStatusScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    viewModel.selectApartment(null) // Reset on navigate back
                                    viewModel.resetTenantUpdateState()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("developer_login") {
                            DeveloperLoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = {
                                    navController.navigate("developer_dashboard") {
                                        popUpTo("home")
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("developer_dashboard") {
                            DeveloperDashboardScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logoutDeveloper()
                                    viewModel.selectApartment(null)
                                    viewModel.resetTenantUpdateState()
                                    navController.navigate("home") {
                                        popUpTo("developer_dashboard") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("help_support") {
                            HelpSupportScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("update_center") {
                            UpdateCenterScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

//package com.charge.ocpp.sample
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import androidx.navigation.toRoute
//import com.charge.ocpp.client.ClientScreen
//import com.charge.ocpp.sample.core.Client
//import com.charge.ocpp.sample.core.Home
//import com.charge.ocpp.sample.core.Server
//import com.charge.ocpp.sample.home.HomeScreen
//import com.charge.ocpp.sample.server.ServerScreen
//import com.charge.ocpp.sample.ui.theme.OcppSampleTheme
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContent {
//            OcppSampleTheme {
//                val navController = rememberNavController()
//                NavHost(
//                    navController = navController,
//                    startDestination = Home
//                ) {
//                    composable<Home> {
//                        HomeScreen(
//                            navigateServer = { localIp, port ->
//                                navController.navigate(
//                                    Server(
//                                        localIp,
//                                        port
//                                    )
//                                )
//                            },
//                            navigateClient = { localIp, ip, port ->
//                                navController.navigate(
//                                    Client(
//                                        localIp,
//                                        ip,
//                                        port
//                                    )
//                                )
//                            }
//                        )
//                    }
//                    composable<Server> {
//                        val args = it.toRoute<Server>()
//                        ServerScreen(args.localIp, args.port) {
//                            navController.popBackStack()
//                        }
//                    }
//                    composable<Client> {
//                        val args = it.toRoute<Client>()
//                        ClientScreen(args.localIp, args.ip, args.port) {
//                            navController.popBackStack()
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
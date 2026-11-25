package com.example.finalproject.ui.navigation

/**
 * Definisi route layar untuk Navigation Compose pada WearIQ POS.
 */
sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Dashboard : Screen("dashboard")
    data object Catalog : Screen("catalog")
    data object Pos : Screen("pos")
    data object Restock : Screen("restock")
    data object AiInsight : Screen("ai_insight")
    data object TransactionHistory : Screen("transaction_history")
    data object Receipt : Screen("receipt")
    data object UserManagement : Screen("user_management")
    data object SalesReport : Screen("sales_report")
}

package com.example.ui.navigation

import android.net.Uri

object Routes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_MONTHLY_BUDGET = "monthly_budget"
    const val ROUTE_GMAIL_REGISTRATION = "gmail_registration"
    const val ROUTE_POSITION_CODE = "position_code"
    const val ROUTE_PENSION_CALCULATOR = "pension_calculator"
    const val ROUTE_PORTAL_WEBVIEW = "portal_webview?url={url}&title={title}"

    fun portalWebViewRoute(url: String, title: String): String {
        val encodedUrl = Uri.encode(url)
        val encodedTitle = Uri.encode(title)
        return "portal_webview?url=$encodedUrl&title=$encodedTitle"
    }
}

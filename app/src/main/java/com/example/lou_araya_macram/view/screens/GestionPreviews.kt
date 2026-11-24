package com.example.lou_araya_macram.view.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.lou_araya_macram.model.gestion.MockData
import com.example.lou_araya_macram.model.gestion.UserRole
import com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun Screen11Preview() {
    Lou_Araya_MacraméTheme {
        Screen11ProductManagement(
            productList = MockData.sampleProducts,
            activeRole = UserRole.ADMINISTRADOR,
            onSaveProduct = {},
            onToggleStatus = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun Screen12Preview() {
    Lou_Araya_MacraméTheme {
        Screen12CampaignManagement(
            campaignList = MockData.sampleCampaigns,
            productList = MockData.sampleProducts,
            activeRole = UserRole.ADMINISTRADOR,
            onSendPushNotification = { _, _ -> },
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun Screen13Preview() {
    Lou_Araya_MacraméTheme {
        Screen13RequestManagement(
            requestList = MockData.sampleRequests,
            activeRole = UserRole.CLIENTE,
            onCreate = {},
            onUpdate = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun Screen14Preview() {
    Lou_Araya_MacraméTheme {
        Screen14Notifications(
            notificationList = MockData.sampleNotifications,
            activeRole = UserRole.CLIENTE,
            onNavigateToRelated = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun Screen15Preview() {
    Lou_Araya_MacraméTheme {
        Screen15ProfileSettings(
            userProfile = MockData.defaultClientProfile,
            onUpdateProfile = {},
            activeRole = UserRole.CLIENTE,
            onLogout = {},
        )
    }
}

package com.example.lou_araya_macram.model.gestion

enum class CampaignStatus(val displayName: String) {
    PUBLICADA("Publicada"),
    BORRADOR("Borrador"),
    FINALIZADA("Finalizada")
}

data class CollectionCampaign(
    val id: String,
    val title: String,
    val description: String,
    val category: ProductCategory,
    val startDate: String,
    val endDate: String,
    val status: CampaignStatus = CampaignStatus.PUBLICADA,
    val associatedProductIds: List<String> = emptyList(),
    val promoPushMessage: String = "",
    val pushSentCount: Int = 0
)

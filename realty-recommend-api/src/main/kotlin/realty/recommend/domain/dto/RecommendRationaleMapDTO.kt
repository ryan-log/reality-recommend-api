package realty.recommend.domain.dto

data class RecommendRationaleMapDTO(
    val seq: Long,
    val hashtagName: String,
    val displayType: String,
    val refColumn1: String,
    val refColumn2: String,
    val refColumn3: String,
    val refColumn4: String,
    val displayMessage: String
)
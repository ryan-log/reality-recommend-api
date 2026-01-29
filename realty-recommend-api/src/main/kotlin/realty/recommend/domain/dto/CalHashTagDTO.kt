package realty.recommend.domain.dto

import com.google.gson.annotations.SerializedName

data class RequestCalHashTagDTO(
    val minPrice: Int,
    val maxPrice: Int,
    val roomCnt: Int = 0,
    val bathCnt: Int = 0,
    val danjiCd: List<Int>,
    val sigunguCd: List<Int>?,
    val option: String? = null
)

data class ResponseCalHashTagDTO(
    val response: Response
) {
    data class Response(
        val resultCode: String,
        val resultMsg: String,
        val totalCount: Int = 0,
        val aiTags: List<String>,
        val defTags: List<String>,
        @SerializedName("valid_index")
        val validIndex: List<Int>
    )
}

data class ResponseSearchHashTagDTO(
    val aiTags: List<String>,
    val defTags: List<String>,
    val validIndex: List<Int>
)
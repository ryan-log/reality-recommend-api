package realty.recommend.domain.dto

import com.google.gson.annotations.SerializedName

data class RequestGetHouseRecDTO(
    val aiTags: List<String>,
    val selectedHashtag: List<String>,
    val validIndex: List<Long>,
    val recon: Boolean,
    val tagsType: String,
    val disDict: HashMap<String, Any>? = null
)

data class PostGetHouseRecDTO(
    val aiTags: List<String>,
    @SerializedName("selected_hashtag")
    val selectedHashtag: List<String>,
    @SerializedName("valid_index")
    val validIndex: List<Long>,
    val recon: Boolean,
    @SerializedName("dis_dict")
    var disDict: HashMap<String, Any>? = null
)

data class ResponseGetHouseRecDTO(
    val response: Response,
    val timing: Timing,
    val apiContext: ApiContext
) {
    data class Response(
        val dataHeader: DataHeader,
        @SerializedName("추천매물")
        val recommend: Recommend?,
        @SerializedName("재건축추천매물")
        val recommendRecon: Recommend?,
        @SerializedName("resultCode")
        val resultCode: String,
        @SerializedName("resultMsg")
        val resultMsg: String
    ) {
        data class DataHeader(
            @SerializedName("총추천개수")
            val totalRecommendCount: Int,
            @SerializedName("선택된해시태그")
            val selectedHashtag: List<String>,
            @SerializedName("resultCode")
            val resultCode: String,
            @SerializedName("resultMsg")
            val resultMsg: String
        )
    }

    data class Recommend(
        @SerializedName("단지코드")
        val danjiCd: HashMap<Int, Long>,
        @SerializedName("평형코드")
        val pyeongCd: HashMap<Int, Long>
    )

    data class Timing(
        val preProcessing: Int,
        val wait: Int,
        val execution: Int,
        val functionInternal: Int
    )

    data class ApiContext(
        val serviceId: String,
        val endpointId: String,
        val serviceGeneration: String
    )
}

data class ReturnGetHouseRecDTO(
    val count: ReturnCount,
    val list: List<ReturnList>
) {
    data class ReturnCount(
        val recommend: Int,
        val recommendRecon: Int
    )

    data class ReturnList(
        val danjiCd: Any,
        val pyeongCd: Any,
        val lawDong: Any,
        val danjiName: Any,
        val roomCount: Any,
        val bathCount: Any,
        val supplyPyeong: Any,
        val constructYear: Any,
        val buildType: Any,
        val salePriceNorFirst: Any,
        val salePriceMaxFirst: Any,
        val salePriceMinFirst: Any,
        val rentPriceNorFirst: Any,
        val rentPriceMaxFirst: Any,
        val rentPriceMinFirst: Any,
        val tagsInfo: List<TagInfo>,
        val rank: Int = 1
    )

    data class TagInfo(
        val selectedTags: String,
        val displayMessage: String,
        val displayType: String
    )
}
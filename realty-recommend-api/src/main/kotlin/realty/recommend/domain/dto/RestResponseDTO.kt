package realty.recommend.domain.dto

data class RestResponseDTO(
    val message: String = "정상처리",
    val data: Any? = null,
    val code: Int? = 200
)
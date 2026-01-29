package realty.recommend.domain.dto

/**
 * @author {ryan}
 * @created 2023.07.28
 * @project avm-api
 */
data class ListDanjiCodeDTO(
    val address: List<Address>
) {
    data class Address(
        val sido: String,
        val gugun: String,
        val dong: String?
    )
}
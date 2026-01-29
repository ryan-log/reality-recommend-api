package realty.recommend.domain.repository

import realty.recommend.domain.database.RecommendRationaleMap
import org.springframework.data.repository.CrudRepository

interface RecommendRationaleMapRepository: CrudRepository<RecommendRationaleMap, Long> {
    fun findByHashtagNameInAndDisplayType(hashTagName: List<String>, displayType: String): List<RecommendRationaleMap>
    fun findByHashtagNameIn(hashTagName: List<String>): List<RecommendRationaleMap>
}
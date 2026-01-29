package realty.recommend.domain.repository.mybatis

import realty.recommend.domain.dto.RecommendRationaleDTO
import org.apache.ibatis.annotations.Mapper
import org.springframework.stereotype.Repository

@Repository
@Mapper
interface RecommendMapper {
    fun selectRecommendList(queryString: String): List<HashMap<String, Any>>
}
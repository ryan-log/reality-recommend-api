package realty.recommend.domain.repository.mybatis

import org.apache.ibatis.annotations.Mapper
import org.springframework.stereotype.Repository

/**
 * @author {ryan}
 * @created 2023.07.28
 * @project avm-api
 */
@Repository
@Mapper
interface MemulMapper {
    fun selectedMemul(queryString: String): List<Map<String, Any>>?
}
package realty.recommend.domain.repository

import realty.recommend.domain.database.AvmTraceLog
import org.springframework.data.repository.CrudRepository

interface AvmTraceLogRepository: CrudRepository<AvmTraceLog, Long> {
    fun findByIdx(idx: Long): AvmTraceLog
}
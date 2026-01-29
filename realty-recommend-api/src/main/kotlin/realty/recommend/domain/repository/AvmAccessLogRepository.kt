package realty.recommend.domain.repository

import realty.recommend.domain.database.AvmAccessLog
import org.springframework.data.repository.CrudRepository

interface AvmAccessLogRepository: CrudRepository<AvmAccessLog, Long> {
}
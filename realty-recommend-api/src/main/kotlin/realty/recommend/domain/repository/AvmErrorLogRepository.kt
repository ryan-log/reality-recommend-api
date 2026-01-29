package realty.recommend.domain.repository

import realty.recommend.domain.database.AvmErrorLog
import org.springframework.data.repository.CrudRepository

interface AvmErrorLogRepository: CrudRepository<AvmErrorLog, Long> {
}
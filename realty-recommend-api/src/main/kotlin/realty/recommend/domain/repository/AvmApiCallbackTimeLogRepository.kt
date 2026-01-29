package realty.recommend.domain.repository

import realty.recommend.domain.database.AvmApiCallbackTimeLog
import org.springframework.data.repository.CrudRepository

interface AvmApiCallbackTimeLogRepository: CrudRepository<AvmApiCallbackTimeLog, Long> {
}
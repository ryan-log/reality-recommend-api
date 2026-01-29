package realty.recommend.service

import realty.recommend.domain.database.AvmAccessLog
import realty.recommend.domain.database.AvmApiCallbackTimeLog
import realty.recommend.domain.database.AvmErrorLog
import realty.recommend.domain.database.AvmTraceLog
import realty.recommend.domain.repository.AvmAccessLogRepository
import realty.recommend.domain.repository.AvmApiCallbackTimeLogRepository
import realty.recommend.domain.repository.AvmErrorLogRepository
import realty.recommend.domain.repository.AvmTraceLogRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import kotlin.system.*

@Service
class LogService(
    private val avmAccessLogRepository: AvmAccessLogRepository,
    private val avmErrorLogRepository: AvmErrorLogRepository,
    private val avmTraceLogRepository: AvmTraceLogRepository,
    private val avmApiCallbackTimeLogRepository: AvmApiCallbackTimeLogRepository
) {
    @Transactional
    fun saveAccessLog(clientIp: String, statusCode: Int, url: String, payload: String, message: String, traceLog: AvmTraceLog) {
        val data: AvmAccessLog = AvmAccessLog(
            clientIp = clientIp,
            statusCode = statusCode,
            url = url,
            payload = payload,
            message = message,
            traceIdx = traceLog.idx
        )
        avmAccessLogRepository.save(data)
        traceLog.success = "ok"
        traceLog.endDt = LocalDateTime.now()
        avmTraceLogRepository.save(traceLog)
    }

    @Transactional
    fun saveErrorLog(clientIp: String, statusCode: Int, url: String, payload: String, message: String, traceLog: AvmTraceLog) {
        val data: AvmErrorLog = AvmErrorLog(
            clientIp = clientIp,
            statusCode = statusCode,
            url = url,
            payload = payload,
            message = message,
            traceIdx = traceLog.idx
        )
        avmErrorLogRepository.save(data)
        traceLog.success = "fail"
        traceLog.endDt = LocalDateTime.now()
        avmTraceLogRepository.save(traceLog)
    }

    @Transactional
    fun saveTranceLog(clientIp: String, success: String, url: String): AvmTraceLog {
        val data: AvmTraceLog = AvmTraceLog(
            clientIp = clientIp,
            url = url,
            success = success,
            endDt = null
        )
        avmTraceLogRepository.save(data)
        return data
    }

    @Transactional
    fun saveApiCallbackLog(host: String, traceIdx: Long): AvmApiCallbackTimeLog {
        val data: AvmApiCallbackTimeLog = AvmApiCallbackTimeLog(host = host, startDt = LocalDateTime.now(), traceIdx = traceIdx)
        avmApiCallbackTimeLogRepository.save(data)
        return data
    }

    @Transactional
    fun updateApiCallbackLog(response: String, statusCode: Int, apiCallData: AvmApiCallbackTimeLog) {
        apiCallData.statusCode = statusCode
        apiCallData.endDt = LocalDateTime.now()
        apiCallData.response = response
        avmApiCallbackTimeLogRepository.save(apiCallData)
    }
}
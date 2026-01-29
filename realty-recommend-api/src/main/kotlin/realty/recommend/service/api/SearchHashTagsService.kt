package realty.recommend.service.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import realty.recommend.domain.dto.RequestCalHashTagDTO
import realty.recommend.domain.dto.ResponseSearchHashTagDTO
import realty.recommend.domain.dto.RestResponseDTO
import realty.recommend.domain.repository.ApiInterface
import realty.recommend.exception.CommonException
import realty.recommend.service.LogService
import lombok.extern.slf4j.Slf4j
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
@Slf4j
class SearchHashTagsService(
    private val apiInterface: ApiInterface,
    private val logService: LogService
) {
    private val logger = LoggerFactory.getLogger(SearchHashTagsService::class.java)

    fun searchHashTagsBuild(payload: RequestCalHashTagDTO, clientIp: String, url: String): RestResponseDTO {
        val mapper = jacksonObjectMapper()
        try {
            val traceLog = logService.saveTranceLog(
                clientIp = clientIp,
                success = "ok",
                url = url
            )
            val apiCallData = logService.saveApiCallbackLog(host = "cal_hashtag", traceIdx = traceLog.idx)
            val call = apiInterface.postCalHashTag(payload)
            val response = call.execute()
            if (!response.isSuccessful) {
                // error log 처리
                logService.saveErrorLog(
                    statusCode = response.code(),
                    clientIp = clientIp,
                    url = url,
                    payload = payload.toString(),
                    message = "API error",
                    traceLog = traceLog
                )
                logService.updateApiCallbackLog(
                    statusCode = response.code(),
                    response = mapper.writeValueAsString(response.errorBody()?.string()!!),
                    apiCallData = apiCallData
                )
                return RestResponseDTO(
                    code = 200,
                    message = "통신에 문제가 발생했습니다",
                    data = null
                )
            }
            logService.updateApiCallbackLog(
                statusCode = response.code(),
                response = mapper.writeValueAsString(response.body()),
                apiCallData = apiCallData
            )
            val body = response.body()
            if (body == null) {
                logService.saveErrorLog(
                    statusCode = response.code(),
                    clientIp = clientIp,
                    url = url,
                    payload = mapper.writeValueAsString(payload),
                    message = response.errorBody().toString(),
                    traceLog = traceLog
                )
                return RestResponseDTO(
                    code = response.code(),
                    message = response.errorBody().toString(),
                    data = null
                )
            }
            if (body.response.resultCode != "200") {
                logService.saveErrorLog(
                    statusCode = body.response.resultCode.toInt(),
                    clientIp = clientIp,
                    url = url,
                    payload = mapper.writeValueAsString(payload),
                    message = body.response.resultMsg,
                    traceLog = traceLog
                )
                return RestResponseDTO(
                    code = body.response.resultCode.toInt(),
                    message = body.response.resultMsg,
                    data = null
                )
            }
            if (body.response.aiTags == null) {
                logService.saveAccessLog(
                    statusCode = body.response.resultCode.toInt(),
                    clientIp = clientIp,
                    url = url,
                    payload = mapper.writeValueAsString(payload),
                    message = "추천 해시태그가 없습니다",
                    traceLog = traceLog
                )
                return RestResponseDTO(
                    code = body.response.resultCode.toInt(),
                    message = "추천 해시태그가 없습니다",
                    data = null
                )
            }
            if (body.response.validIndex == null) {
                logService.saveAccessLog(
                    statusCode = body.response.resultCode.toInt(),
                    clientIp = clientIp,
                    url = url,
                    payload = mapper.writeValueAsString(payload),
                    message = "추천 단지가 없습니다",
                    traceLog = traceLog
                )
                return RestResponseDTO(
                    code = body.response.resultCode.toInt(),
                    message = "추천 단지가 없습니다",
                    data = null
                )
            }

            logService.saveAccessLog(
                clientIp = clientIp,
                url = url,
                statusCode = 200,
                payload = mapper.writeValueAsString(payload),
                message = "정상처리",
                traceLog = traceLog
            )

            return RestResponseDTO(
                data = ResponseSearchHashTagDTO(
                    aiTags = body.response.aiTags,
                    defTags = body.response.defTags,
                    validIndex = body.response.validIndex)
            )
        } catch (e: CommonException) {
            throw CommonException(code = e.code, message = e.message, data = null)
        }

    }
}
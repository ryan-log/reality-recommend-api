package realty.recommend.service.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import realty.recommend.domain.dto.ListDanjiCodeDTO
import realty.recommend.domain.repository.mybatis.MemulMapper
import realty.recommend.service.LogService
import lombok.extern.slf4j.Slf4j
import org.springframework.stereotype.Service

/**
 * @author {ryan}
 * @created 2023.07.28
 * @project avm-api
 */
@Service
@Slf4j
class ListDanjiCodeService(
    private val memulMapper: MemulMapper,
    private val logService: LogService
) {
    fun getListDanjiCode(params: ListDanjiCodeDTO, clientIp: String, url: String): List<Any?> {
        val mapper = jacksonObjectMapper()
        val traceLog = logService.saveTranceLog(clientIp, "ok", url)
        val queryObj = this.makeQuery(params)
        if (queryObj.size < 1) {
            logService.saveAccessLog(
                clientIp = clientIp,
                statusCode = 200,
                url= url,
                payload = mapper.writeValueAsString(params),
                message = "정상처리",
                traceLog = traceLog
            )
            return listOf()
        }
        val selectData = memulMapper.selectedMemul(queryObj.joinToString(separator = " or "))
        if (selectData == null) {
            logService.saveAccessLog(
                clientIp = clientIp,
                statusCode = 200,
                url= url,
                payload = mapper.writeValueAsString(params),
                message = "정상처리",
                traceLog = traceLog
            )
            return listOf()
        }
        val data = mutableListOf<Any>()
        for (item in selectData) {
            item["단지코드"]?.let { data.add(it) }
        }
        logService.saveAccessLog(
            clientIp = clientIp,
            statusCode = 200,
            url= url,
            payload = mapper.writeValueAsString(params),
            message = "정상처리",
            traceLog = traceLog
        )
        return data
    }

    private fun makeQuery(params: ListDanjiCodeDTO): MutableList<String> {
        val data = params.address
        val queryObj = mutableListOf<String>()
        for (item in data) {
            val sub = mutableListOf<String>()
            sub.add("`시도기본` = '${item.sido}' and `구군` like '%${item.gugun}%'")
            if (!item.dong.isNullOrEmpty()) {
                sub.add("`법정동` = '${item.dong}'")
            }
            val subQuery: String = sub.joinToString(separator = " and ")
            queryObj.add("($subQuery)")
        }
        return queryObj
    }
}
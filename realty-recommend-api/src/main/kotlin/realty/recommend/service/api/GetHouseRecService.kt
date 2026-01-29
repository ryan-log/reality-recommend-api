package realty.recommend.service.api

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import realty.recommend.domain.database.RecommendRationaleMap
import realty.recommend.domain.dto.PostGetHouseRecDTO
import realty.recommend.domain.dto.RequestGetHouseRecDTO
import realty.recommend.domain.dto.RestResponseDTO
import realty.recommend.domain.dto.ReturnGetHouseRecDTO
import realty.recommend.domain.repository.ApiInterface
import realty.recommend.domain.repository.RecommendRationaleMapRepository
import realty.recommend.domain.repository.mybatis.RecommendMapper
import realty.recommend.exception.CommonException
import realty.recommend.service.LogService
import lombok.extern.slf4j.Slf4j
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import retrofit2.HttpException

@Service
@Slf4j
class GetHouseRecService(
    private val apiInterface: ApiInterface,
    private val recommendRationaleMapRepository: RecommendRationaleMapRepository,
    private val recommendMapper: RecommendMapper,
    private val logService: LogService
) {
    private val logger = LoggerFactory.getLogger(GetHouseRecService::class.java)
    fun getHouseRecBuild(payload: RequestGetHouseRecDTO, clientIp: String, url: String): RestResponseDTO {
        val params = PostGetHouseRecDTO(
            aiTags = payload.aiTags,
            selectedHashtag = payload.selectedHashtag,
            validIndex = payload.validIndex,
            recon = payload.recon
        )
        if (payload.disDict != null && payload.disDict.size > 0) {
            params.disDict = payload.disDict
        }
        val mapper = jacksonObjectMapper()
        val traceLog = logService.saveTranceLog(
            clientIp = clientIp,
            success = "ok",
            url = url
        )

        val apiCallData = logService.saveApiCallbackLog(host = "get-house-rec", traceIdx = traceLog.idx)
        val call = apiInterface.postGetHouseRec(params)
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
            throw CommonException(
                code = response.code(),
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

        if (body.response.resultCode != null && body.response.resultCode != "200") {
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
        // 해시태그로 데이터 조회
        val getSelectedHashTagInfo: List<RecommendRationaleMap> = getRecommendRationaleMap(params.selectedHashtag, payload.tagsType)
        if (getSelectedHashTagInfo.isEmpty()) {
            logService.saveAccessLog(
                clientIp = clientIp,
                url = url,
                traceLog = traceLog,
                message = "선택된 해시태그에서 추천단지가 없습니다",
                payload = mapper.writeValueAsString(payload),
                statusCode = body.response.resultCode.toInt()
            )
            return RestResponseDTO(message = "선택된 해시태그에서 추천단지가 없습니다",
                data = null)
        }
        var recommendReconData: List<ReturnGetHouseRecDTO.ReturnList> = listOf()
        var recommendData: List<ReturnGetHouseRecDTO.ReturnList> = listOf()
        // 추천매물 로직 start
        if (body.response.recommend != null) {
            val recommendQuery = getRecommendQueryString(
                danjiCd = body.response.recommend.danjiCd,
                pyeongCd = body.response.recommend.pyeongCd
            )
            val recommendList: List<HashMap<String, Any>> = recommendMapper.selectRecommendList(recommendQuery)
            recommendData = getRecommendInfo(getSelectedHashTagInfo, recommendList, body.response.recommend.danjiCd)
        }
        // 추천매물 로직 end

        // 재건축매물 로직 start
        if (body.response.recommendRecon != null) {
            val recommendReconQuery = getRecommendQueryString(
                danjiCd = body.response.recommendRecon.danjiCd,
                pyeongCd = body.response.recommendRecon.pyeongCd
            )
            val recommendReconList: List<HashMap<String, Any>> = recommendMapper.selectRecommendList(recommendReconQuery)
            if (recommendReconList.isNotEmpty()) {
                recommendReconData = getRecommendInfo(getSelectedHashTagInfo, recommendReconList, body.response.recommendRecon.danjiCd)
            }
        }

        // 재건축매물 로직 end
        val listCount: HashMap<String, Any> = hashMapOf(
            "recommend" to recommendData.size,
            "recommendRecon" to recommendReconData.size
        )
        val list: HashMap<String, Any> = hashMapOf(
            "recommend" to recommendData,
            "recommendRecon" to recommendReconData
        )

        // save access log
        logService.saveAccessLog(
            clientIp = clientIp,
            statusCode = 200,
            url = url,
            message = "정상처리",
            payload = mapper.writeValueAsString(payload),
            traceLog = traceLog
        )

        return RestResponseDTO(
            data = hashMapOf(
                "count" to listCount,
                "list" to list
            )
        )
    }

    private fun getRecommendQueryString(danjiCd: HashMap<Int, Long>, pyeongCd: HashMap<Int, Long>): String {
        val recommendQueryMap: MutableList<String> = mutableListOf()
        for ((key, value) in danjiCd) {
            recommendQueryMap.add("(`단지코드` = $value and `평형코드` = ${pyeongCd[key]})")
        }
        return recommendQueryMap.joinToString(separator = " or ")
    }

    private fun getRecommendRationaleMap(selectedHashTag: List<String>, displayType: String): List<RecommendRationaleMap> {
        return recommendRationaleMapRepository.findByHashtagNameIn(hashTagName = selectedHashTag)
    }

    private fun getRecommendInfo(
        hashTagInfo: List<RecommendRationaleMap>,
        recommendList: List<HashMap<String, Any>>,
        danjiMap: HashMap<Int, Long>
    ): List<ReturnGetHouseRecDTO.ReturnList> {
        val danjiList = mutableListOf<ReturnGetHouseRecDTO.ReturnList>()
        var hashTagList: List<ReturnGetHouseRecDTO.TagInfo>
        for (danji in recommendList) {
            val rank = danjiMap.filter { it.value.toInt() == danji["단지코드"] }.keys.first()
            hashTagList = mutableListOf()
            for (tag in hashTagInfo) {
                var refColumn1: Any? = null
                var refColumn2: Any? = null
                var refColumn3: Any? = null
                var refColumn4: Any? = null
                if (tag.refColumn1 != null && danji[tag.refColumn1] != null) {
                    refColumn1 = danji[tag.refColumn1]
                }
                if (tag.refColumn2 != null && danji[tag.refColumn2] != null) {
                    refColumn2 = danji[tag.refColumn2]
                }
                if (tag.refColumn3 != null && danji[tag.refColumn3] != null) {
                    refColumn3 = danji[tag.refColumn3]
                }
                if (tag.refColumn4 != null && danji[tag.refColumn4] != null) {
                    refColumn4 = danji[tag.refColumn4]
                }
                // 출력할 문구가 없으면 다음 내용으로 넘김
                if (refColumn1 == null && refColumn2 == null && refColumn3 == null && refColumn4 == null) {
                    continue
                }
                val formatTxtConfirm: String = tag.displayMessage.replace("{ref_column_1}", refColumn1?.toString() ?: "")
                    .replace("{ref_column_2}", refColumn2?.toString() ?: "")
                    .replace("{ref_column_3}", refColumn3?.toString() ?: "")
                    .replace("{ref_column_4}", refColumn4?.toString() ?: "")
                val tagInfo: ReturnGetHouseRecDTO.TagInfo = ReturnGetHouseRecDTO.TagInfo(
                    selectedTags = tag.hashtagName,
                    displayMessage = formatTxtConfirm,
                    displayType = tag.displayType
                )
                hashTagList.add(tagInfo)
            }
            // 추천해시태그가 없다면 다음 내용으로 넘김
            if (hashTagList.isEmpty()) {
                continue
            }

            val danjiInfo: ReturnGetHouseRecDTO.ReturnList = ReturnGetHouseRecDTO.ReturnList(
                danjiCd = danji["단지코드"] ?: 0,
                pyeongCd = danji["평형코드"] ?: 0,
                buildType = danji["건물유형"] ?: "",
                danjiName = danji["단지구역명"] ?: "",
                constructYear = danji["건축년도"] ?: 0,
                lawDong = danji["법정동"] ?: "",
                roomCount = danji["방수"] ?: 0,
                bathCount = danji["욕실수"] ?: 0,
                supplyPyeong = danji["공급면적_평"] ?: 0,
                salePriceNorFirst = danji["salePriceNor_first"] ?: 0,
                salePriceMaxFirst = danji["salePriceMax_first"] ?: 0,
                salePriceMinFirst = danji["salePriceMax_first"] ?: 0,
                rentPriceNorFirst = danji["rentPriceNor_first"] ?: 0,
                rentPriceMaxFirst = danji["rentPriceMax_first"] ?: 0,
                rentPriceMinFirst = danji["rentPriceMin_first"] ?: 0,
                tagsInfo = hashTagList,
                rank = rank + 1
            )
            danjiList.add(danjiInfo)
        }
        return danjiList.sortedBy { it.rank }
    }
}

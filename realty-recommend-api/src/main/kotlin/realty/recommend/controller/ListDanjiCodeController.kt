package realty.recommend.controller

import jakarta.servlet.http.HttpServletRequest
import realty.recommend.domain.dto.ListDanjiCodeDTO
import realty.recommend.service.api.ListDanjiCodeService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * @author {ryan}
 * @created 2023.07.28
 * @project avm-api
 */
@RestController
@RequestMapping("/list-danji-code")
class ListDanjiCodeController(
    private val listDanjiCodeService: ListDanjiCodeService
) {
    @PostMapping("")
    fun listDanjiCode(@RequestBody params: ListDanjiCodeDTO,
                      @RequestHeader(value = "X-Forwarded-For", required = false) xForwardedFor: String?,
                      request: HttpServletRequest
                      ): ResponseEntity<Map<String, Any>> {
        val clientIp = xForwardedFor ?: request.remoteAddr
        val url = "${request.requestURL}"
       val data = listDanjiCodeService.getListDanjiCode(params, clientIp, url)
       return ResponseEntity.ok().body(
           mapOf(
               "code" to 200,
               "message" to "정상처리",
               "data" to mapOf(
                   "count" to data.size,
                   "list" to data
               )
           )
       )
    }
}
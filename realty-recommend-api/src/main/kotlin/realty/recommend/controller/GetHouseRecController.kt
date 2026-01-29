package realty.recommend.controller

import jakarta.servlet.http.HttpServletRequest
import realty.recommend.domain.dto.RequestGetHouseRecDTO
import realty.recommend.domain.dto.RestResponseDTO
import realty.recommend.exception.CommonException
import realty.recommend.service.api.GetHouseRecService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/get-house-rec")
class GetHouseRecController(
    private val getHouseRecService: GetHouseRecService
) {
    @PostMapping("")
    fun postGetHouseRec(@RequestBody payload: RequestGetHouseRecDTO,
                        @RequestHeader(value = "X-Forwarded-For", required = false) xForwardedFor: String?,
                        request: HttpServletRequest
                        ): ResponseEntity<RestResponseDTO> {
        val clientIp = xForwardedFor ?: request.remoteAddr
        val url = "${request.requestURL}"
        return try {
            val call = getHouseRecService.getHouseRecBuild(payload, clientIp, url)
            ResponseEntity.ok().body(RestResponseDTO(data = call.data, message = call.message, code = call.code))
        } catch (e: CommonException) {
            ResponseEntity.status(e.code).body(RestResponseDTO(
                code = e.code,
                message = e.message,
                data = e.data
            ))
        } catch (e: RuntimeException) {
            ResponseEntity.status(500).body(e.message?.let { RestResponseDTO(message = it) })
        }
    }
}
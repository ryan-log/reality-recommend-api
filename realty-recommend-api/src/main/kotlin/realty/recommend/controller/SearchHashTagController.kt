package realty.recommend.controller

import jakarta.servlet.http.HttpServletRequest
import realty.recommend.domain.dto.RequestCalHashTagDTO
import realty.recommend.domain.dto.RestResponseDTO
import realty.recommend.exception.CommonException
import realty.recommend.service.api.SearchHashTagsService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/search-hash-tags")
class SearchHashTagController(
    private val searchHashTagsService: SearchHashTagsService
) {
    @PostMapping("")
    fun postSearchHashTags(@RequestBody payload: RequestCalHashTagDTO,
                           @RequestHeader(value = "X-Forwarded-For", required = false) xForwardedFor: String?,
                           request: HttpServletRequest
    ): ResponseEntity<RestResponseDTO> {
        val clientIp = xForwardedFor ?: request.remoteAddr
        val url = "${request.requestURL}"
        return try {
            val call = searchHashTagsService.searchHashTagsBuild(
                payload = payload,
                clientIp = clientIp,
                url = url
            )
            return ResponseEntity.ok().body(RestResponseDTO(data = call.data, message = call.message, code = call.code))
        }  catch (e: CommonException) {
            ResponseEntity.status(400).body(RestResponseDTO(message = e.message))
        } catch (e: RuntimeException) {
            ResponseEntity.status(500).body(e.message?.let { RestResponseDTO(message = it) })
        }
    }
}
package realty.recommend.exception

import org.springframework.http.HttpStatus
import java.lang.RuntimeException

data class CommonException(
    val code: Int,
    override val message: String,
    val data: Any?,
    val status: HttpStatus? = null
): RuntimeException(message)

data class CommonExceptionResponseDTO(
    val code: Any,
    val message: String,
    val data: Any?
)
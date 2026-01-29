package realty.recommend.exception

import org.springframework.http.*
import org.springframework.validation.*
import org.springframework.web.bind.annotation.*
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import com.fasterxml.jackson.databind.JsonMappingException
import com.slack.api.Slack
import com.slack.api.methods.MethodsClient
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import java.time.LocalDateTime

@RestControllerAdvice
class CustomExceptionHandler {
    @Value("\${slack.token}")
    private lateinit var slackToken: String

    @Value("\${slack.channel}")
    private lateinit var slackChannel: String

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleHttpMessageNotReadableException(
        ex: HttpMessageNotReadableException
    ): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            message = "Invalid request body",
            errors = mutableListOf(),
            code = 422
        )

        val cause = ex.cause
        if (cause is JsonMappingException) {
            val fieldName = extractFieldNameFromJsonMappingException(cause)
            if (fieldName != null) {
                val error = ErrorDetail(
                    field = fieldName,
                    message = "Invalid value for field: $fieldName"
                )
                errorResponse.errors.add(error)
            }
        }

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(
        ex: MethodArgumentNotValidException
    ): ResponseEntity<ErrorResponse> {
        val bindingResult: BindingResult = ex.bindingResult
        val errorResponse = ErrorResponse(
            message = "Validation error",
            errors = mutableListOf(),
            code = 422
        )

        for (fieldError: FieldError in bindingResult.fieldErrors) {
            val error = ErrorDetail(
                field = fieldError.field,
                message = fieldError.defaultMessage ?: "Validation failed"
            )
            errorResponse.errors.add(error)
        }

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleMethodArgumentTypeMismatchException(
        ex: MethodArgumentTypeMismatchException
    ): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            code = 422,
            message = "Invalid method argument",
            errors = mutableListOf()
        )

        val error = ErrorDetail(
            field = ex.name,
            message = "Invalid value for argument: ${ex.value}"
        )
        errorResponse.errors.add(error)

        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    private fun extractFieldNameFromJsonMappingException(exception: JsonMappingException): String? {
        val path = exception.path
        if (path.isNotEmpty()) {
            val jsonNode = path.last()
            return jsonNode.fieldName
        }
        return null
    }

    @ExceptionHandler(CommonException::class)
    fun commonExceptionHandler(request: HttpServletRequest, ex: CommonException): ResponseEntity<CommonExceptionResponseDTO> {
        val slack: Slack = Slack.getInstance()
        val methods: MethodsClient = slack.methods()
        methods.chatPostMessage { req -> req
            .token(slackToken)
            .channel(slackChannel)
            .text("ip: ${request.remoteAddr}, url: ${request.requestURL}, message: ${ex.message}, time: ${LocalDateTime.now()}")
        }

        return ResponseEntity(
            CommonExceptionResponseDTO(
                code = ex.code,
                message = ex.message ?: "Unknown exception",
                data = null
            ),
            ex.status ?: HttpStatus.BAD_REQUEST
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleException(request: HttpServletRequest, ex: Exception) {
        val slack: Slack = Slack.getInstance()
        val methods: MethodsClient = slack.methods()
        methods.chatPostMessage { req -> req
            .token(slackToken)
            .channel(slackChannel)
            .text("ip: ${request.remoteAddr}, url: ${request.requestURL}, message: ${ex.message}, time: ${LocalDateTime.now()}")
        }
        throw ex
    }
}

data class ErrorResponse(
    val code: Int,
    val message: String,
    val errors: MutableList<ErrorDetail>
)

data class ErrorDetail(
    val field: String,
    val message: String
)

package realty.recommend.config

import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "skdy")
class SKDYBasicAuthInterceptor(
    private val user: String
): Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val authenticateRequest = request.newBuilder()
            .header("Authorization", Credentials.basic(user, ""))
            .header("Connection", "close")
            .build()
        return chain.proceed(authenticateRequest)
    }
}
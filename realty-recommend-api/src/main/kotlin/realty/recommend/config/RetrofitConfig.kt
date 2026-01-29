package realty.recommend.config

import realty.recommend.domain.repository.ApiInterface
import okhttp3.OkHttpClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

@Configuration
class RetrofitConfig {
    @Value("\${skdy.url}")
    private lateinit var baseUrl: String

    @Value("\${skdy.sub-url}")
    private lateinit var subUrl: String

    @Value("\${skdy.user}")
    private lateinit var user: String

    @Bean("SKDYClient")
    fun skdyClient(): Retrofit {
        val okHttpBuilder: OkHttpClient = OkHttpClient().newBuilder()
            .apply {
                connectTimeout(20, TimeUnit.SECONDS)
                writeTimeout(20, TimeUnit.SECONDS)
                readTimeout(20, TimeUnit.SECONDS)
            }
            .addInterceptor(SKDYBasicAuthInterceptor(user))
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpBuilder)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Bean("SKDYApiInterface")
    fun skdYApiInterface(@Qualifier("SKDYClient") retrofit: Retrofit): ApiInterface {
        return retrofit.create(ApiInterface::class.java)
    }
}
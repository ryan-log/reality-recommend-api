package realty.recommend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class RealtyRecommendApplication

fun main(args: Array<String>) {
    runApplication<RealtyRecommendApplication>(*args)
}

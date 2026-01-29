package realty.recommend.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.stream.IntStream

/**
 * @author {ryan}
 * @created 2023.07.27
 * @project avm-api
 */

@RestController
@RequestMapping("/stress")
class StressController {
    @GetMapping("/gugudan")
    fun gugudan(): ResponseEntity<Map<String, Map<String, Int>>> {
        val obj = mutableMapOf<String, Map<String, Int>>()
        for (i in IntStream.range(2, 10)) {
            val _x = mutableMapOf<String, Int>()
            for (j in IntStream.range(2, 10)) {
                _x["$i * $j"] = i * j
            }
            obj["${i}단"] = _x
        }
        return ResponseEntity.ok(obj)
    }
}
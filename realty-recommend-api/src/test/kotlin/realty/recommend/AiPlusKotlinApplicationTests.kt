package realty.recommend

import com.slack.api.Slack
import com.slack.api.methods.MethodsClient
import com.slack.api.methods.request.chat.ChatPostMessageRequest
import com.slack.api.methods.response.chat.ChatPostMessageResponse
import com.slack.api.webhook.Payload
import com.slack.api.webhook.WebhookPayloads.*
import com.slack.api.webhook.WebhookResponse
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class AiPlusKotlinApplicationTests {

    @Value("\${slack.webhook-url}")
    private lateinit var webhookUrl: String

    @Value("\${slack.token}")
    private lateinit var slackToken: String

    @Value("\${slack.channel}")
    private lateinit var slackChannel: String

    @Test
    fun contextLoads() {
    }

    @Test
    fun testSlackSend() {
        val slack: Slack = Slack.getInstance()
        val methods: MethodsClient = slack.methods()
//        val result: ChatPostMessageResponse = methods.chatPostMessage { req ->
//            req
//                .token(slackToken)
//                .channel(slackChannel)
//                .text(":wave: Hi from a bot written in Kotlin!!!")
//        }
    }

}

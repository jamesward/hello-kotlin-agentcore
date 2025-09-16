import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import software.amazon.awssdk.core.SdkBytes
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest

@Serializable
data class Status(
    val status: String = "Healthy",
    val timeOfLastUpdate: Long = System.currentTimeMillis()
)

@Serializable
data class InvokeMessageRequest(val prompt: String)

@Serializable
data class MessageContent(val text: String)

@Serializable
data class Message(val role: String, val content: List<MessageContent>)

@Serializable
data class NovaInvokeBody(val messages: List<Message>)

@Serializable
data class Output(val message: Message)

@Serializable
data class NovaResponse(
    val output: Output
)

@OptIn(ExperimentalSerializationApi::class)
private val json = Json {
    namingStrategy = JsonNamingStrategy.SnakeCase
    encodeDefaults = true
    ignoreUnknownKeys = true
}

fun main() {
    val server = embeddedServer(CIO, port = 8080) {
        install(ContentNegotiation) {
            json()
        }

        install(CallLogging)

        routing {
            get("/ping") {
                call.respond(Status())
            }
            post("/invocations") {
                val request = call.receive<InvokeMessageRequest>()

                val output = BedrockRuntimeClient.create().use { client ->
                    val novaInvokeBody = NovaInvokeBody(listOf(Message("user", listOf(MessageContent(request.prompt)))))

                    val invokeModelRequest = InvokeModelRequest.builder()
                        .modelId("us.amazon.nova-lite-v1:0")
                        .contentType("application/json")
                        .body(SdkBytes.fromByteArray(json.encodeToString(novaInvokeBody).toByteArray()))
                        .build()

                    val resp = client.invokeModel(invokeModelRequest)
                    json.decodeFromString<NovaResponse>(resp.body().asUtf8String())
                }

                call.respond(HttpStatusCode.OK, output.output.message.content.first().text)
            }
        }
    }

    server.start(wait = true)
}

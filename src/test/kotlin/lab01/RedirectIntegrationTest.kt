package lab01

import com.example.shortlink.ShortLinkApplication
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import tools.jackson.databind.json.JsonMapper

@Tag("lab01")
@SpringBootTest(classes = [ShortLinkApplication::class])
@AutoConfigureMockMvc
class RedirectIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    /** Creates a link and returns its short code. */
    private fun createLink(longUrl: String): String {
        val result = mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"longUrl": "$longUrl"}"""
        }.andReturn()
        return jsonMapper.readTree(result.response.getContentAsString()).get("shortCode").asString()
    }

    @Test
    @DisplayName("C9: existing code redirects 302 to the original longUrl")
    fun should_redirect_when_code_exists() {
        val longUrl = "https://example.com/target/c9"
        val code = createLink(longUrl)

        mockMvc.get("/$code") {
            accept = MediaType.ALL
        }.andExpect {
            status { isFound() }
            header { string("Location", longUrl) }
            content { string("") }
        }
    }

    @Test
    @DisplayName("C10: unknown code returns 404 with unified error body")
    fun should_return_404_when_code_is_unknown() {
        mockMvc.get("/zzZZzz") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.error") { value("short code not found") }
        }
    }

    @Test
    @DisplayName("C11: code in a different case returns 404")
    fun should_return_404_when_code_case_differs() {
        val code = createLink("https://example.com/target/c11")
        val wrongCase = code.swapCase()

        mockMvc.get("/$wrongCase") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.error") { value("short code not found") }
        }
    }

    @Test
    @DisplayName("C12: code with a non-Base62 character returns 404")
    fun should_return_404_when_code_contains_non_base62_characters() {
        mockMvc.get("/aB3xY-") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.error") { value("short code not found") }
        }
    }

    private fun String.swapCase(): String =
        map { if (it.isUpperCase()) it.lowercaseChar() else it.uppercaseChar() }.joinToString("")
}

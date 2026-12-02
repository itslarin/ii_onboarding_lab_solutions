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
import org.springframework.test.web.servlet.post

@Tag("lab01")
@SpringBootTest(classes = [ShortLinkApplication::class])
@AutoConfigureMockMvc
class InvalidCreateRequestIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    @DisplayName("C2: longUrl missing from JSON is rejected as required")
    fun should_return_400_when_long_url_is_absent() {
        mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = "{}"
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("longUrl is required") }
        }
    }

    @Test
    @DisplayName("C3: empty longUrl is rejected as required")
    fun should_return_400_when_long_url_is_empty() {
        mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"longUrl": ""}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("longUrl is required") }
        }
    }

    @Test
    @DisplayName("C4: whitespace-only longUrl is rejected as required")
    fun should_return_400_when_long_url_is_whitespace() {
        mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"longUrl": "   "}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("longUrl is required") }
        }
    }

    @Test
    @DisplayName("C5: non-http(s) scheme is rejected")
    fun should_return_400_when_scheme_is_unsupported() {
        mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"longUrl": "ftp://example.com"}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("longUrl must start with http:// or https://") }
        }
    }

    @Test
    @DisplayName("C6: longUrl of 2049 characters is rejected")
    fun should_return_400_when_long_url_exceeds_2048_characters() {
        val prefix = "https://example.com/"
        val url = prefix + "a".repeat(2049 - prefix.length)

        mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"longUrl": "$url"}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("longUrl must be at most 2048 characters") }
        }
    }

    @Test
    @DisplayName("C7: malformed JSON body is rejected")
    fun should_return_400_when_body_is_malformed_json() {
        mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = "{"
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("malformed request body") }
        }
    }

    @Test
    @DisplayName("C8: non-JSON content type is rejected with 415")
    fun should_return_415_when_content_type_is_text_plain() {
        mockMvc.post("/links") {
            contentType = MediaType.TEXT_PLAIN
            content = "https://example.com"
        }.andExpect {
            status { isUnsupportedMediaType() }
            jsonPath("$.error") { value("unsupported media type") }
        }
    }
}

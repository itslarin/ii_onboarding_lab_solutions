package lab01

import com.example.shortlink.ShortLinkApplication
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.matchesPattern
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import tools.jackson.databind.json.JsonMapper

@Tag("lab01")
@SpringBootTest(classes = [ShortLinkApplication::class])
@AutoConfigureMockMvc
class CreateLinkIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    @Test
    @DisplayName("C1: valid longUrl is shortened (201, shortCode, shortUrl)")
    fun should_create_link_when_long_url_is_valid() {
        val result = mockMvc.post("/links") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"longUrl": "https://example.com/some/path"}"""
        }.andExpect {
            status { isCreated() }
            header { string("Location", matchesPattern("/[0-9a-zA-Z]{6}")) }
            jsonPath("$.shortCode") { value(matchesPattern("[0-9a-zA-Z]{6}")) }
            jsonPath("$.shortUrl") { value(matchesPattern("http://localhost:8080/[0-9a-zA-Z]{6}")) }
        }.andReturn()

        val body = jsonMapper.readTree(result.response.getContentAsString())
        val shortCode = body.get("shortCode").asString()
        val shortUrl = body.get("shortUrl").asString()

        assertThat(result.response.getHeader("Location")).isEqualTo("/$shortCode")
        assertThat(shortUrl).isEqualTo("http://localhost:8080/$shortCode")
    }

    @Test
    @DisplayName("C13: repeated longUrl yields a different shortCode (no deduplication)")
    fun should_issue_distinct_short_codes_when_long_url_repeats() {
        val payload = """{"longUrl": "https://example.com/dup"}"""

        fun create(): String {
            val result = mockMvc.post("/links") {
                contentType = MediaType.APPLICATION_JSON
                content = payload
            }.andExpect {
                status { isCreated() }
            }.andReturn()
            return jsonMapper.readTree(result.response.getContentAsString()).get("shortCode").asString()
        }

        val first = create()
        val second = create()

        assertThat(first).matches("[0-9a-zA-Z]{6}")
        assertThat(second).matches("[0-9a-zA-Z]{6}")
        assertThat(second).isNotEqualTo(first)
    }
}

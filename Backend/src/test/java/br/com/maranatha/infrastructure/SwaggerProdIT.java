package br.com.maranatha.infrastructure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("prod")
class SwaggerProdIT extends BaseIntegrationTest{

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should RETURN 404 for Swagger UI in PROD profile (Security Check)")
    void shouldBlockSwaggerUiInProd() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should RETURN 404 for OpenApi JSON docs in PROD profile")
    void shouldBlockApiDocsInProd() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isNotFound());
    }
}

package com.longtn.vocab.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("VocabLearner API")
                        .version("v1.0")
                        .description("API cho ứng dụng học từ vựng context-based")
                        .contact(new Contact()
                                .name("VocabLearner Team")
                                .email("support@vocablearner.com")));
    }
}


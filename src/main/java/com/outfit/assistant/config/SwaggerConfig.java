package com.outfit.assistant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智能穿搭助手 API")
                        .version("1.0.0")
                        .description("智能穿搭助手小程序后端接口文档")
                        .contact(new Contact()
                                .name("Outfit Assistant Team")
                                .email("contact@outfit-assistant.com")));
    }
}

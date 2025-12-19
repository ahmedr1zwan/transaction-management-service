package com.transaction.service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

@Configuration
@RestController
public class SwaggerConfig {
    
    /**
     * Redirect /swagger-ui.html to the correct Swagger UI path
     */
    @GetMapping("/swagger-ui.html")
    public RedirectView redirectSwaggerUI() {
        return new RedirectView("/swagger-ui/index.html");
    }
}


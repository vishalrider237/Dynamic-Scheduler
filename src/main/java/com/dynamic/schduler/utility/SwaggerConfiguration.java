package com.dynamic.schduler.utility;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfiguration {
	 @Autowired
	    private RequestMappingHandlerMapping requestMappingHandlerMapping;

	    private int countAppApis() {
	        return (int) requestMappingHandlerMapping
	                .getHandlerMethods()
	                .entrySet()
	                .stream()
	                .filter(entry -> entry.getValue()
	                        .getBeanType()
	                        .getPackageName()
	                        .startsWith("com.dynamic.schduler")) 
	                .count();
	    }

	    @Bean
	    public OpenAPI customOpenAPI() {
	        int totalApis = countAppApis();

	        return new OpenAPI()
	                .info(new Info()
	                        .title("Checklist all APIs")
	                        .version("1.0")
	                        .description(
	                            "APIs for MyApp." +
	                            "\n\n Total API Count: " + totalApis +
	                            "\n\n **Created By: Vishal Pandey**" 
	                        )
	                        .contact(new Contact().name("Vishal Pandey")) 
	                );
	    }
}

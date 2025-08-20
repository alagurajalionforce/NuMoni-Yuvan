package com.nuMoni.config;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;



@Configuration
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate() {
    	   RestTemplate restTemplate = new RestTemplate();

           // Create a list to hold message converters
           List<HttpMessageConverter<?>> messageConverters = new ArrayList<>();
           // Add a message converter to handle JSON
           
           MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
           converter.setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));        

           messageConverters.add(converter);
           // Add a message converter to handle Text and HTML
           messageConverters.add(new StringHttpMessageConverter(StandardCharsets.UTF_8));
           


           // Assign the message converters to the RestTemplate
           restTemplate.setMessageConverters(messageConverters);
        return restTemplate;
    }
}


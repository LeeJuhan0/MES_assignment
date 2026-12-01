package com.minimes.core.config;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/** React 화면 제공, API 가 아닌 경로는 index.html 로 응답 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String API_PREFIX = "api/";
    private static final Resource INDEX = new ClassPathResource("/static/index.html");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new SpaResourceResolver());
    }

    /** 확장자 없는 경로에 파일이 없으면 화면 경로로 보고 index.html 반환 */
    private static class SpaResourceResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource resource = super.getResource(resourcePath, location);
            if (resource != null) {
                return resource;
            }
            if (resourcePath.startsWith(API_PREFIX) || resourcePath.contains(".") || !INDEX.exists()) {
                return null;
            }
            return INDEX;
        }
    }
}

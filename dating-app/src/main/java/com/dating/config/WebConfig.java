package com.dating.config;

import com.dating.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Addresses of the pages of the single-page frontend (the feed lives at "/").
     * Opening or refreshing any of them returns index.html; app.js then shows the right page.
     * Keep in sync with ROUTES in app.js.
     */
    public static final String[] PAGE_ROUTES = {"/news", "/login", "/register", "/profile", "/admin", "/moderator"};

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(FileService.UPLOAD_URL_PREFIX + "**")
                .addResourceLocations("file:" + uploadDir + "/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String route : PAGE_ROUTES) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }
}

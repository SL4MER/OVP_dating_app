package com.dating.config;

import com.dating.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Настройка Spring MVC: раздача загруженных файлов и маршруты страниц одностраничного фронтенда. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Адреса страниц одностраничного фронтенда (лента новостей находится по адресу "/").
     * При открытии или обновлении любого из них возвращается index.html, а app.js показывает нужную страницу.
     * Список нужно держать в синхронизации с ROUTES в app.js.
     */
    public static final String[] PAGE_ROUTES = {"/news", "/login", "/register", "/profile", "/admin", "/moderator"};

    /** Каталог на диске, в который сохраняются загруженные файлы (настройка {@code app.upload.dir}). */
    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Публикует каталог загрузок по URL-префиксу {@link FileService#UPLOAD_URL_PREFIX}, чтобы загруженные файлы были доступны по HTTP.
     *
     * @param registry реестр обработчиков статических ресурсов
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(FileService.UPLOAD_URL_PREFIX + "**")
                .addResourceLocations("file:" + uploadDir + "/");
    }

    /**
     * Настраивает переходы страниц фронтенда на {@code index.html} (forward) для всех адресов из {@link #PAGE_ROUTES}.
     *
     * @param registry реестр контроллеров представлений
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String route : PAGE_ROUTES) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }
}

package org.example.webfinalwork.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Autowired
    private BoardOwnerInterceptor boardOwnerInterceptor;

    @Autowired
    private SessionRefreshInterceptor sessionRefreshInterceptor;

    @Autowired
    private BannedWriteInterceptor bannedWriteInterceptor;

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private CsrfInterceptor csrfInterceptor;

    @Autowired
    private UploadPathResolver uploadPathResolver;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sessionRefreshInterceptor)
                .excludePathPatterns("/static/**", "/uploads/**", "/avatars/**", "/favicon.ico");
        registry.addInterceptor(bannedWriteInterceptor)
                .excludePathPatterns("/static/**", "/uploads/**", "/avatars/**", "/favicon.ico");
        registry.addInterceptor(loginInterceptor);
        registry.addInterceptor(csrfInterceptor);
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**");
        registry.addInterceptor(boardOwnerInterceptor)
                .addPathPatterns("/board-owner/**");
    }

    /**
     * 映射本地上传的图片/头像（WangEditor 返回 /uploads/xxx，需单独配置才能访问）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String images = uploadPathResolver.toFileUrl(uploadPathResolver.getImagesDir());
        String avatars = uploadPathResolver.toFileUrl(uploadPathResolver.getAvatarsDir());
        String legacyBase = System.getProperty("user.dir").replace("\\", "/") + "/src/main/resources/static/";
        String legacyImages = "file:" + legacyBase + "uploads/";
        String legacyAvatars = "file:" + legacyBase + "avatars/";

        registry.addResourceHandler("/uploads/**", "/static/uploads/**")
                .addResourceLocations(images, legacyImages);
        registry.addResourceHandler("/avatars/**", "/static/avatars/**")
                .addResourceLocations(avatars, legacyAvatars);
    }
}
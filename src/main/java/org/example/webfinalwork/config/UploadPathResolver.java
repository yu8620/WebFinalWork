package org.example.webfinalwork.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 统一本地上传目录（项目根目录下，便于打包部署后持久化）
 */
@Component
public class UploadPathResolver {

    @Value("${bbs.upload-dir:uploads}")
    private String uploadDir;

    public String getBaseDir() {
        String base = System.getProperty("user.dir") + File.separator + uploadDir;
        File dir = new File(base);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return base + File.separator;
    }

    public String getImagesDir() {
        String path = getBaseDir() + "images" + File.separator;
        new File(path).mkdirs();
        return path;
    }

    public String getAvatarsDir() {
        String path = getBaseDir() + "avatars" + File.separator;
        new File(path).mkdirs();
        return path;
    }

    public String toImagesUrl(String filename) {
        return "/static/uploads/" + filename;
    }

    public String toAvatarsUrl(String filename) {
        return "/static/avatars/" + filename;
    }

    public String toFileUrl(String imagesOrAvatarsPath) {
        return "file:" + imagesOrAvatarsPath.replace("\\", "/");
    }
}

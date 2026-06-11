package org.example.webfinalwork.controller;



import jakarta.servlet.http.HttpSession;

import org.example.webfinalwork.config.RequireLogin;

import org.example.webfinalwork.config.UploadPathResolver;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;



import java.io.File;

import java.io.IOException;

import java.util.HashMap;

import java.util.Map;

import java.util.UUID;



@Controller

public class UploadController {



    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;



    @Autowired

    private UploadPathResolver uploadPathResolver;



    @PostMapping("/upload/image")

    @ResponseBody

    @RequireLogin

    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file, HttpSession session) {

        Map<String, Object> result = new HashMap<>();



        if (file.isEmpty()) {

            result.put("errno", 1);

            result.put("message", "文件为空");

            return result;

        }



        if (file.getSize() > MAX_IMAGE_SIZE) {

            result.put("errno", 1);

            result.put("message", "图片大小不能超过 5MB");

            return result;

        }



        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || !originalFilename.contains(".")) {

            result.put("errno", 1);

            result.put("message", "文件名无效");

            return result;

        }



        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

        if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)")) {

            result.put("errno", 1);

            result.put("message", "仅支持 jpg/png/gif/webp 格式");

            return result;

        }



        try {

            String newFilename = UUID.randomUUID() + extension;

            String uploadDir = uploadPathResolver.getImagesDir();

            file.transferTo(new File(uploadDir + newFilename));



            result.put("errno", 0);

            Map<String, String> data = new HashMap<>();

            data.put("url", uploadPathResolver.toImagesUrl(newFilename));

            result.put("data", data);



        } catch (IOException e) {

            result.put("errno", 1);

            result.put("message", "上传失败：" + e.getMessage());

        }



        return result;

    }

}


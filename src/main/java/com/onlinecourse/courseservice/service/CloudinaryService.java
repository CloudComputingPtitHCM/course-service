package com.onlinecourse.courseservice.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    @Autowired
    private Cloudinary cloudinary;

    @SuppressWarnings("unchecked")
    public String uploadFile(MultipartFile file) throws IOException {
        Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "online-course/image"));
        return uploadResult.get("secure_url").toString(); // link ảnh
    }

    @SuppressWarnings("unchecked")
    public String uploadVideo(MultipartFile file) throws IOException {
        Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap(
                        "folder", "online-course/video",
                        "resource_type", "video", // required for Cloudinary to recognize as video
                        "timeout", 300000 // 5 minutes timeout for large video files
                ));
        return uploadResult.get("secure_url").toString(); // video link
    }
}
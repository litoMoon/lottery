package com.example.lotterysystem.service;

import org.springframework.web.multipart.MultipartFile;

public interface PictureService {
    String savaPicture(MultipartFile multipartFile);

}

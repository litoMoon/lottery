package com.example.lotterysystem.service.impl;

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.service.PictureService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class PictureServiceImpl implements PictureService {
    @Value("${pic.local-path}")
    private String picLocalPath;

    @Override
    public String savaPicture(MultipartFile pic) {
        File dir = new File(picLocalPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        //获取文件名
        String fileName = pic.getOriginalFilename();
        //断言
        assert fileName != null;
        //获取文件名后缀
        String suffixName = fileName.substring(fileName.lastIndexOf("."));
        //生成随机数防止图片重命名
        fileName = UUID.randomUUID() + fileName;
        try {
            pic.transferTo(new File(picLocalPath + "/" + fileName));
        } catch (IOException e) {
            throw new ServiceException(ServiceErrorCodeConstants.UPLOAD_PIC_ERROR);
        }
        return fileName;//生成的唯一图片的索引名
    }
}

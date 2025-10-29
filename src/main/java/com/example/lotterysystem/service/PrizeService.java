package com.example.lotterysystem.service;

import com.example.lotterysystem.controller.param.PrizeCreateParam;
import com.example.lotterysystem.controller.param.PageListParam;
import com.example.lotterysystem.service.dto.PrizeCreateDTO;
import com.example.lotterysystem.service.dto.PageListDTO;
import com.example.lotterysystem.service.dto.PrizeListDTO;
import org.springframework.web.multipart.MultipartFile;

public interface PrizeService {
    PrizeCreateDTO prizeCreate(PrizeCreateParam param, MultipartFile pic);

    PageListDTO<PrizeListDTO> findPrizeList(PageListParam param);
}

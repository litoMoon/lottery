package com.example.lotterysystem.controller;

import com.example.lotterysystem.common.pojo.CommonResult;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.example.lotterysystem.controller.param.PrizeCreateParam;
import com.example.lotterysystem.controller.param.PageListParam;
import com.example.lotterysystem.controller.result.PrizeCreateResult;
import com.example.lotterysystem.controller.result.PrizeListResult;
import com.example.lotterysystem.service.PictureService;
import com.example.lotterysystem.service.PrizeService;
import com.example.lotterysystem.service.dto.PrizeCreateDTO;
import com.example.lotterysystem.service.dto.PageListDTO;
import com.example.lotterysystem.service.dto.PrizeListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
public class PrizeController {
    @Autowired
    PictureService pictureService;
    @Autowired
    PrizeService prizeService;

    @RequestMapping("/pic/upload")
    public CommonResult<String> pictureUpload(MultipartFile multipartFile) {
        return CommonResult.success(pictureService.savaPicture(multipartFile));
    }

    @RequestMapping("/prize/create")
    public CommonResult<PrizeCreateResult> prizeCreate(@Validated @RequestPart("param") PrizeCreateParam param,
                                                       @RequestPart("prizePic") MultipartFile pic) {
        log.info("prizeCreate PrizeCreateParam:{}", JacksonUtil.writeValueAsString(param));
        PrizeCreateDTO prizeCreateDTO = prizeService.prizeCreate(param, pic);
        return CommonResult.success(ConvertUtil.convertToPrizeCreateResult(prizeCreateDTO));
    }

    @RequestMapping("/prize/find-list")
    public CommonResult<PrizeListResult> findPrizeList(PageListParam param) {
        PageListDTO<PrizeListDTO> pageListDTO = prizeService.findPrizeList(param);//进行查询
        return CommonResult.success(ConvertUtil.convertToPrizeListResult(pageListDTO));
    }

}

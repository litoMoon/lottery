package com.example.lotterysystem.service.impl;

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.controller.param.PrizeCreateParam;
import com.example.lotterysystem.controller.param.PageListParam;
import com.example.lotterysystem.dao.Mapper.PrizeMapper;
import com.example.lotterysystem.dao.dataobject.PrizeDO;
import com.example.lotterysystem.service.PictureService;
import com.example.lotterysystem.service.PrizeService;
import com.example.lotterysystem.service.dto.ActivityListDTO;
import com.example.lotterysystem.service.dto.PrizeCreateDTO;
import com.example.lotterysystem.service.dto.PageListDTO;
import com.example.lotterysystem.service.dto.PrizeListDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrizeServiceImpl implements PrizeService {

    @Autowired
    PictureService pictureService;
    @Autowired
    PrizeMapper prizeMapper;

    @Override
    public PrizeCreateDTO prizeCreate(PrizeCreateParam param, MultipartFile pic) {
        String path = pictureService.savaPicture(pic);
        PrizeDO prizeDO = ConvertUtil.convertToPrizeDO(param, path);
        int result = prizeMapper.insert(prizeDO);
        if (result != 1) {
            throw new ServiceException(ServiceErrorCodeConstants.PRIZE_UPLOAD_ERROR);
        }
        PrizeCreateDTO prizeCreateDTO = new PrizeCreateDTO();
        prizeCreateDTO.setPrizeId(prizeDO.getId());
        return prizeCreateDTO;
    }

    @Override
    public PageListDTO<PrizeListDTO> findPrizeList(PageListParam param) {
        PageListDTO<PrizeListDTO> pageListDTO = new PageListDTO<>();
        long total = prizeMapper.selectPrizeListCount();
        List<PrizeDO> prizeDO = null;
        if (param.getPageSize() == null) {
            prizeDO = prizeMapper.selectPrizeList(param.offset(), total);
        } else {
            prizeDO = prizeMapper.selectPrizeList(param.offset(), param.getPageSize());
        }
        pageListDTO.setTotal(total);
        pageListDTO.setRecords(prizeDO.stream()
                .map(pDO -> {
                    PrizeListDTO prizeListDTO = new PrizeListDTO();
                    prizeListDTO.setPrizeId(pDO.getId());
                    prizeListDTO.setName(pDO.getName());
                    prizeListDTO.setDescription(pDO.getDescription());
                    prizeListDTO.setImageUrl(pDO.getImageUrl());
                    prizeListDTO.setPrice(pDO.getPrice());
                    return prizeListDTO;
                }).collect(Collectors.toList()));
        return pageListDTO;
    }
}

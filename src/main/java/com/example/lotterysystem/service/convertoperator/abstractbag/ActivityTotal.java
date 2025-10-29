package com.example.lotterysystem.service.convertoperator.abstractbag;

import com.example.lotterysystem.service.dto.ConvertToAimStatus;

public abstract class ActivityTotal {
   abstract public int sequence();
    abstract public Boolean needConvert(ConvertToAimStatus convertToAimStatus);
    abstract public Boolean convert(ConvertToAimStatus convertToAimStatus);
}

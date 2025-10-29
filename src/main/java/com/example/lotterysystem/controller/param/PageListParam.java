package com.example.lotterysystem.controller.param;

import lombok.Data;

@Data
public class PageListParam {
    private Integer currentPage=1;//表示查询的是第几页
    private Integer pageSize;//表示当前页查询多少条
    public int offset(){
        if(pageSize==null){
            return 0;
        }
        return (currentPage-1)*pageSize;
    }
}

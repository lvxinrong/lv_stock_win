package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StockMapper {

    @Select("SELECT id, ts_code, name, industry, market, created_at, updated_at FROM stock WHERE id = #{id}")
    Stock findById(@Param("id") Long id);

    @Select("SELECT id, ts_code, name, industry, market, created_at, updated_at FROM stock")
    List<Stock> findAll();
}

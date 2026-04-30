package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.StockBasic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StockBasicMapper {

    @Select("SELECT ts_code, symbol, name, area, industry, cnspell, market, list_date, act_name, act_ent_type FROM stock_basic WHERE ts_code = #{tsCode}")
    StockBasic findByTsCode(@Param("tsCode") String tsCode);

    @Select("SELECT ts_code, symbol, name, area, industry, cnspell, market, list_date, act_name, act_ent_type FROM stock_basic")
    List<StockBasic> findAll();

    @Select("SELECT ts_code, symbol, name, area, industry, cnspell, market, list_date, act_name, act_ent_type FROM stock_basic WHERE name LIKE CONCAT('%', #{keyword}, '%') OR ts_code LIKE CONCAT('%', #{keyword}, '%')")
    List<StockBasic> search(@Param("keyword") String keyword);

    @Select("<script>SELECT ts_code, name FROM stock_basic WHERE ts_code IN <foreach collection='tsCodes' item='code' open='(' separator=',' close=')'>#{code}</foreach></script>")
    List<StockBasic> findByTsCodes(@Param("tsCodes") List<String> tsCodes);

    @Select("SELECT ts_code, symbol, name, area, industry, cnspell, market, list_date, act_name, act_ent_type FROM stock_basic WHERE industry = #{industry}")
    List<StockBasic> findByIndustry(@Param("industry") String industry);
}

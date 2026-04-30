package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.IndexBasic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface IndexBasicMapper {

    @Select("SELECT ts_code, name, market, publisher, category, base_date, base_point, list_date FROM index_basic WHERE ts_code = #{tsCode}")
    IndexBasic findByTsCode(@Param("tsCode") String tsCode);

    @Select("SELECT ts_code, name, market, publisher, category, base_date, base_point, list_date FROM index_basic ORDER BY ts_code")
    List<IndexBasic> findAll();

    @Select("SELECT ts_code, name, market, publisher, category, base_date, base_point, list_date FROM index_basic WHERE market = #{market} ORDER BY ts_code")
    List<IndexBasic> findByMarket(@Param("market") String market);

    @Select("SELECT ts_code, name, market, publisher, category, base_date, base_point, list_date FROM index_basic WHERE category = #{category} ORDER BY ts_code")
    List<IndexBasic> findByCategory(@Param("category") String category);

    @Select("SELECT ts_code, name, market, publisher, category, base_date, base_point, list_date FROM index_basic WHERE name LIKE CONCAT('%', #{keyword}, '%') OR ts_code LIKE CONCAT('%', #{keyword}, '%') ORDER BY ts_code")
    List<IndexBasic> search(@Param("keyword") String keyword);
}

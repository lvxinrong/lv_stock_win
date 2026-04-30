package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.TradeCal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TradeCalMapper {

    @Select("SELECT exchange, cal_date, is_open, pretrade_date FROM trade_cal WHERE exchange = #{exchange} AND cal_date = #{calDate}")
    TradeCal findByExchangeAndCalDate(@Param("exchange") String exchange, @Param("calDate") String calDate);

    @Select("SELECT exchange, cal_date, is_open, pretrade_date FROM trade_cal WHERE exchange = #{exchange} ORDER BY cal_date")
    List<TradeCal> findByExchange(@Param("exchange") String exchange);

    @Select("SELECT exchange, cal_date, is_open, pretrade_date FROM trade_cal WHERE exchange = #{exchange} AND cal_date BETWEEN #{startDate} AND #{endDate} ORDER BY cal_date")
    List<TradeCal> findByDateRange(@Param("exchange") String exchange, @Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT exchange, cal_date, is_open, pretrade_date FROM trade_cal WHERE exchange = #{exchange} AND cal_date BETWEEN #{startDate} AND #{endDate} AND is_open = 1 ORDER BY cal_date")
    List<TradeCal> findOpenDays(@Param("exchange") String exchange, @Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT exchange, cal_date, is_open, pretrade_date FROM trade_cal WHERE exchange = #{exchange} AND cal_date LIKE CONCAT(#{month}, '%') ORDER BY cal_date")
    List<TradeCal> findByMonth(@Param("exchange") String exchange, @Param("month") String month);
}

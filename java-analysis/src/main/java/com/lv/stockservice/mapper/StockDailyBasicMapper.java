package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.StockDailyBasic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StockDailyBasicMapper {

    @Select("SELECT ts_code, trade_date, close, turnover_rate, turnover_rate_f, volume_ratio, pe, pe_ttm, pb, ps, ps_ttm, dv_ratio, dv_ttm, total_share, float_share, free_share, total_mv, circ_mv FROM stock_daily_basic WHERE ts_code = #{tsCode} AND trade_date = #{tradeDate}")
    StockDailyBasic findByTsCodeAndTradeDate(@Param("tsCode") String tsCode, @Param("tradeDate") String tradeDate);

    @Select("SELECT ts_code, trade_date, close, turnover_rate, turnover_rate_f, volume_ratio, pe, pe_ttm, pb, ps, ps_ttm, dv_ratio, dv_ttm, total_share, float_share, free_share, total_mv, circ_mv FROM stock_daily_basic WHERE ts_code = #{tsCode} ORDER BY trade_date DESC")
    List<StockDailyBasic> findByTsCode(@Param("tsCode") String tsCode);

    @Select("SELECT ts_code, trade_date, close, turnover_rate, turnover_rate_f, volume_ratio, pe, pe_ttm, pb, ps, ps_ttm, dv_ratio, dv_ttm, total_share, float_share, free_share, total_mv, circ_mv FROM stock_daily_basic WHERE trade_date = #{tradeDate} ORDER BY ts_code")
    List<StockDailyBasic> findByTradeDate(@Param("tradeDate") String tradeDate);

    @Select("SELECT ts_code, trade_date, close, turnover_rate, turnover_rate_f, volume_ratio, pe, pe_ttm, pb, ps, ps_ttm, dv_ratio, dv_ttm, total_share, float_share, free_share, total_mv, circ_mv FROM stock_daily_basic WHERE ts_code = #{tsCode} AND trade_date BETWEEN #{startDate} AND #{endDate} ORDER BY trade_date")
    List<StockDailyBasic> findByDateRange(@Param("tsCode") String tsCode, @Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT ts_code, trade_date, close, turnover_rate, turnover_rate_f, volume_ratio, pe, pe_ttm, pb, ps, ps_ttm, dv_ratio, dv_ttm, total_share, float_share, free_share, total_mv, circ_mv FROM stock_daily_basic WHERE ts_code = #{tsCode} ORDER BY trade_date DESC LIMIT 1")
    StockDailyBasic findLatest(@Param("tsCode") String tsCode);
}

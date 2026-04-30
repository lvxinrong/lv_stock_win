package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.IndexDaily;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface IndexDailyMapper {

    @Select("SELECT ts_code, trade_date, `open`, high, low, `close`, pre_close, `change`, pct_chg, vol, amount FROM index_daily WHERE ts_code = #{tsCode} AND trade_date = #{tradeDate}")
    IndexDaily findByTsCodeAndTradeDate(@Param("tsCode") String tsCode, @Param("tradeDate") String tradeDate);

    @Select("SELECT ts_code, trade_date, `open`, high, low, `close`, pre_close, `change`, pct_chg, vol, amount FROM index_daily WHERE ts_code = #{tsCode} ORDER BY trade_date DESC")
    List<IndexDaily> findByTsCode(@Param("tsCode") String tsCode);

    @Select("SELECT ts_code, trade_date, `open`, high, low, `close`, pre_close, `change`, pct_chg, vol, amount FROM index_daily WHERE trade_date = #{tradeDate} ORDER BY ts_code")
    List<IndexDaily> findByTradeDate(@Param("tradeDate") String tradeDate);

    @Select("SELECT ts_code, trade_date, `open`, high, low, `close`, pre_close, `change`, pct_chg, vol, amount FROM index_daily WHERE ts_code = #{tsCode} AND trade_date BETWEEN #{startDate} AND #{endDate} ORDER BY trade_date")
    List<IndexDaily> findByDateRange(@Param("tsCode") String tsCode, @Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT ts_code, trade_date, `open`, high, low, `close`, pre_close, `change`, pct_chg, vol, amount FROM index_daily WHERE ts_code = #{tsCode} ORDER BY trade_date DESC LIMIT 1")
    IndexDaily findLatest(@Param("tsCode") String tsCode);
}

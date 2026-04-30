package com.lv.stockservice.mapper;

import com.lv.stockservice.entity.LimitListThs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LimitListThsMapper {

    @Select("SELECT trade_date, ts_code, name, price, pct_chg, open_num, lu_desc, limit_type, tag, status, limit_order, limit_amount, turnover_rate, free_float, lu_limit_order, limit_up_suc_rate, turnover, market_type FROM limit_list_ths WHERE trade_date = #{tradeDate} AND ts_code = #{tsCode}")
    LimitListThs findByTradeDateAndTsCode(@Param("tradeDate") String tradeDate, @Param("tsCode") String tsCode);

    @Select("SELECT trade_date, ts_code, name, price, pct_chg, open_num, lu_desc, limit_type, tag, status, limit_order, limit_amount, turnover_rate, free_float, lu_limit_order, limit_up_suc_rate, turnover, market_type FROM limit_list_ths WHERE trade_date = #{tradeDate} ORDER BY pct_chg DESC")
    List<LimitListThs> findByTradeDate(@Param("tradeDate") String tradeDate);

    @Select("SELECT trade_date, ts_code, name, price, pct_chg, open_num, lu_desc, limit_type, tag, status, limit_order, limit_amount, turnover_rate, free_float, lu_limit_order, limit_up_suc_rate, turnover, market_type FROM limit_list_ths WHERE ts_code = #{tsCode} ORDER BY trade_date DESC")
    List<LimitListThs> findByTsCode(@Param("tsCode") String tsCode);

    @Select("SELECT trade_date, ts_code, name, price, pct_chg, open_num, lu_desc, limit_type, tag, status, limit_order, limit_amount, turnover_rate, free_float, lu_limit_order, limit_up_suc_rate, turnover, market_type FROM limit_list_ths WHERE trade_date = #{tradeDate} AND limit_type = #{limitType} ORDER BY pct_chg DESC")
    List<LimitListThs> findByTradeDateAndLimitType(@Param("tradeDate") String tradeDate, @Param("limitType") String limitType);
}

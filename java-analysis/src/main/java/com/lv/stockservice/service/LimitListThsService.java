package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.LimitListThs;
import com.lv.stockservice.mapper.LimitListThsMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LimitListThsService {

    private final LimitListThsMapper limitListThsMapper;

    public LimitListThsService(LimitListThsMapper limitListThsMapper) {
        this.limitListThsMapper = limitListThsMapper;
    }

    public LimitListThs getByTradeDateAndTsCode(String tradeDate, String tsCode) {
        return limitListThsMapper.findByTradeDateAndTsCode(tradeDate, tsCode);
    }

    public PageInfo<LimitListThs> getByTradeDate(String tradeDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<LimitListThs> list = limitListThsMapper.findByTradeDate(tradeDate);
        return new PageInfo<>(list);
    }

    public PageInfo<LimitListThs> getByTsCode(String tsCode, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<LimitListThs> list = limitListThsMapper.findByTsCode(tsCode);
        return new PageInfo<>(list);
    }

    public PageInfo<LimitListThs> getByTradeDateAndLimitType(String tradeDate, String limitType, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<LimitListThs> list = limitListThsMapper.findByTradeDateAndLimitType(tradeDate, limitType);
        return new PageInfo<>(list);
    }
}

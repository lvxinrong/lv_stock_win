package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.TradeCal;
import com.lv.stockservice.mapper.TradeCalMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TradeCalService {

    private final TradeCalMapper tradeCalMapper;

    public TradeCalService(TradeCalMapper tradeCalMapper) {
        this.tradeCalMapper = tradeCalMapper;
    }

    public TradeCal getByExchangeAndDate(String exchange, String calDate) {
        return tradeCalMapper.findByExchangeAndCalDate(exchange, calDate);
    }

    public PageInfo<TradeCal> getByExchange(String exchange, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TradeCal> list = tradeCalMapper.findByExchange(exchange);
        return new PageInfo<>(list);
    }

    public PageInfo<TradeCal> getByDateRange(String exchange, String startDate, String endDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TradeCal> list = tradeCalMapper.findByDateRange(exchange, startDate, endDate);
        return new PageInfo<>(list);
    }

    public PageInfo<TradeCal> getOpenDays(String exchange, String startDate, String endDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TradeCal> list = tradeCalMapper.findOpenDays(exchange, startDate, endDate);
        return new PageInfo<>(list);
    }

    public PageInfo<TradeCal> getByMonth(String exchange, String month, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TradeCal> list = tradeCalMapper.findByMonth(exchange, month);
        return new PageInfo<>(list);
    }
}

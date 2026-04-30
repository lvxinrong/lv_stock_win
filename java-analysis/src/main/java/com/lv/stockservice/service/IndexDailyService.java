package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.IndexDaily;
import com.lv.stockservice.mapper.IndexDailyMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndexDailyService {

    private final IndexDailyMapper indexDailyMapper;

    public IndexDailyService(IndexDailyMapper indexDailyMapper) {
        this.indexDailyMapper = indexDailyMapper;
    }

    public IndexDaily getByTsCodeAndDate(String tsCode, String tradeDate) {
        return indexDailyMapper.findByTsCodeAndTradeDate(tsCode, tradeDate);
    }

    public PageInfo<IndexDaily> getByTsCode(String tsCode, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexDaily> list = indexDailyMapper.findByTsCode(tsCode);
        return new PageInfo<>(list);
    }

    public PageInfo<IndexDaily> getByTradeDate(String tradeDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexDaily> list = indexDailyMapper.findByTradeDate(tradeDate);
        return new PageInfo<>(list);
    }

    public PageInfo<IndexDaily> getByDateRange(String tsCode, String startDate, String endDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexDaily> list = indexDailyMapper.findByDateRange(tsCode, startDate, endDate);
        return new PageInfo<>(list);
    }

    public IndexDaily getLatest(String tsCode) {
        return indexDailyMapper.findLatest(tsCode);
    }
}

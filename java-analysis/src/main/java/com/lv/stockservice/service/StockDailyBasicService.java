package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.StockDailyBasic;
import com.lv.stockservice.mapper.StockDailyBasicMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StockDailyBasicService {

    private final StockDailyBasicMapper stockDailyBasicMapper;
    private final StockBasicService stockBasicService;

    public StockDailyBasicService(StockDailyBasicMapper stockDailyBasicMapper, StockBasicService stockBasicService) {
        this.stockDailyBasicMapper = stockDailyBasicMapper;
        this.stockBasicService = stockBasicService;
    }

    public StockDailyBasic getByTsCodeAndDate(String tsCode, String tradeDate) {
        StockDailyBasic data = stockDailyBasicMapper.findByTsCodeAndTradeDate(tsCode, tradeDate);
        if (data != null) {
            fillStockName(data);
        }
        return data;
    }

    public PageInfo<StockDailyBasic> getByTsCode(String tsCode, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockDailyBasic> list = stockDailyBasicMapper.findByTsCode(tsCode);
        fillStockNames(list);
        return new PageInfo<>(list);
    }

    public PageInfo<StockDailyBasic> getByTradeDate(String tradeDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockDailyBasic> list = stockDailyBasicMapper.findByTradeDate(tradeDate);
        fillStockNames(list);
        return new PageInfo<>(list);
    }

    public PageInfo<StockDailyBasic> getByDateRange(String tsCode, String startDate, String endDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockDailyBasic> list = stockDailyBasicMapper.findByDateRange(tsCode, startDate, endDate);
        fillStockNames(list);
        return new PageInfo<>(list);
    }

    public StockDailyBasic getLatest(String tsCode) {
        StockDailyBasic data = stockDailyBasicMapper.findLatest(tsCode);
        if (data != null) {
            fillStockName(data);
        }
        return data;
    }

    private void fillStockName(StockDailyBasic item) {
        Map<String, String> nameMap = stockBasicService.getStockNameMap(List.of(item.getTsCode()));
        item.setStockName(nameMap.get(item.getTsCode()));
    }

    private void fillStockNames(List<StockDailyBasic> list) {
        if (list == null || list.isEmpty()) return;
        Set<String> tsCodes = list.stream().map(StockDailyBasic::getTsCode).collect(Collectors.toSet());
        Map<String, String> nameMap = stockBasicService.getStockNameMap(tsCodes);
        for (StockDailyBasic item : list) {
            item.setStockName(nameMap.get(item.getTsCode()));
        }
    }
}

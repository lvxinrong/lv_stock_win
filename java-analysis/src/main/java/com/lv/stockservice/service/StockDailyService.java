package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.StockDaily;
import com.lv.stockservice.mapper.StockDailyMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StockDailyService {

    private final StockDailyMapper stockDailyMapper;
    private final StockBasicService stockBasicService;

    public StockDailyService(StockDailyMapper stockDailyMapper, StockBasicService stockBasicService) {
        this.stockDailyMapper = stockDailyMapper;
        this.stockBasicService = stockBasicService;
    }

    public StockDaily getByTsCodeAndDate(String tsCode, String tradeDate) {
        StockDaily data = stockDailyMapper.findByTsCodeAndTradeDate(tsCode, tradeDate);
        if (data != null) {
            fillStockName(data);
        }
        return data;
    }

    public PageInfo<StockDaily> getByTsCode(String tsCode, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockDaily> list = stockDailyMapper.findByTsCode(tsCode);
        fillStockNames(list);
        return new PageInfo<>(list);
    }

    public PageInfo<StockDaily> getByTradeDate(String tradeDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockDaily> list = stockDailyMapper.findByTradeDate(tradeDate);
        fillStockNames(list);
        return new PageInfo<>(list);
    }

    public PageInfo<StockDaily> getByDateRange(String tsCode, String startDate, String endDate, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockDaily> list = stockDailyMapper.findByDateRange(tsCode, startDate, endDate);
        fillStockNames(list);
        return new PageInfo<>(list);
    }

    public StockDaily getLatest(String tsCode) {
        StockDaily data = stockDailyMapper.findLatest(tsCode);
        if (data != null) {
            fillStockName(data);
        }
        return data;
    }

    private void fillStockName(StockDaily item) {
        Map<String, String> nameMap = stockBasicService.getStockNameMap(List.of(item.getTsCode()));
        item.setStockName(nameMap.get(item.getTsCode()));
    }

    private void fillStockNames(List<StockDaily> list) {
        if (list == null || list.isEmpty()) return;
        Set<String> tsCodes = list.stream().map(StockDaily::getTsCode).collect(Collectors.toSet());
        Map<String, String> nameMap = stockBasicService.getStockNameMap(tsCodes);
        for (StockDaily item : list) {
            item.setStockName(nameMap.get(item.getTsCode()));
        }
    }
}

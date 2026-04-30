package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.StockBasic;
import com.lv.stockservice.mapper.StockBasicMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StockBasicService {

    private final StockBasicMapper stockBasicMapper;

    public StockBasicService(StockBasicMapper stockBasicMapper) {
        this.stockBasicMapper = stockBasicMapper;
    }

    public StockBasic getByTsCode(String tsCode) {
        return stockBasicMapper.findByTsCode(tsCode);
    }

    public PageInfo<StockBasic> getAll(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockBasic> list = stockBasicMapper.findAll();
        return new PageInfo<>(list);
    }

    public PageInfo<StockBasic> search(String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockBasic> list = stockBasicMapper.search(keyword);
        return new PageInfo<>(list);
    }

    public PageInfo<StockBasic> getByIndustry(String industry, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockBasic> list = stockBasicMapper.findByIndustry(industry);
        return new PageInfo<>(list);
    }

    public Map<String, String> getStockNameMap(Collection<String> tsCodes) {
        if (tsCodes == null || tsCodes.isEmpty()) {
            return Collections.emptyMap();
        }
        List<String> distinctCodes = tsCodes.stream().distinct().collect(Collectors.toList());
        List<StockBasic> list = stockBasicMapper.findByTsCodes(distinctCodes);
        return list.stream().collect(Collectors.toMap(StockBasic::getTsCode, StockBasic::getName));
    }
}

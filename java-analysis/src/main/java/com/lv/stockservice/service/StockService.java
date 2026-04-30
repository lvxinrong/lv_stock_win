package com.lv.stockservice.service;

import com.lv.stockservice.entity.Stock;
import com.lv.stockservice.mapper.StockMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {

    private final StockMapper stockMapper;

    public StockService(StockMapper stockMapper) {
        this.stockMapper = stockMapper;
    }

    public Stock getById(Long id) {
        return stockMapper.findById(id);
    }

    public List<Stock> getAll() {
        return stockMapper.findAll();
    }
}

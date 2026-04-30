package com.lv.stockservice.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.IndexBasic;
import com.lv.stockservice.mapper.IndexBasicMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndexBasicService {

    private final IndexBasicMapper indexBasicMapper;

    public IndexBasicService(IndexBasicMapper indexBasicMapper) {
        this.indexBasicMapper = indexBasicMapper;
    }

    public IndexBasic getByTsCode(String tsCode) {
        return indexBasicMapper.findByTsCode(tsCode);
    }

    public PageInfo<IndexBasic> getAll(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexBasic> list = indexBasicMapper.findAll();
        return new PageInfo<>(list);
    }

    public PageInfo<IndexBasic> getByMarket(String market, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexBasic> list = indexBasicMapper.findByMarket(market);
        return new PageInfo<>(list);
    }

    public PageInfo<IndexBasic> getByCategory(String category, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexBasic> list = indexBasicMapper.findByCategory(category);
        return new PageInfo<>(list);
    }

    public PageInfo<IndexBasic> search(String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<IndexBasic> list = indexBasicMapper.search(keyword);
        return new PageInfo<>(list);
    }
}

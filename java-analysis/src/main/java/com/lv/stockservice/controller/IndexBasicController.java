package com.lv.stockservice.controller;

import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.IndexBasic;
import com.lv.stockservice.service.IndexBasicService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/index-basic")
public class IndexBasicController {

    private final IndexBasicService indexBasicService;

    public IndexBasicController(IndexBasicService indexBasicService) {
        this.indexBasicService = indexBasicService;
    }

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "50") int pageSize) {
        PageInfo<IndexBasic> page = indexBasicService.getAll(pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/{tsCode}")
    public Map<String, Object> detail(@PathVariable String tsCode) {
        IndexBasic data = indexBasicService.getByTsCode(tsCode);
        return Map.of("code", 0, "data", data);
    }

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String keyword,
                                      @RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<IndexBasic> page = indexBasicService.search(keyword, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/market")
    public Map<String, Object> byMarket(@RequestParam String market,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "50") int pageSize) {
        PageInfo<IndexBasic> page = indexBasicService.getByMarket(market, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/category")
    public Map<String, Object> byCategory(@RequestParam String category,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "50") int pageSize) {
        PageInfo<IndexBasic> page = indexBasicService.getByCategory(category, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }
}

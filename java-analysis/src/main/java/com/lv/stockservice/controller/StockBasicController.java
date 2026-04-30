package com.lv.stockservice.controller;

import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.StockBasic;
import com.lv.stockservice.service.StockBasicService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stock-basic")
public class StockBasicController {

    private final StockBasicService stockBasicService;

    public StockBasicController(StockBasicService stockBasicService) {
        this.stockBasicService = stockBasicService;
    }

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<StockBasic> page = stockBasicService.getAll(pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/{tsCode}")
    public Map<String, Object> detail(@PathVariable String tsCode) {
        StockBasic data = stockBasicService.getByTsCode(tsCode);
        return Map.of("code", 0, "data", data);
    }

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String keyword,
                                      @RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<StockBasic> page = stockBasicService.search(keyword, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/industry")
    public Map<String, Object> byIndustry(@RequestParam String industry,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<StockBasic> page = stockBasicService.getByIndustry(industry, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }
}

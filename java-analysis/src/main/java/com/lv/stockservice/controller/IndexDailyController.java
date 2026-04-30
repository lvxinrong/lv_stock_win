package com.lv.stockservice.controller;

import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.IndexDaily;
import com.lv.stockservice.service.IndexDailyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/index-daily")
public class IndexDailyController {

    private final IndexDailyService indexDailyService;

    public IndexDailyController(IndexDailyService indexDailyService) {
        this.indexDailyService = indexDailyService;
    }

    @GetMapping("/{tsCode}/{tradeDate}")
    public Map<String, Object> detail(@PathVariable String tsCode, @PathVariable String tradeDate) {
        IndexDaily data = indexDailyService.getByTsCodeAndDate(tsCode, tradeDate);
        return Map.of("code", 0, "data", data);
    }

    @GetMapping("/ts-code/{tsCode}")
    public Map<String, Object> byTsCode(@PathVariable String tsCode,
                                        @RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<IndexDaily> page = indexDailyService.getByTsCode(tsCode, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/trade-date/{tradeDate}")
    public Map<String, Object> byTradeDate(@PathVariable String tradeDate,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "5000") int pageSize) {
        PageInfo<IndexDaily> page = indexDailyService.getByTradeDate(tradeDate, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/range")
    public Map<String, Object> byDateRange(@RequestParam String tsCode,
                                           @RequestParam String startDate,
                                           @RequestParam String endDate,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<IndexDaily> page = indexDailyService.getByDateRange(tsCode, startDate, endDate, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/latest/{tsCode}")
    public Map<String, Object> latest(@PathVariable String tsCode) {
        IndexDaily data = indexDailyService.getLatest(tsCode);
        return Map.of("code", 0, "data", data);
    }
}

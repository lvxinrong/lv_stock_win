package com.lv.stockservice.controller;

import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.StockDaily;
import com.lv.stockservice.service.StockDailyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stock-daily")
public class StockDailyController {

    private final StockDailyService stockDailyService;

    public StockDailyController(StockDailyService stockDailyService) {
        this.stockDailyService = stockDailyService;
    }

    @GetMapping("/{tsCode}/{tradeDate}")
    public Map<String, Object> detail(@PathVariable String tsCode, @PathVariable String tradeDate) {
        StockDaily data = stockDailyService.getByTsCodeAndDate(tsCode, tradeDate);
        return Map.of("code", 0, "data", data);
    }

    @GetMapping("/ts-code/{tsCode}")
    public Map<String, Object> byTsCode(@PathVariable String tsCode,
                                        @RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<StockDaily> page = stockDailyService.getByTsCode(tsCode, pageNum, pageSize);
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
        PageInfo<StockDaily> page = stockDailyService.getByTradeDate(tradeDate, pageNum, pageSize);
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
        PageInfo<StockDaily> page = stockDailyService.getByDateRange(tsCode, startDate, endDate, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/latest/{tsCode}")
    public Map<String, Object> latest(@PathVariable String tsCode) {
        StockDaily data = stockDailyService.getLatest(tsCode);
        return Map.of("code", 0, "data", data);
    }
}

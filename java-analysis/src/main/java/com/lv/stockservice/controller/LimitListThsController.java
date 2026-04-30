package com.lv.stockservice.controller;

import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.LimitListThs;
import com.lv.stockservice.service.LimitListThsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/limit-list")
public class LimitListThsController {

    private final LimitListThsService limitListThsService;

    public LimitListThsController(LimitListThsService limitListThsService) {
        this.limitListThsService = limitListThsService;
    }

    @GetMapping("/{tradeDate}/{tsCode}")
    public Map<String, Object> detail(@PathVariable String tradeDate, @PathVariable String tsCode) {
        LimitListThs data = limitListThsService.getByTradeDateAndTsCode(tradeDate, tsCode);
        return Map.of("code", 0, "data", data);
    }

    @GetMapping("/trade-date/{tradeDate}")
    public Map<String, Object> byTradeDate(@PathVariable String tradeDate,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "50") int pageSize) {
        PageInfo<LimitListThs> page = limitListThsService.getByTradeDate(tradeDate, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/ts-code/{tsCode}")
    public Map<String, Object> byTsCode(@PathVariable String tsCode,
                                        @RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "20") int pageSize) {
        PageInfo<LimitListThs> page = limitListThsService.getByTsCode(tsCode, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/limit-type")
    public Map<String, Object> byLimitType(@RequestParam String tradeDate,
                                           @RequestParam String limitType,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "50") int pageSize) {
        PageInfo<LimitListThs> page = limitListThsService.getByTradeDateAndLimitType(tradeDate, limitType, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }
}

package com.lv.stockservice.controller;

import com.github.pagehelper.PageInfo;
import com.lv.stockservice.entity.TradeCal;
import com.lv.stockservice.service.TradeCalService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/trade-cal")
public class TradeCalController {

    private final TradeCalService tradeCalService;

    public TradeCalController(TradeCalService tradeCalService) {
        this.tradeCalService = tradeCalService;
    }

    @GetMapping("/{exchange}/{calDate}")
    public Map<String, Object> detail(@PathVariable String exchange, @PathVariable String calDate) {
        TradeCal data = tradeCalService.getByExchangeAndDate(exchange, calDate);
        return Map.of("code", 0, "data", data);
    }

    @GetMapping("/exchange/{exchange}")
    public Map<String, Object> byExchange(@PathVariable String exchange,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "31") int pageSize) {
        PageInfo<TradeCal> page = tradeCalService.getByExchange(exchange, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/range")
    public Map<String, Object> byDateRange(@RequestParam String exchange,
                                           @RequestParam String startDate,
                                           @RequestParam String endDate,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "31") int pageSize) {
        PageInfo<TradeCal> page = tradeCalService.getByDateRange(exchange, startDate, endDate, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/open-days")
    public Map<String, Object> openDays(@RequestParam String exchange,
                                        @RequestParam String startDate,
                                        @RequestParam String endDate,
                                        @RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "22") int pageSize) {
        PageInfo<TradeCal> page = tradeCalService.getOpenDays(exchange, startDate, endDate, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }

    @GetMapping("/month")
    public Map<String, Object> byMonth(@RequestParam String exchange,
                                       @RequestParam String month,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "31") int pageSize) {
        PageInfo<TradeCal> page = tradeCalService.getByMonth(exchange, month, pageNum, pageSize);
        return Map.of("code", 0, "data", page.getList(),
                "total", page.getTotal(),
                "pageNum", page.getPageNum(),
                "pageSize", page.getPageSize(),
                "pages", page.getPages());
    }
}

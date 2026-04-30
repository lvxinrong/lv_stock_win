package com.lv.stockservice.entity;

import java.math.BigDecimal;

public class StockDailyBasic {

    private String tsCode;
    private String tradeDate;
    private BigDecimal close;
    private BigDecimal turnoverRate;
    private BigDecimal turnoverRateF;
    private BigDecimal volumeRatio;
    private BigDecimal pe;
    private BigDecimal peTtm;
    private BigDecimal pb;
    private BigDecimal ps;
    private BigDecimal psTtm;
    private BigDecimal dvRatio;
    private BigDecimal dvTtm;
    private BigDecimal totalShare;
    private BigDecimal floatShare;
    private BigDecimal freeShare;
    private BigDecimal totalMv;
    private BigDecimal circMv;
    private String stockName;

    public String getTsCode() {
        return tsCode;
    }

    public void setTsCode(String tsCode) {
        this.tsCode = tsCode;
    }

    public String getTradeDate() {
        return tradeDate;
    }

    public void setTradeDate(String tradeDate) {
        this.tradeDate = tradeDate;
    }

    public BigDecimal getClose() {
        return close;
    }

    public void setClose(BigDecimal close) {
        this.close = close;
    }

    public BigDecimal getTurnoverRate() {
        return turnoverRate;
    }

    public void setTurnoverRate(BigDecimal turnoverRate) {
        this.turnoverRate = turnoverRate;
    }

    public BigDecimal getTurnoverRateF() {
        return turnoverRateF;
    }

    public void setTurnoverRateF(BigDecimal turnoverRateF) {
        this.turnoverRateF = turnoverRateF;
    }

    public BigDecimal getVolumeRatio() {
        return volumeRatio;
    }

    public void setVolumeRatio(BigDecimal volumeRatio) {
        this.volumeRatio = volumeRatio;
    }

    public BigDecimal getPe() {
        return pe;
    }

    public void setPe(BigDecimal pe) {
        this.pe = pe;
    }

    public BigDecimal getPeTtm() {
        return peTtm;
    }

    public void setPeTtm(BigDecimal peTtm) {
        this.peTtm = peTtm;
    }

    public BigDecimal getPb() {
        return pb;
    }

    public void setPb(BigDecimal pb) {
        this.pb = pb;
    }

    public BigDecimal getPs() {
        return ps;
    }

    public void setPs(BigDecimal ps) {
        this.ps = ps;
    }

    public BigDecimal getPsTtm() {
        return psTtm;
    }

    public void setPsTtm(BigDecimal psTtm) {
        this.psTtm = psTtm;
    }

    public BigDecimal getDvRatio() {
        return dvRatio;
    }

    public void setDvRatio(BigDecimal dvRatio) {
        this.dvRatio = dvRatio;
    }

    public BigDecimal getDvTtm() {
        return dvTtm;
    }

    public void setDvTtm(BigDecimal dvTtm) {
        this.dvTtm = dvTtm;
    }

    public BigDecimal getTotalShare() {
        return totalShare;
    }

    public void setTotalShare(BigDecimal totalShare) {
        this.totalShare = totalShare;
    }

    public BigDecimal getFloatShare() {
        return floatShare;
    }

    public void setFloatShare(BigDecimal floatShare) {
        this.floatShare = floatShare;
    }

    public BigDecimal getFreeShare() {
        return freeShare;
    }

    public void setFreeShare(BigDecimal freeShare) {
        this.freeShare = freeShare;
    }

    public BigDecimal getTotalMv() {
        return totalMv;
    }

    public void setTotalMv(BigDecimal totalMv) {
        this.totalMv = totalMv;
    }

    public BigDecimal getCircMv() {
        return circMv;
    }

    public void setCircMv(BigDecimal circMv) {
        this.circMv = circMv;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }
}

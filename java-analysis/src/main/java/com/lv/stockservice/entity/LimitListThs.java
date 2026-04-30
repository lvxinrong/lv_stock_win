package com.lv.stockservice.entity;

import java.math.BigDecimal;

public class LimitListThs {

    private String tradeDate;
    private String tsCode;
    private String name;
    private BigDecimal price;
    private BigDecimal pctChg;
    private BigDecimal openNum;
    private String luDesc;
    private String limitType;
    private String tag;
    private String status;
    private BigDecimal limitOrder;
    private BigDecimal limitAmount;
    private BigDecimal turnoverRate;
    private BigDecimal freeFloat;
    private BigDecimal luLimitOrder;
    private BigDecimal limitUpSucRate;
    private BigDecimal turnover;
    private String marketType;

    public String getTradeDate() {
        return tradeDate;
    }

    public void setTradeDate(String tradeDate) {
        this.tradeDate = tradeDate;
    }

    public String getTsCode() {
        return tsCode;
    }

    public void setTsCode(String tsCode) {
        this.tsCode = tsCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPctChg() {
        return pctChg;
    }

    public void setPctChg(BigDecimal pctChg) {
        this.pctChg = pctChg;
    }

    public BigDecimal getOpenNum() {
        return openNum;
    }

    public void setOpenNum(BigDecimal openNum) {
        this.openNum = openNum;
    }

    public String getLuDesc() {
        return luDesc;
    }

    public void setLuDesc(String luDesc) {
        this.luDesc = luDesc;
    }

    public String getLimitType() {
        return limitType;
    }

    public void setLimitType(String limitType) {
        this.limitType = limitType;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getLimitOrder() {
        return limitOrder;
    }

    public void setLimitOrder(BigDecimal limitOrder) {
        this.limitOrder = limitOrder;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public BigDecimal getTurnoverRate() {
        return turnoverRate;
    }

    public void setTurnoverRate(BigDecimal turnoverRate) {
        this.turnoverRate = turnoverRate;
    }

    public BigDecimal getFreeFloat() {
        return freeFloat;
    }

    public void setFreeFloat(BigDecimal freeFloat) {
        this.freeFloat = freeFloat;
    }

    public BigDecimal getLuLimitOrder() {
        return luLimitOrder;
    }

    public void setLuLimitOrder(BigDecimal luLimitOrder) {
        this.luLimitOrder = luLimitOrder;
    }

    public BigDecimal getLimitUpSucRate() {
        return limitUpSucRate;
    }

    public void setLimitUpSucRate(BigDecimal limitUpSucRate) {
        this.limitUpSucRate = limitUpSucRate;
    }

    public BigDecimal getTurnover() {
        return turnover;
    }

    public void setTurnover(BigDecimal turnover) {
        this.turnover = turnover;
    }

    public String getMarketType() {
        return marketType;
    }

    public void setMarketType(String marketType) {
        this.marketType = marketType;
    }
}

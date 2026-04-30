package com.lv.stockservice.entity;

public class StockBasic {

    private String tsCode;
    private String symbol;
    private String name;
    private String area;
    private String industry;
    private String cnspell;
    private String market;
    private String listDate;
    private String actName;
    private String actEntType;

    public String getTsCode() {
        return tsCode;
    }

    public void setTsCode(String tsCode) {
        this.tsCode = tsCode;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getCnspell() {
        return cnspell;
    }

    public void setCnspell(String cnspell) {
        this.cnspell = cnspell;
    }

    public String getMarket() {
        return market;
    }

    public void setMarket(String market) {
        this.market = market;
    }

    public String getListDate() {
        return listDate;
    }

    public void setListDate(String listDate) {
        this.listDate = listDate;
    }

    public String getActName() {
        return actName;
    }

    public void setActName(String actName) {
        this.actName = actName;
    }

    public String getActEntType() {
        return actEntType;
    }

    public void setActEntType(String actEntType) {
        this.actEntType = actEntType;
    }
}

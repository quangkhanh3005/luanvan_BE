package com.example.luanvan.dto.response;

import java.util.List;

public class DashBoardRevenueYear {
    int year;
    List<RevenueMonth> months;
    public DashBoardRevenueYear() {}
    public DashBoardRevenueYear(int year, List<RevenueMonth> months) {
        this.year = year;
        this.months = months;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public List<RevenueMonth> getMonths() {
        return months;
    }

    public void setMonths(List<RevenueMonth> months) {
        this.months = months;
    }
}

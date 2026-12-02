package com.reeldev.seat_inventory.dto;

public class InitSeatsRequest {
    private Long showtimeId;
    private int rows = 8;
    private int cols = 10;

    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }

    public int getRows() { return rows; }
    public void setRows(int rows) { this.rows = rows; }

    public int getCols() { return cols; }
    public void setCols(int cols) { this.cols = cols; }
}
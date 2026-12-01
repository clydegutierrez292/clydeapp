package com.example.lostandfound;

public class ItemModel {
    private int id;
    private String reportId;
    private String itemName;
    private String status;
    private String date;
    private String itemType; // "LOST" or "FOUND"

    public ItemModel(int id, String reportId, String itemName, String status, String date, String itemType) {
        this.id = id;
        this.reportId = reportId;
        this.itemName = itemName;
        this.status = status;
        this.date = date;
        this.itemType = itemType;
    }

    public int getId() { return id; }
    public String getReportId() { return reportId; }
    public String getItemName() { return itemName; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
    public String getItemType() { return itemType; }
}

package com.sportsequip.model;

public class InventoryItem {
    private int itemId;
    private String itemName;
    private int sportId;
    private String sportName;
    private int quantity;
    private String conditionStatus;
    private int lowStockThreshold;

    public InventoryItem(int itemId, String itemName, int sportId, String sportName,
                          int quantity, String conditionStatus, int lowStockThreshold) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.sportId = sportId;
        this.sportName = sportName;
        this.quantity = quantity;
        this.conditionStatus = conditionStatus;
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getSportId() { return sportId; }
    public String getSportName() { return sportName; }
    public int getQuantity() { return quantity; }
    public String getConditionStatus() { return conditionStatus; }
    public int getLowStockThreshold() { return lowStockThreshold; }

    public boolean isLowStock() {
        return quantity <= lowStockThreshold;
    }

    @Override
    public String toString() {
        return itemName + " (" + quantity + " available)";
    }
}

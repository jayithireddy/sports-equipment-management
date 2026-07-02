package com.sportsequip.model;

public class EquipmentRequest {
    private int requestId;
    private int studentId;
    private String studentName;
    private int itemId;
    private String itemName;
    private int quantityRequested;
    private String status;
    private String requestDate;
    private String returnDate;

    public EquipmentRequest(int requestId, int studentId, String studentName, int itemId, String itemName,
                             int quantityRequested, String status, String requestDate, String returnDate) {
        this.requestId = requestId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantityRequested = quantityRequested;
        this.status = status;
        this.requestDate = requestDate;
        this.returnDate = returnDate;
    }

    public int getRequestId() { return requestId; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getQuantityRequested() { return quantityRequested; }
    public String getStatus() { return status; }
    public String getRequestDate() { return requestDate; }
    public String getReturnDate() { return returnDate; }
}

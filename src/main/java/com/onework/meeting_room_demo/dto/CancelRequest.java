package com.onework.meeting_room_demo.dto;

public class CancelRequest {
    private String reason;
    private String remarks;

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}

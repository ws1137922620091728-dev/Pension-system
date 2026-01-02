package com.yanglao.entity;

public class Room {
    private Long id;
    private String building;
    private Integer floorNo;
    private String roomNo;
    private String roomType;
    private Integer bedCount;
    private String status;

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getBuilding() { return building; }

    public void setBuilding(String building) { this.building = building; }

    public Integer getFloorNo() { return floorNo; }

    public void setFloorNo(Integer floorNo) { this.floorNo = floorNo; }

    public String getRoomNo() { return roomNo; }

    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }

    public String getRoomType() { return roomType; }

    public void setRoomType(String roomType) { this.roomType = roomType; }

    public Integer getBedCount() { return bedCount; }

    public void setBedCount(Integer bedCount) { this.bedCount = bedCount; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}


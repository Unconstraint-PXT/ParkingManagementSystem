package com.parking.entity;

import java.sql.Timestamp;

public class ParkingRecord {

    // 进出记录基本信息
    private Integer recId;      // 记录ID
    private String plateNo;     // 车牌号码
    private String ownerName;   // 车主姓名（关联查询得到）
    private String carType;     // 车辆类型（关联查询得到）
    private Timestamp inTime;   // 进场时间
    private Timestamp outTime;  // 出场时间
    private Integer duration;   // 停车时长（分钟，由触发器计算）
    private String status;      // 停放状态（由触发器维护）

    // 无参构造方法
    public ParkingRecord() {
    }

    // 全参构造方法
    public ParkingRecord(Integer recId, String plateNo, String ownerName, String carType,
                         Timestamp inTime, Timestamp outTime,
                         Integer duration, String status) {
        this.recId = recId;
        this.plateNo = plateNo;
        this.ownerName = ownerName;
        this.carType = carType;
        this.inTime = inTime;
        this.outTime = outTime;
        this.duration = duration;
        this.status = status;
    }

    // Getter 和 Setter 方法
    public Integer getRecId() {
        return recId;
    }

    public void setRecId(Integer recId) {
        this.recId = recId;
    }

    public String getPlateNo() {
        return plateNo;
    }

    public void setPlateNo(String plateNo) {
        this.plateNo = plateNo;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }

    public Timestamp getInTime() {
        return inTime;
    }

    public void setInTime(Timestamp inTime) {
        this.inTime = inTime;
    }

    public Timestamp getOutTime() {
        return outTime;
    }

    public void setOutTime(Timestamp outTime) {
        this.outTime = outTime;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

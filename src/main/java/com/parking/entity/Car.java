package com.parking.entity;

public class Car {

    // 车辆基本信息
    private String plateNo;     // 车牌号码
    private String carType;     // 车辆类型
    private String carColor;    // 车辆颜色
    private String ownerId;     // 所属车主编号
    private String ownerName;   // 车主姓名（关联查询得到，方便表格显示）

    // 无参构造方法
    public Car() {
    }

    // 全参构造方法
    public Car(String plateNo, String carType, String carColor,
               String ownerId, String ownerName) {
        this.plateNo = plateNo;
        this.carType = carType;
        this.carColor = carColor;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
    }

    // Getter 和 Setter 方法
    public String getPlateNo() {
        return plateNo;
    }

    public void setPlateNo(String plateNo) {
        this.plateNo = plateNo;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }

    public String getCarColor() {
        return carColor;
    }

    public void setCarColor(String carColor) {
        this.carColor = carColor;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    // 方便输出车辆信息
    @Override
    public String toString() {
        return "Car{" +
                "plateNo='" + plateNo + '\'' +
                ", carType='" + carType + '\'' +
                ", carColor='" + carColor + '\'' +
                ", ownerId='" + ownerId + '\'' +
                ", ownerName='" + ownerName + '\'' +
                '}';
    }
}

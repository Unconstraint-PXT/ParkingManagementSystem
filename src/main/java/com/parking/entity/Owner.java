package com.parking.entity;

public class Owner {

    // 车主基本信息
    private String ownerId;     // 车主编号
    private String ownerName;   // 车主姓名
    private String phone;       // 联系电话
    private String address;     // 联系地址

    // 无参构造方法
    public Owner() {
    }

    // 全参构造方法
    public Owner(String ownerId, String ownerName, String phone, String address) {
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.phone = phone;
        this.address = address;
    }

    // Getter 和 Setter 方法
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // 下拉框显示：O001 - 张三
    @Override
    public String toString() {
        return ownerId + " - " + ownerName;
    }
}

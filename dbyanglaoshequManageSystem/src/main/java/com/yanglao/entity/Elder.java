package com.yanglao.entity;

import java.util.Date;

public class Elder {

    @Override
    public String toString() {
        return (name == null || name.trim().isEmpty())
                ? ("老人ID:" + id)
                : (name + " (ID:" + id + ")");
    }

    private Long id;
    private String name;
    private String gender;
    private Date birthday;
    private String idCard;
    private String phone;
    private String emergencyContact;
    private String emergencyPhone;
    private Date checkInDate;
    private String status;
    private Long caregiverId;
    private Long bedId;
    private String note;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }

    public void setGender(String gender) { this.gender = gender; }

    public Date getBirthday() { return birthday; }

    public void setBirthday(Date birthday) { this.birthday = birthday; }

    public String getIdCard() { return idCard; }

    public void setIdCard(String idCard) { this.idCard = idCard; }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }

    public String getEmergencyContact() { return emergencyContact; }

    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getEmergencyPhone() { return emergencyPhone; }

    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }

    public Date getCheckInDate() { return checkInDate; }

    public void setCheckInDate(Date checkInDate) { this.checkInDate = checkInDate; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public Long getCaregiverId() { return caregiverId; }

    public void setCaregiverId(Long caregiverId) { this.caregiverId = caregiverId; }

    public Long getBedId() { return bedId; }

    public void setBedId(Long bedId) { this.bedId = bedId; }

    public String getNote() { return note; }

    public void setNote(String note) { this.note = note; }

    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}


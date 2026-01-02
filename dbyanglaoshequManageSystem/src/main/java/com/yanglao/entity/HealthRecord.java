package com.yanglao.entity;

import java.util.Date;

public class HealthRecord {
    private Long id;
    private Long elderId;
    private Long caregiverId;
    private Date recordDate;
    private String bloodPressure;
    private Integer heartRate;
    private Double temperature;
    private Double bloodSugar;
    private String remark;

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Long getElderId() { return elderId; }

    public void setElderId(Long elderId) { this.elderId = elderId; }

    public Long getCaregiverId() { return caregiverId; }

    public void setCaregiverId(Long caregiverId) { this.caregiverId = caregiverId; }

    public Date getRecordDate() { return recordDate; }

    public void setRecordDate(Date recordDate) { this.recordDate = recordDate; }

    public String getBloodPressure() { return bloodPressure; }

    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }

    public Integer getHeartRate() { return heartRate; }

    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public Double getTemperature() { return temperature; }

    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Double getBloodSugar() { return bloodSugar; }

    public void setBloodSugar(Double bloodSugar) { this.bloodSugar = bloodSugar; }

    public String getRemark() { return remark; }

    public void setRemark(String remark) { this.remark = remark; }
}


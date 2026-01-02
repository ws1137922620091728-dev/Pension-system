package com.yanglao.entity;

import java.util.Date;

public class NursingRecord {
    private Long id;
    private Long elderId;
    private Long caregiverId;
    private Date recordTime;
    private String content;
    private String remark;

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Long getElderId() { return elderId; }

    public void setElderId(Long elderId) { this.elderId = elderId; }

    public Long getCaregiverId() { return caregiverId; }

    public void setCaregiverId(Long caregiverId) { this.caregiverId = caregiverId; }

    public Date getRecordTime() { return recordTime; }

    public void setRecordTime(Date recordTime) { this.recordTime = recordTime; }

    public String getContent() { return content; }

    public void setContent(String content) { this.content = content; }

    public String getRemark() { return remark; }

    public void setRemark(String remark) { this.remark = remark; }
}


package com.lms.backend.entity;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseModuleEntity {

    @DocumentId
    private String id;

    // Xóa sạch @PropertyName ở đây
    private String courseId;

    // Xóa sạch @PropertyName ở đây
    private String moduleId;

    private Boolean deleted;

    @PropertyName("created_by")
    private String createdBy;

    @PropertyName("updated_by")
    private String updatedBy;

    // --- Ẩn Getter/Setter tự động của Lombok cho thời gian ---
    @Getter(lombok.AccessLevel.NONE)
    @Setter(lombok.AccessLevel.NONE)
    private LocalDateTime createDate;

    @Getter(lombok.AccessLevel.NONE)
    @Setter(lombok.AccessLevel.NONE)
    private LocalDateTime updateDate;

    // =========================================================================
    // HÀM CHO SPRING BOOT (ẨN VỚI FIRESTORE)
    // =========================================================================
    @Exclude
    public LocalDateTime getCreateDate() { return this.createDate; }
    @Exclude
    public void setCreateDate(LocalDateTime createDate) { this.createDate = createDate; }
    @Exclude
    public LocalDateTime getUpdateDate() { return this.updateDate; }
    @Exclude
    public void setUpdateDate(LocalDateTime updateDate) { this.updateDate = updateDate; }

    // =========================================================================
    // HÀM CHO FIRESTORE (LƯU DƯỚI DẠNG TIMESTAMP VỚI TÊN CREATE_DATE)
    // =========================================================================
    @PropertyName("create_date")
    public Timestamp getCreateDateAsTimestamp() {
        if (this.createDate == null) return null;
        Date date = Date.from(this.createDate.atZone(ZoneId.systemDefault()).toInstant());
        return Timestamp.of(date);
    }

    @PropertyName("create_date")
    public void setCreateDateAsTimestamp(Timestamp timestamp) {
        if (timestamp != null) {
            this.createDate = timestamp.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        } else {
            this.createDate = null;
        }
    }

    @PropertyName("update_date")
    public Timestamp getUpdateDateAsTimestamp() {
        if (this.updateDate == null) return null;
        Date date = Date.from(this.updateDate.atZone(ZoneId.systemDefault()).toInstant());
        return Timestamp.of(date);
    }

    @PropertyName("update_date")
    public void setUpdateDateAsTimestamp(Timestamp timestamp) {
        if (timestamp != null) {
            this.updateDate = timestamp.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        } else {
            this.updateDate = null;
        }
    }

}
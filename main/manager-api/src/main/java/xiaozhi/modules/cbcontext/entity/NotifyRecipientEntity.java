package xiaozhi.modules.cbcontext.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * M2: Notification recipient configuration (placeholder for M3).
 * Stores only hashed contacts — never raw phone/email.
 */
@Data
@Accessors(chain = true)
@TableName("cb_notify_recipient")
@Schema(description = "Notification recipient config")
public class NotifyRecipientEntity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key")
    private Long id;

    @Schema(description = "External case ID")
    @TableField("case_id")
    private String caseId;

    @Schema(description = "Recipient type: guardian|caregiver|social_worker")
    @TableField("recipient_type")
    private String recipientType;

    @Schema(description = "Channel: sms|whatsapp|email|push")
    @TableField("channel")
    private String channel;

    @Schema(description = "SHA256(contact) — never raw phone/email")
    @TableField("contact_hash")
    private String contactHash;

    @Schema(description = "Consent status: pending|active|revoked")
    @TableField("consent_status")
    private String consentStatus;

    @Schema(description = "Quiet hours start (HKT)")
    @TableField("quiet_hours_start")
    private String quietHoursStart;

    @Schema(description = "Quiet hours end (HKT)")
    @TableField("quiet_hours_end")
    private String quietHoursEnd;

    @Schema(description = "Max notifications per day")
    @TableField("rate_limit_per_day")
    private Integer rateLimitPerDay;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "Soft delete flag")
    @TableField("is_deleted")
    private Integer isDeleted;
}
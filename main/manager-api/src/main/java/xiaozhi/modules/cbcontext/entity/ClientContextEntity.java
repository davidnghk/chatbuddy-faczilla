package xiaozhi.modules.cbcontext.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * M2: Versioned client context JSON.
 * Contains fields with sensitivity markers (public/clinical/restricted).
 */
@Data
@Accessors(chain = true)
@TableName("cb_client_context")
@Schema(description = "Versioned client context")
public class ClientContextEntity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key")
    private Long id;

    @Schema(description = "External case ID")
    @TableField("case_id")
    private String caseId;

    @Schema(description = "Version number (incremented on update)")
    @TableField("version")
    private Integer version;

    @Schema(description = "Client context data JSON")
    @TableField("data")
    private String data;

    @Schema(description = "Consent status: pending|active|expired|revoked")
    @TableField("consent_status")
    private String consentStatus;

    @Schema(description = "When consent was given")
    @TableField("consent_given_at")
    private LocalDateTime consentGivenAt;

    @Schema(description = "When consent expires")
    @TableField("consent_expires_at")
    private LocalDateTime consentExpiresAt;

    @Schema(description = "When consent was revoked")
    @TableField("consent_revoked_at")
    private LocalDateTime consentRevokedAt;

    @Schema(description = "Last sync from GuidePro")
    @TableField("last_synced_at")
    private LocalDateTime lastSyncedAt;

    @TableField("created_by")
    private String createdBy;

    @TableField(value = "create_time", fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "Soft delete flag")
    @TableField("is_deleted")
    private Integer isDeleted;
}
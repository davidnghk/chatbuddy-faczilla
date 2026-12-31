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
 * M2: Context projection audit log.
 * Stores only hashed IDs — never raw agent_id or case_id.
 */
@Data
@Accessors(chain = true)
@TableName("cb_context_access")
@Schema(description = "Context projection audit log")
public class ContextAccessEntity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key")
    private Long id;

    @Schema(description = "SHA256(agent_id) — never raw agent_id")
    @TableField("agent_id_hash")
    private String agentIdHash;

    @Schema(description = "SHA256(case_id) — never raw case_id")
    @TableField("case_id_hash")
    private String caseIdHash;

    @Schema(description = "Version of context projected")
    @TableField("context_version")
    private Integer contextVersion;

    @Schema(description = "Tokens in projection (<=400)")
    @TableField("projection_token_count")
    private Integer projectionTokenCount;

    @Schema(description = "Consent status at time of projection")
    @TableField("consent_status")
    private String consentStatus;

    @Schema(description = "Result: success|skipped_no_consent|skipped_expired|error")
    @TableField("result")
    private String result;

    @Schema(description = "Error code if result=error")
    @TableField("error_code")
    private String errorCode;

    @Schema(description = "Projection latency in milliseconds")
    @TableField("latency_ms")
    private Integer latencyMs;

    @Schema(description = "Session ID for tracing")
    @TableField("session_id")
    private String sessionId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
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
 * M2: Agent-Case binding (1:1 per agent).
 * Each agent = one social worker case.
 */
@Data
@Accessors(chain = true)
@TableName("cb_agent_case")
@Schema(description = "Agent-Case binding")
public class AgentCaseEntity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key")
    private Long id;

    @Schema(description = "Agent ID (FK to ai_agent.id)")
    @TableField("agent_id")
    private String agentId;

    @Schema(description = "External case ID from GuidePro")
    @TableField("case_id")
    private String caseId;

    @Schema(description = "FK to cb_client_context.id")
    @TableField("client_context_id")
    private Long clientContextId;

    @Schema(description = "Status: active|inactive|suspended")
    @TableField("status")
    private String status;

    @Schema(description = "User who bound this case")
    @TableField("bound_by")
    private String boundBy;

    @Schema(description = "When the case was bound")
    @TableField("bound_time")
    private LocalDateTime boundTime;

    @Schema(description = "Reason for unbinding")
    @TableField("unbind_reason")
    private String unbindReason;

    @TableField(value = "create_time", fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "Soft delete flag")
    @TableField("is_deleted")
    private Integer isDeleted;
}
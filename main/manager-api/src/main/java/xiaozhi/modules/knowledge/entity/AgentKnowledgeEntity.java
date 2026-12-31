package xiaozhi.modules.knowledge.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Agent/template knowledge binding entity.
 * Binds RAG datasets or wiki spaces/pages to agents or templates.
 */
@Data
@TableName("cb_agent_knowledge")
@Schema(description = "Agent/template knowledge binding")
public class AgentKnowledgeEntity {

    @TableId(type = IdType.ASSIGN_UUID)
    @Schema(description = "Binding ID")
    private String id;

    @Schema(description = "Agent ID (NULL if template binding)")
    private String agentId;

    @Schema(description = "Template ID (NULL if agent-specific)")
    private String templateId;

    @Schema(description = "Knowledge source type: rag_dataset/wiki_space/wiki_page")
    private String sourceType;

    @Schema(description = "Source ID (dataset_id, space_id, or page_id)")
    private String sourceId;

    @Schema(description = "Top-k retrieval count (max 4)")
    private Integer topK;

    @Schema(description = "Minimum relevance score")
    private BigDecimal minScore;

    @Schema(description = "Always inject (pinned): 0=no, 1=yes")
    private Integer alwaysInject;

    @Schema(description = "Priority for ordering (higher = first)")
    private Integer priority;

    @Schema(description = "Enabled: 0=no, 1=yes")
    private Integer enabled;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "Created timestamp")
    private Date createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "Updated timestamp")
    private Date updatedAt;
}
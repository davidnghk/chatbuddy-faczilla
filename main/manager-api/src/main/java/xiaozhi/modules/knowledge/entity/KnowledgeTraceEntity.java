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
 * Knowledge retrieval and injection trace entity for auditing.
 */
@Data
@TableName("cb_knowledge_trace")
@Schema(description = "Knowledge retrieval trace")
public class KnowledgeTraceEntity {

    @TableId(type = IdType.ASSIGN_UUID)
    @Schema(description = "Trace ID")
    private String id;

    @Schema(description = "Session ID")
    private String sessionId;

    @Schema(description = "Agent ID")
    private String agentId;

    @Schema(description = "Turn number")
    private Integer turnNo;

    @Schema(description = "Retrieval query")
    private String query;

    @Schema(description = "Retrieval strategy: rag/wiki/disabled")
    private String strategy;

    @Schema(description = "Result IDs (JSON)")
    private String resultIds;

    @Schema(description = "Top result score")
    private BigDecimal topScore;

    @Schema(description = "Total tokens injected")
    private Integer injectedTokens;

    @Schema(description = "Fallback triggered: 0=no, 1=yes")
    private Integer fallback;

    @Schema(description = "Retrieval latency in milliseconds")
    private Integer latencyMs;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "Created timestamp")
    private Date createdAt;
}
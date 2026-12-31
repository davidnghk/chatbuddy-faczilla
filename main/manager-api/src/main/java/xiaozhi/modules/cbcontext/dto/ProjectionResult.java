package xiaozhi.modules.cbcontext.dto;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * M2: Projection result DTO returned to xiaozhi-server.
 * Contains only allowlisted, non-restricted fields.
 */
@Data
@Accessors(chain = true)
@Schema(description = "Context projection result")
public class ProjectionResult {

    @Schema(description = "Whether projection was successful")
    private boolean success;

    @Schema(description = "Error message if not successful")
    private String error;

    @Schema(description = "Context version projected")
    private Integer version;

    @Schema(description = "Projected context data (JSON string)")
    private String projectedData;

    @Schema(description = "Token count of projection (<=400)")
    private Integer tokenCount;

    @Schema(description = "Consent status")
    private String consentStatus;

    /**
     * Field metadata for UI display.
     */
    @Data
    @Accessors(chain = true)
    public static class FieldMeta {
        @Schema(description = "Field path (dot notation)")
        private String path;

        @Schema(description = "Sensitivity level: public|clinical|restricted")
        private String sensitivity;

        @Schema(description = "Display label (Chinese)")
        private String labelZh;

        @Schema(description = "Display label (English)")
        private String labelEn;

        @Schema(description = "Whether this field is included in projection")
        private boolean projected;
    }

    /**
     * Audit log entry for access tracking.
     */
    @Data
    @Accessors(chain = true)
    public static class AuditEntry {
        @Schema(description = "SHA256(agent_id)")
        private String agentIdHash;

        @Schema(description = "SHA256(case_id)")
        private String caseIdHash;

        @Schema(description = "Context version")
        private Integer version;

        @Schema(description = "Token count")
        private Integer tokenCount;

        @Schema(description = "Consent status")
        private String consentStatus;

        @Schema(description = "Result: success|skipped|error")
        private String result;

        @Schema(description = "Timestamp")
        private LocalDateTime timestamp;
    }
}
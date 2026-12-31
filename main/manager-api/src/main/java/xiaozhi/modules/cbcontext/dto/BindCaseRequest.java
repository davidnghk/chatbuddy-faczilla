package xiaozhi.modules.cbcontext.dto;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * M2: Request DTO for binding an agent to a case.
 */
@Data
@Accessors(chain = true)
@Schema(description = "Agent-Case binding request")
public class BindCaseRequest {

    @Schema(description = "Agent ID to bind")
    private String agentId;

    @Schema(description = "External case ID from GuidePro")
    private String caseId;

    @Schema(description = "User performing the binding")
    private String boundBy;
}
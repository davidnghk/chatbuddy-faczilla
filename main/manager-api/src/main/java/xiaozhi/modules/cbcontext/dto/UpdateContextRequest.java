package xiaozhi.modules.cbcontext.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * M2: Request DTO for updating client context.
 */
@Data
@Accessors(chain = true)
@Schema(description = "Update client context request")
public class UpdateContextRequest {

    @Schema(description = "Case ID")
    private String caseId;

    @Schema(description = "Context data JSON")
    private String data;

    @Schema(description = "Consent status: pending|active|revoked")
    private String consentStatus;

    @Schema(description = "When consent expires")
    private LocalDateTime consentExpiresAt;

    @Schema(description = "User performing the update")
    private String updatedBy;
}
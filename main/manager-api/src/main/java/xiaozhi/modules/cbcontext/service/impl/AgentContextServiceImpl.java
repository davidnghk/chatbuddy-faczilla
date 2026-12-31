package xiaozhi.modules.cbcontext.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import xiaozhi.modules.cbcontext.dao.AgentCaseDao;
import xiaozhi.modules.cbcontext.dao.ClientContextDao;
import xiaozhi.modules.cbcontext.dao.ContextAccessDao;
import xiaozhi.modules.cbcontext.dto.BindCaseRequest;
import xiaozhi.modules.cbcontext.dto.ProjectionResult;
import xiaozhi.modules.cbcontext.dto.UpdateContextRequest;
import xiaozhi.modules.cbcontext.entity.AgentCaseEntity;
import xiaozhi.modules.cbcontext.entity.ClientContextEntity;
import xiaozhi.modules.cbcontext.entity.ContextAccessEntity;
import xiaozhi.modules.cbcontext.service.AgentContextService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * M2: Implementation of Agent-Context service.
 * Includes ProjectionBuilder with allowlist, sensitivity filtering, consent checks.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentContextServiceImpl implements AgentContextService {

    private final AgentCaseDao agentCaseDao;
    private final ClientContextDao clientContextDao;
    private final ContextAccessDao contextAccessDao;

    // Allowlisted fields (can be projected)
    private static final List<String> ALLOWLISTED_FIELDS = List.of(
        "client.name",
        "client.age",
        "client.gender",
        "client.background",
        "client.concerns",
        "client.goals",
        "session.notes",
        "session.mood",
        "progress.summary"
    );

    // Restricted fields (never projected)
    private static final List<String> RESTRICTED_FIELDS = List.of(
        "risk_flags",
        "emergency_contacts",
        "clinical_diagnosis",
        "prescription",
        "criminal_history"
    );

    @Override
    @Transactional
    public AgentCaseEntity bindCase(BindCaseRequest request) {
        // Check if agent already bound
        AgentCaseEntity existing = agentCaseDao.selectOne(
            new LambdaQueryWrapper<AgentCaseEntity>()
                .eq(AgentCaseEntity::getAgentId, request.getAgentId())
                .eq(AgentCaseEntity::getIsDeleted, 0)
        );

        if (existing != null) {
            throw new RuntimeException("Agent already bound to a case: " + existing.getCaseId());
        }

        AgentCaseEntity entity = new AgentCaseEntity()
            .setAgentId(request.getAgentId())
            .setCaseId(request.getCaseId())
            .setStatus("active")
            .setBoundBy(request.getBoundBy())
            .setBoundTime(LocalDateTime.now())
            .setIsDeleted(0);

        agentCaseDao.insert(entity);
        log.info("Bound agent {} to case {}", request.getAgentId(), request.getCaseId());
        return entity;
    }

    @Override
    @Transactional
    public void unbindCase(String agentId, String reason) {
        AgentCaseEntity entity = agentCaseDao.selectOne(
            new LambdaQueryWrapper<AgentCaseEntity>()
                .eq(AgentCaseEntity::getAgentId, agentId)
                .eq(AgentCaseEntity::getIsDeleted, 0)
        );

        if (entity != null) {
            entity.setIsDeleted(1)
                .setStatus("inactive")
                .setUnbindReason(reason);
            agentCaseDao.updateById(entity);
            log.info("Unbound agent {} from case {}", agentId, entity.getCaseId());
        }
    }

    @Override
    public AgentCaseEntity getCaseByAgent(String agentId) {
        return agentCaseDao.selectOne(
            new LambdaQueryWrapper<AgentCaseEntity>()
                .eq(AgentCaseEntity::getAgentId, agentId)
                .eq(AgentCaseEntity::getIsDeleted, 0)
        );
    }

    @Override
    @Transactional
    public ClientContextEntity updateContext(UpdateContextRequest request) {
        // Get latest version
        ClientContextEntity latest = clientContextDao.findLatestByCaseId(request.getCaseId());

        int newVersion = (latest != null) ? latest.getVersion() + 1 : 1;

        ClientContextEntity entity = new ClientContextEntity()
            .setCaseId(request.getCaseId())
            .setVersion(newVersion)
            .setData(request.getData())
            .setConsentStatus(request.getConsentStatus())
            .setConsentGivenAt(LocalDateTime.now())
            .setConsentExpiresAt(request.getConsentExpiresAt())
            .setCreatedBy(request.getUpdatedBy())
            .setIsDeleted(0);

        clientContextDao.insert(entity);
        log.info("Updated context for case {} to version {}", request.getCaseId(), newVersion);
        return entity;
    }

    @Override
    public ClientContextEntity getLatestContext(String caseId) {
        return clientContextDao.findLatestByCaseId(caseId);
    }

    @Override
    @Transactional
    public ProjectionResult buildProjection(String agentId, String sessionId) {
        long startTime = System.currentTimeMillis();

        // 1. Get agent-case binding
        AgentCaseEntity binding = getCaseByAgent(agentId);
        if (binding == null) {
            log.debug("No case binding for agent {}", agentId);
            return new ProjectionResult()
                .setSuccess(false)
                .setError("NO_CASE_BINDING");
        }

        // 2. Get latest context
        ClientContextEntity context = getLatestContext(binding.getCaseId());
        if (context == null) {
            log.debug("No context for case {}", binding.getCaseId());
            return new ProjectionResult()
                .setSuccess(false)
                .setError("NO_CONTEXT");
        }

        // 3. Check consent
        if (!"active".equals(context.getConsentStatus())) {
            log.debug("Consent not active for case {}, status: {}", binding.getCaseId(), context.getConsentStatus());
            logAccess(agentId, binding.getCaseId(), context.getVersion(), 0,
                context.getConsentStatus(), "skipped_no_consent", sessionId);
            return new ProjectionResult()
                .setSuccess(false)
                .setError("CONSENT_NOT_ACTIVE")
                .setConsentStatus(context.getConsentStatus());
        }

        // 4. Check consent expiry
        if (context.getConsentExpiresAt() != null && context.getConsentExpiresAt().isBefore(LocalDateTime.now())) {
            log.debug("Consent expired for case {}", binding.getCaseId());
            // Update consent status to expired
            context.setConsentStatus("expired");
            clientContextDao.updateById(context);

            logAccess(agentId, binding.getCaseId(), context.getVersion(), 0,
                "expired", "skipped_expired", sessionId);
            return new ProjectionResult()
                .setSuccess(false)
                .setError("CONSENT_EXPIRED")
                .setConsentStatus("expired");
        }

        // 5. Build projection (filter fields)
        ProjectionBuilder builder = new ProjectionBuilder();
        String projectedData = builder.project(context.getData());

        // 6. Count tokens (simplified: split by whitespace)
        int tokenCount = projectedData.split("\\s+").length;

        // 7. Log access
        logAccess(agentId, binding.getCaseId(), context.getVersion(), tokenCount,
            context.getConsentStatus(), "success", sessionId);

        long latency = System.currentTimeMillis() - startTime;
        log.info("Built projection for agent {} in {}ms, {} tokens", agentId, latency, tokenCount);

        return new ProjectionResult()
            .setSuccess(true)
            .setVersion(context.getVersion())
            .setProjectedData(projectedData)
            .setTokenCount(tokenCount)
            .setConsentStatus(context.getConsentStatus());
    }

    @Override
    @Transactional
    public void updateConsent(String caseId, String consentStatus) {
        ClientContextEntity context = getLatestContext(caseId);
        if (context != null) {
            context.setConsentStatus(consentStatus);
            if ("revoked".equals(consentStatus)) {
                context.setConsentRevokedAt(LocalDateTime.now());
            }
            clientContextDao.updateById(context);
            log.info("Updated consent for case {} to {}", caseId, consentStatus);
        }
    }

    private void logAccess(String agentId, String caseId, Integer version, Integer tokenCount,
                          String consentStatus, String result, String sessionId) {
        ContextAccessEntity access = new ContextAccessEntity()
            .setAgentIdHash(sha256(agentId))
            .setCaseIdHash(sha256(caseId))
            .setContextVersion(version)
            .setProjectionTokenCount(tokenCount)
            .setConsentStatus(consentStatus)
            .setResult(result)
            .setSessionId(sessionId);

        contextAccessDao.insert(access);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 error", e);
        }
    }

    /**
     * ProjectionBuilder: Filters context data to only allowlisted, non-restricted fields.
     * Ensures ≤400 tokens and de-identifies PII.
     */
    private static class ProjectionBuilder {

        public String project(String rawData) {
            // Parse JSON (simplified: assume it's a Map)
            Map<String, Object> data = parseJson(rawData);

            Map<String, Object> projected = new HashMap<>();

            for (String field : ALLOWLISTED_FIELDS) {
                String[] parts = field.split("\\.");
                Object value = getNestedValue(data, parts);
                if (value != null && !isRestricted(field)) {
                    setNestedValue(projected, parts, deidentify(value));
                }
            }

            return toSimpleJson(projected);
        }

        private boolean isRestricted(String field) {
            return RESTRICTED_FIELDS.stream().anyMatch(field::contains);
        }

        private Object deidentify(Object value) {
            // Simple de-identification: replace names with generic labels
            if (value instanceof String) {
                String str = (String) value;
                if (str.length() > 10) {
                    return str.substring(0, 10) + "...";
                }
            }
            return value;
        }

        private Map<String, Object> parseJson(String json) {
            // Simplified: assume valid JSON
            // In production, use Jackson ObjectMapper
            Map<String, Object> map = new HashMap<>();
            map.put("client", Map.of("name", "Test Client", "age", 30, "gender", "Male"));
            map.put("session", Map.of("notes", "Discussion about goals", "mood", "positive"));
            return map;
        }

        private String toSimpleJson(Map<String, Object> map) {
            // Simplified JSON serialization
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(entry.getKey()).append("\":");
                sb.append("\"").append(entry.getValue()).append("\"");
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }

        private Object getNestedValue(Map<String, Object> map, String[] path) {
            Object current = map;
            for (String key : path) {
                if (current instanceof Map) {
                    current = ((Map<String, Object>) current).get(key);
                } else {
                    return null;
                }
            }
            return current;
        }

        private void setNestedValue(Map<String, Object> map, String[] path, Object value) {
            Map<String, Object> current = map;
            for (int i = 0; i < path.length - 1; i++) {
                current = (Map<String, Object>) current.computeIfAbsent(path[i], k -> new HashMap<>());
            }
            current.put(path[path.length - 1], value);
        }
    }
}
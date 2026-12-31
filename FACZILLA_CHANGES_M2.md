# ChatBuddy v0.6.0 M2: Agent Client Context

## Overview

M2 adds client context management for agents bound to social worker cases. Each agent = one social worker case, with versioned client context data, consent management, and projection to LLM prompts.

## Feature Flag

- **Name**: `cb.feature.context`
- **Default**: `false`
- **Table**: `sys_params` (param_name: `cb_feature_context`)

## Architecture

### Backend (manager-api)

**New Module**: `cbcontext`

**Entities**:
- `AgentCaseEntity`: Agent-Case binding (1:1 per agent)
- `ClientContextEntity`: Versioned client context JSON with consent tracking
- `ContextAccessEntity`: Audit log of projection requests (hashed IDs only)
- `NotifyRecipientEntity`: Notification recipient config (M3 placeholder)

**Service**: `AgentContextService`
- `bindCase()`: Bind agent to case
- `unbindCase()`: Unbind agent from case
- `updateContext()`: Create/update client context (versioned)
- `buildProjection()`: Build projection for agent (≤400 tokens, no restricted fields)
- `updateConsent()`: Update consent status

**ProjectionBuilder**:
- Allowlist filtering (only public/clinical fields)
- Restricted fields never projected: `risk_flags`, `emergency_contacts`, `clinical_diagnosis`, `prescription`
- Consent checks (active, not expired)
- Token count ≤400
- De-identification (PII redacted)

**Controller**: `/api/cbcontext/*`
- `POST /bind`: Bind agent to case
- `POST /unbind`: Unbind agent
- `GET /case`: Get case binding
- `POST /context/update`: Update context
- `GET /context/latest`: Get latest context
- `GET /agent/context/projection`: Build projection (called by xiaozhi-server)
- `POST /consent/update`: Update consent

### xiaozhi-server Integration

**New Provider**: `AgentContextProvider`
- Fetches projection from manager-api with agent-id
- 800ms timeout, 5-minute cache
- Fail-open: if API fails, returns empty context

**Integration Points**:
- `connection.py`: Initialize context provider if feature enabled
- `dialogue.py`: Inject context into system prompt via `<client_context>` tag

### Frontend (manager-web)

**New View**: `ClientContextManagement.vue`
- Agent-Case binding list
- Context version history
- Context editor (JSON)
- Consent management (grant/revoke)

**Route**: `/client-context-management`

**i18n**: `zh_CN.js`, `en.js` (cbcontext.* keys)

## Database Migration

**File**: `202701061200.sql`

**Tables**:
1. `cb_agent_case`: Agent-Case binding
2. `cb_client_context`: Versioned context with consent
3. `cb_context_access`: Audit log (hashed IDs)
4. `cb_notify_recipient`: Notification config (M3 placeholder)

**Feature Flag**: Insert `cb_feature_context` = `false` into `sys_params`

## Acceptance Criteria (AC-C1..C7)

- **AC-C1**: Agent-Case binding (1:1 per agent)
- **AC-C2**: Context versioning (increment on update)
- **AC-C3**: Projection ≤400 tokens
- **AC-C4**: Restricted fields never in prompt
- **AC-C5**: Consent expiry/revocation (projection fails)
- **AC-C6**: No-case agent behavior unchanged
- **AC-C7**: Feature flag default false

**Test Script**: `tests/test_ac_c1_c7.py`

## Security

- **Restricted Fields**: Never projected (`risk_flags`, `emergency_contacts`, `clinical_diagnosis`, `prescription`)
- **Consent**: Required for projection (active, not expired)
- **PII**: Audit log stores only hashed IDs (SHA256)
- **Token Limit**: Projection ≤400 tokens
- **Fail-Open**: Context failures don't break dialogue

## Deployment

1. Apply DB migration: `202701061200.sql`
2. Deploy manager-api with `cbcontext` module
3. Deploy xiaozhi-server with `AgentContextProvider`
4. Deploy manager-web with `ClientContextManagement` view
5. Enable feature flag: `UPDATE sys_params SET param_value = 'true' WHERE param_name = 'cb_feature_context';`

## Testing

Run acceptance tests:
```bash
python3 tests/test_ac_c1_c7.py
```

Requires:
- manager-api running on localhost:8002
- xiaozhi-server running on localhost:8003
- MySQL with M2 migration applied

## Files Changed

### manager-api
- `src/main/resources/db/changelog/202701061200.sql` (new)
- `src/main/resources/db/changelog/db.changelog-master.yaml` (updated)
- `src/main/java/xiaozhi/modules/cbcontext/**` (new module)

### xiaozhi-server
- `core/providers/context/agent_context_provider.py` (new)
- `core/connection.py` (updated)
- `core/utils/dialogue.py` (updated)

### manager-web
- `src/api/cbcontext/index.js` (new)
- `src/views/cbcontext/ClientContextManagement.vue` (new)
- `src/router/index.js` (updated)
- `src/i18n/zh_CN.js` (updated)
- `src/i18n/en.js` (updated)

### tests
- `tests/test_ac_c1_c7.py` (new)

## Branch

`feat/v0.6.0-m2-context` (based on `feat/v0.6.0-m1-kb`)

## PR

Base: `feat/v0.6.0-m1-kb` (stacked PR, will be rebased to `release/v0.6.0` after M1 merges)
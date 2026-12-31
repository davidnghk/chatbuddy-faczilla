/**
 * M2: Agent Client Context API
 */
import request from '@/utils/request'

// Bind agent to case
export function bindCase(data) {
  return request({
    url: '/api/cbcontext/bind',
    method: 'post',
    data
  })
}

// Unbind agent from case
export function unbindCase(agentId, reason) {
  return request({
    url: '/api/cbcontext/unbind',
    method: 'post',
    params: { agentId, reason }
  })
}

// Get case binding for agent
export function getCase(agentId) {
  return request({
    url: '/api/cbcontext/case',
    method: 'get',
    params: { agentId }
  })
}

// Update client context
export function updateContext(data) {
  return request({
    url: '/api/cbcontext/context/update',
    method: 'post',
    data
  })
}

// Get latest context for case
export function getLatestContext(caseId) {
  return request({
    url: '/api/cbcontext/context/latest',
    method: 'get',
    params: { caseId }
  })
}

// Update consent status
export function updateConsent(caseId, consentStatus) {
  return request({
    url: '/api/cbcontext/consent/update',
    method: 'post',
    params: { caseId, consentStatus }
  })
}

// Get projection for agent (for debugging/testing)
export function getProjection(agentId, sessionId) {
  return request({
    url: '/api/cbcontext/agent/context/projection',
    method: 'get',
    params: { agentId, sessionId }
  })
}
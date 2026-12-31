import { getServiceUrl } from '../api';
import RequestService from '../httpRequest';

/**
 * 获取认证token
 */
function getAuthToken() {
  return localStorage.getItem('token') || '';
}

/**
 * 通用API请求包装器
 */
function makeApiRequest(config) {
  const token = getAuthToken();
  const { url, method, data, headers, callback, errorCallback, errorMessage, retryFunction } = config;

  const requestBuilder = RequestService.sendRequest()
    .url(url)
    .method(method)
    .header({
      'Authorization': `Bearer ${token}`,
      ...headers
    });

  if (data) {
    requestBuilder.data(data);
  }

  requestBuilder
    .success((res) => {
      RequestService.clearRequestTime();
      callback(res);
    })
    .fail((err) => {
      console.error(errorMessage || '操作失败', err);
      if (errorCallback) {
        errorCallback(err);
      }
    })
    .networkFail(() => {
      if (retryFunction) {
        RequestService.reAjaxFun(() => {
          retryFunction();
        });
      }
    }).send();
}

/**
 * Wiki 知识库管理 API (M1 Agent Knowledge Base)
 */
export default {
  // ==================== Wiki Space ====================

  /**
   * 获取 Wiki 空间列表
   */
  getWikiSpaceList(params, callback, errorCallback) {
    const queryParams = new URLSearchParams({
      page: params.page || 1,
      page_size: params.page_size || 20,
      name: params.name || ''
    }).toString();

    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-space/list?${queryParams}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取 Wiki 空间列表失败',
      retryFunction: () => this.getWikiSpaceList(params, callback, errorCallback)
    });
  },

  /**
   * 创建 Wiki 空间
   */
  createWikiSpace(data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-space`,
      method: 'POST',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '创建 Wiki 空间失败',
      retryFunction: () => this.createWikiSpace(data, callback, errorCallback)
    });
  },

  /**
   * 更新 Wiki 空间
   */
  updateWikiSpace(id, data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-space/${id}`,
      method: 'PUT',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '更新 Wiki 空间失败',
      retryFunction: () => this.updateWikiSpace(id, data, callback, errorCallback)
    });
  },

  /**
   * 删除 Wiki 空间
   */
  deleteWikiSpace(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-space/${id}`,
      method: 'DELETE',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '删除 Wiki 空间失败',
      retryFunction: () => this.deleteWikiSpace(id, callback, errorCallback)
    });
  },

  // ==================== Wiki Page ====================

  /**
   * 获取 Wiki 页面列表
   */
  getWikiPageList(params, callback, errorCallback) {
    const queryParams = new URLSearchParams({
      page: params.page || 1,
      page_size: params.page_size || 20,
      spaceId: params.spaceId || '',
      status: params.status || ''
    }).toString();

    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/list?${queryParams}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取 Wiki 页面列表失败',
      retryFunction: () => this.getWikiPageList(params, callback, errorCallback)
    });
  },

  /**
   * 获取 Wiki 页面详情
   */
  getWikiPage(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取 Wiki 页面详情失败',
      retryFunction: () => this.getWikiPage(id, callback, errorCallback)
    });
  },

  /**
   * 创建 Wiki 页面
   */
  createWikiPage(data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page`,
      method: 'POST',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '创建 Wiki 页面失败',
      retryFunction: () => this.createWikiPage(data, callback, errorCallback)
    });
  },

  /**
   * 更新 Wiki 页面
   */
  updateWikiPage(id, data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}`,
      method: 'PUT',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '更新 Wiki 页面失败',
      retryFunction: () => this.updateWikiPage(id, data, callback, errorCallback)
    });
  },

  /**
   * 删除 Wiki 页面
   */
  deleteWikiPage(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}`,
      method: 'DELETE',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '删除 Wiki 页面失败',
      retryFunction: () => this.deleteWikiPage(id, callback, errorCallback)
    });
  },

  /**
   * 提交 Wiki 页面审核
   */
  submitWikiPage(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}/submit`,
      method: 'POST',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '提交审核失败',
      retryFunction: () => this.submitWikiPage(id, callback, errorCallback)
    });
  },

  /**
   * 批准 Wiki 页面
   */
  approveWikiPage(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}/approve`,
      method: 'POST',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '批准失败',
      retryFunction: () => this.approveWikiPage(id, callback, errorCallback)
    });
  },

  /**
   * 退回 Wiki 页面
   */
  rejectWikiPage(id, data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}/reject`,
      method: 'POST',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '退回失败',
      retryFunction: () => this.rejectWikiPage(id, data, callback, errorCallback)
    });
  },

  /**
   * 退役 Wiki 页面
   */
  retireWikiPage(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}/retire`,
      method: 'POST',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '退役失败',
      retryFunction: () => this.retireWikiPage(id, callback, errorCallback)
    });
  },

  /**
   * 获取 Wiki 页面版本历史
   */
  getWikiPageVersions(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}/versions`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取版本历史失败',
      retryFunction: () => this.getWikiPageVersions(id, callback, errorCallback)
    });
  },

  /**
   * 获取 Wiki 页面特定版本
   */
  getWikiPageVersion(id, version, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/wiki-page/${id}/versions/${version}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取版本详情失败',
      retryFunction: () => this.getWikiPageVersion(id, version, callback, errorCallback)
    });
  },

  // ==================== Agent Knowledge Bindings ====================

  /**
   * 获取 Agent 知识绑定列表
   */
  getAgentKnowledgeList(agentId, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/agent-knowledge/agent/${agentId}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取 Agent 知识绑定失败',
      retryFunction: () => this.getAgentKnowledgeList(agentId, callback, errorCallback)
    });
  },

  /**
   * 创建 Agent 知识绑定
   */
  createAgentKnowledge(data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/agent-knowledge`,
      method: 'POST',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '创建知识绑定失败',
      retryFunction: () => this.createAgentKnowledge(data, callback, errorCallback)
    });
  },

  /**
   * 更新 Agent 知识绑定
   */
  updateAgentKnowledge(id, data, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/agent-knowledge/${id}`,
      method: 'PUT',
      data: data,
      headers: { 'Content-Type': 'application/json' },
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '更新知识绑定失败',
      retryFunction: () => this.updateAgentKnowledge(id, data, callback, errorCallback)
    });
  },

  /**
   * 删除 Agent 知识绑定
   */
  deleteAgentKnowledge(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/agent-knowledge/${id}`,
      method: 'DELETE',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '删除知识绑定失败',
      retryFunction: () => this.deleteAgentKnowledge(id, callback, errorCallback)
    });
  },

  /**
   * 切换 Agent 知识绑定启用状态
   */
  toggleAgentKnowledge(id, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/agent-knowledge/${id}/toggle`,
      method: 'PUT',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '切换绑定状态失败',
      retryFunction: () => this.toggleAgentKnowledge(id, callback, errorCallback)
    });
  },

  /**
   * 获取 Agent 可绑定的 Wiki 页面
   */
  getAgentWikiPages(agentId, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/agent-knowledge/agent/${agentId}/wiki-pages`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取可绑定 Wiki 页面失败',
      retryFunction: () => this.getAgentWikiPages(agentId, callback, errorCallback)
    });
  },

  // ==================== Knowledge Trace ====================

  /**
   * 获取会话知识检索追踪
   */
  getKnowledgeTraceBySession(sessionId, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/knowledge-trace/session/${sessionId}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取知识追踪失败',
      retryFunction: () => this.getKnowledgeTraceBySession(sessionId, callback, errorCallback)
    });
  },

  /**
   * 获取 Agent 知识检索追踪
   */
  getKnowledgeTraceByAgent(agentId, callback, errorCallback) {
    makeApiRequest({
      url: `${getServiceUrl()}/api/knowledge-trace/agent/${agentId}`,
      method: 'GET',
      callback: callback,
      errorCallback: errorCallback,
      errorMessage: '获取知识追踪失败',
      retryFunction: () => this.getKnowledgeTraceByAgent(agentId, callback, errorCallback)
    });
  }
};
<template>
  <div class="welcome">
    <HeaderBar />
    <div class="main-wrapper">
      <div class="content-panel">
        <div class="content-area" v-loading="loading" :element-loading-text="$t('cbcontext.loading')">
          <!-- Agent-Case Binding Section -->
          <div class="binding-section">
            <div class="binding-section-header">
              <h2 class="page-title">{{ $t('cbcontext.title') }}</h2>
              <div class="right-operations">
                <el-input
                  :placeholder="$t('cbcontext.searchAgentId')"
                  v-model="searchAgentId"
                  class="search-input"
                  @keyup.enter.native="handleSearch"
                  clearable
                  prefix-icon="el-icon-search"
                />
                <CustomButton icon="el-icon-search" @click="handleSearch">
                  {{ $t('cbcontext.search') }}
                </CustomButton>
              </div>
            </div>

            <!-- Agent-Case Binding List -->
            <el-table
              :data="bindings"
              style="width: 100%"
              v-if="bindings.length > 0"
              @row-click="selectBinding"
            >
              <el-table-column prop="agentId" :label="$t('cbcontext.agentId')" />
              <el-table-column prop="caseId" :label="$t('cbcontext.caseId')" />
              <el-table-column prop="status" :label="$t('cbcontext.status')">
                <template slot-scope="scope">
                  <el-tag :type="getStatusType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="boundTime" :label="$t('cbcontext.boundTime')" />
              <el-table-column :label="$t('cbcontext.operation')" width="200">
                <template slot-scope="scope">
                  <CustomButton icon="el-icon-edit" @click.stop="editContext(scope.row)">
                    {{ $t('cbcontext.editContext') }}
                  </CustomButton>
                  <CustomButton icon="el-icon-delete" type="danger" @click.stop="unbindAgent(scope.row)">
                    {{ $t('cbcontext.unbind') }}
                  </CustomButton>
                </template>
              </el-table-column>
            </el-table>

            <div v-else class="empty-state">
              <p>{{ $t('cbcontext.noBindings') }}</p>
            </div>
          </div>

          <!-- Context Editor (when binding selected) -->
          <div class="context-section" v-if="selectedBinding">
            <div class="context-header">
              <h3>{{ selectedBinding.caseId }} - {{ $t('cbcontext.clientContext') }}</h3>
              <CustomButton type="confirm" icon="el-icon-plus" @click="showAddContextDialog">
                {{ $t('cbcontext.addContext') }}
              </CustomButton>
            </div>

            <!-- Context Versions List -->
            <el-table :data="contextVersions" style="width: 100%">
              <el-table-column prop="version" :label="$t('cbcontext.version')" />
              <el-table-column prop="consentStatus" :label="$t('cbcontext.consentStatus')">
                <template slot-scope="scope">
                  <el-tag :type="getConsentStatusType(scope.row.consentStatus)">
                    {{ getConsentStatusText(scope.row.consentStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="consentExpiresAt" :label="$t('cbcontext.consentExpires')" />
              <el-table-column :label="$t('cbcontext.operation')" width="200">
                <template slot-scope="scope">
                  <CustomButton icon="el-icon-view" @click="viewContext(scope.row)">
                    {{ $t('cbcontext.view') }}
                  </CustomButton>
                  <CustomButton icon="el-icon-edit" @click="editContextVersion(scope.row)">
                    {{ $t('cbcontext.edit') }}
                  </CustomButton>
                </template>
              </el-table-column>
            </el-table>

            <!-- Consent Management -->
            <div class="consent-section">
              <h4>{{ $t('cbcontext.consentManagement') }}</h4>
              <el-button-group>
                <el-button @click="updateConsentStatus('active')" type="success">
                  {{ $t('cbcontext.grantConsent') }}
                </el-button>
                <el-button @click="updateConsentStatus('revoked')" type="danger">
                  {{ $t('cbcontext.revokeConsent') }}
                </el-button>
              </el-button-group>
            </div>
          </div>

          <!-- Context Editor Dialog -->
          <el-dialog :title="$t('cbcontext.editContext')" :visible.sync="contextDialogVisible" width="70%">
            <el-form :model="contextForm" label-width="120px">
              <el-form-item :label="$t('cbcontext.caseId')">
                <el-input v-model="contextForm.caseId" disabled />
              </el-form-item>
              <el-form-item :label="$t('cbcontext.contextData')" prop="data">
                <el-input
                  type="textarea"
                  v-model="contextForm.data"
                  :rows="15"
                  placeholder='{"client": {"name": "...", "age": 30, ...}}'
                />
              </el-form-item>
              <el-form-item :label="$t('cbcontext.consentExpiresAt')">
                <el-date-picker
                  v-model="contextForm.consentExpiresAt"
                  type="datetime"
                  :placeholder="$t('cbcontext.selectDateTime')"
                />
              </el-form-item>
            </el-form>
            <span slot="footer" class="dialog-footer">
              <el-button @click="contextDialogVisible = false">{{ $t('cbcontext.cancel') }}</el-button>
              <el-button type="primary" @click="saveContext">{{ $t('cbcontext.save') }}</el-button>
            </span>
          </el-dialog>

          <!-- Context Viewer Dialog -->
          <el-dialog :title="$t('cbcontext.viewContext')" :visible.sync="viewerDialogVisible" width="70%">
            <pre class="json-viewer">{{ JSON.stringify(JSON.parse(selectedContext.data), null, 2) }}</pre>
            <span slot="footer" class="dialog-footer">
              <el-button @click="viewerDialogVisible = false">{{ $t('cbcontext.close') }}</el-button>
            </span>
          </el-dialog>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import HeaderBar from '@/components/HeaderBar.vue'
import CustomButton from '@/components/CustomButton.vue'
import { bindCase, unbindCase, getCase, updateContext, getLatestContext, updateConsent } from '@/api/cbcontext'

export default {
  name: 'ClientContextManagement',
  components: {
    HeaderBar,
    CustomButton
  },
  data() {
    return {
      loading: false,
      searchAgentId: '',
      bindings: [],
      selectedBinding: null,
      contextVersions: [],
      contextDialogVisible: false,
      viewerDialogVisible: false,
      selectedContext: {},
      contextForm: {
        caseId: '',
        data: '',
        consentExpiresAt: null
      }
    }
  },
  mounted() {
    this.loadBindings()
  },
  methods: {
    async loadBindings() {
      this.loading = true
      try {
        // TODO: Load bindings from API
        // For now, using mock data
        this.bindings = []
      } catch (error) {
        this.$message.error(this.$t('cbcontext.loadBindingsFailed'))
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      // TODO: Implement search
      this.loadBindings()
    },
    selectBinding(row) {
      this.selectedBinding = row
      this.loadContextVersions(row.caseId)
    },
    async loadContextVersions(caseId) {
      try {
        const response = await getLatestContext(caseId)
        if (response.data.code === 0) {
          this.contextVersions = [response.data.data] // For now, just show latest
        }
      } catch (error) {
        this.$message.error(this.$t('cbcontext.loadContextFailed'))
        console.error(error)
      }
    },
    showAddContextDialog() {
      this.contextForm = {
        caseId: this.selectedBinding.caseId,
        data: '',
        consentExpiresAt: null
      }
      this.contextDialogVisible = true
    },
    editContext(row) {
      this.selectedBinding = row
      this.showAddContextDialog()
    },
    editContextVersion(row) {
      this.selectedContext = row
      this.contextForm = {
        caseId: row.caseId,
        data: row.data,
        consentExpiresAt: row.consentExpiresAt
      }
      this.contextDialogVisible = true
    },
    viewContext(row) {
      this.selectedContext = row
      this.viewerDialogVisible = true
    },
    async saveContext() {
      try {
        const response = await updateContext(this.contextForm)
        if (response.data.code === 0) {
          this.$message.success(this.$t('cbcontext.saveContextSuccess'))
          this.contextDialogVisible = false
          this.loadContextVersions(this.contextForm.caseId)
        } else {
          this.$message.error(response.data.msg || this.$t('cbcontext.saveContextFailed'))
        }
      } catch (error) {
        this.$message.error(this.$t('cbcontext.saveContextFailed'))
        console.error(error)
      }
    },
    async unbindAgent(row) {
      try {
        const reason = prompt(this.$t('cbcontext.unbindReasonPrompt'))
        if (!reason) return

        const response = await unbindCase(row.agentId, reason)
        if (response.data.code === 0) {
          this.$message.success(this.$t('cbcontext.unbindSuccess'))
          this.loadBindings()
        } else {
          this.$message.error(response.data.msg || this.$t('cbcontext.unbindFailed'))
        }
      } catch (error) {
        this.$message.error(this.$t('cbcontext.unbindFailed'))
        console.error(error)
      }
    },
    async updateConsentStatus(status) {
      try {
        const response = await updateConsent(this.selectedBinding.caseId, status)
        if (response.data.code === 0) {
          this.$message.success(this.$t('cbcontext.updateConsentSuccess'))
          this.loadContextVersions(this.selectedBinding.caseId)
        } else {
          this.$message.error(response.data.msg || this.$t('cbcontext.updateConsentFailed'))
        }
      } catch (error) {
        this.$message.error(this.$t('cbcontext.updateConsentFailed'))
        console.error(error)
      }
    },
    getStatusType(status) {
      const types = {
        'active': 'success',
        'inactive': 'info',
        'suspended': 'warning'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        'active': this.$t('cbcontext.statusActive'),
        'inactive': this.$t('cbcontext.statusInactive'),
        'suspended': this.$t('cbcontext.statusSuspended')
      }
      return texts[status] || status
    },
    getConsentStatusType(status) {
      const types = {
        'pending': 'info',
        'active': 'success',
        'expired': 'warning',
        'revoked': 'danger'
      }
      return types[status] || 'info'
    },
    getConsentStatusText(status) {
      const texts = {
        'pending': this.$t('cbcontext.consentPending'),
        'active': this.$t('cbcontext.consentActive'),
        'expired': this.$t('cbcontext.consentExpired'),
        'revoked': this.$t('cbcontext.consentRevoked')
      }
      return texts[status] || status
    }
  }
}
</script>

<style scoped>
.welcome {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.main-wrapper {
  flex: 1;
  overflow: auto;
  padding: 20px;
}

.content-panel {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
}

.page-title {
  margin: 0 0 20px 0;
  font-size: 20px;
  font-weight: 600;
}

.binding-section,
.context-section {
  margin-bottom: 40px;
}

.binding-section-header,
.context-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.right-operations {
  display: flex;
  gap: 10px;
}

.search-input {
  width: 200px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #999;
}

.consent-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.json-viewer {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
  overflow: auto;
  max-height: 500px;
}
</style>
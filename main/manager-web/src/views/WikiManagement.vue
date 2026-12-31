<template>
  <div class="welcome">
    <HeaderBar />
    <div class="main-wrapper">
      <div class="content-panel">
        <div class="content-area" v-loading="loading" :element-loading-text="$t('wikiManagement.loading')">
          <!-- Wiki Space Cards Section -->
          <div class="wiki-section">
            <div class="wiki-section-header">
              <h2 class="page-title">{{ $t('wikiManagement.title') }}</h2>
              <div class="right-operations">
                <el-input
                  :placeholder="$t('wikiManagement.searchPlaceholder')"
                  v-model="searchSpaceName"
                  class="search-input"
                  @keyup.enter.native="handleSearchSpace"
                  clearable
                  prefix-icon="el-icon-search"
                />
                <CustomButton icon="el-icon-search" @click="handleSearchSpace">
                  {{ $t('wikiManagement.search') }}
                </CustomButton>
                <CustomButton type="confirm" icon="el-icon-plus" @click="showAddSpaceDialog">
                  {{ $t('wikiManagement.addSpace') }}
                </CustomButton>
              </div>
            </div>

            <!-- Wiki Space List -->
            <el-table
              :data="wikiSpaces"
              style="width: 100%"
              v-if="wikiSpaces.length > 0"
              @row-click="selectWikiSpace"
            >
              <el-table-column prop="name" :label="$t('wikiManagement.spaceName')" />
              <el-table-column prop="description" :label="$t('wikiManagement.description')" />
              <el-table-column prop="pageCount" :label="$t('wikiManagement.pageCount')" />
              <el-table-column :label="$t('wikiManagement.operation')" width="200">
                <template slot-scope="scope">
                  <CustomButton icon="el-icon-edit" @click.stop="editWikiSpace(scope.row)">
                    {{ $t('wikiManagement.edit') }}
                  </CustomButton>
                  <CustomButton icon="el-icon-delete" type="danger" @click.stop="deleteWikiSpace(scope.row)">
                    {{ $t('wikiManagement.delete') }}
                  </CustomButton>
                </template>
              </el-table-column>
            </el-table>

            <div v-else class="empty-state">
              <p>{{ $t('wikiManagement.noSpaces') }}</p>
            </div>
          </div>

          <!-- Wiki Page List (when space selected) -->
          <div class="wiki-pages-section" v-if="selectedSpace">
            <div class="wiki-pages-header">
              <h3>{{ selectedSpace.name }} - {{ $t('wikiManagement.pages') }}</h3>
              <CustomButton type="confirm" icon="el-icon-plus" @click="showAddPageDialog">
                {{ $t('wikiManagement.addPage') }}
              </CustomButton>
            </div>

            <el-table :data="wikiPages" style="width: 100%">
              <el-table-column prop="title" :label="$t('wikiManagement.pageTitle')" />
              <el-table-column prop="slug" :label="$t('wikiManagement.slug')" />
              <el-table-column prop="status" :label="$t('wikiManagement.status')">
                <template slot-scope="scope">
                  <el-tag :type="getStatusType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="updatedAt" :label="$t('wikiManagement.updatedAt')" />
              <el-table-column :label="$t('wikiManagement.operation')" width="300">
                <template slot-scope="scope">
                  <CustomButton icon="el-icon-view" @click="viewWikiPage(scope.row)">
                    {{ $t('wikiManagement.view') }}
                  </CustomButton>
                  <CustomButton icon="el-icon-edit" @click="editWikiPage(scope.row)">
                    {{ $t('wikiManagement.edit') }}
                  </CustomButton>
                  <CustomButton
                    v-if="scope.row.status === 'draft'"
                    icon="el-icon-upload"
                    @click="submitWikiPage(scope.row)"
                  >
                    {{ $t('wikiManagement.submit') }}
                  </CustomButton>
                  <CustomButton
                    v-if="scope.row.status === 'in_review'"
                    icon="el-icon-check"
                    type="confirm"
                    @click="approveWikiPage(scope.row)"
                  >
                    {{ $t('wikiManagement.approve') }}
                  </CustomButton>
                  <CustomButton
                    v-if="scope.row.status === 'in_review'"
                    icon="el-icon-close"
                    type="danger"
                    @click="rejectWikiPage(scope.row)"
                  >
                    {{ $t('wikiManagement.reject') }}
                  </CustomButton>
                  <CustomButton
                    v-if="scope.row.status === 'approved'"
                    icon="el-icon-turn-off"
                    @click="retireWikiPage(scope.row)"
                  >
                    {{ $t('wikiManagement.retire') }}
                  </CustomButton>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>

    <!-- Add/Edit Wiki Space Dialog -->
    <el-dialog :title="spaceDialogMode === 'add' ? $t('wikiManagement.addSpace') : $t('wikiManagement.editSpace')" :visible.sync="spaceDialogVisible" width="500px">
      <el-form :model="spaceForm" label-width="100px">
        <el-form-item :label="$t('wikiManagement.spaceName')" required>
          <el-input v-model="spaceForm.name" />
        </el-form-item>
        <el-form-item :label="$t('wikiManagement.description')">
          <el-input v-model="spaceForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="spaceDialogVisible = false">{{ $t('wikiManagement.cancel') }}</el-button>
        <el-button type="primary" @click="saveWikiSpace">{{ $t('wikiManagement.save') }}</el-button>
      </span>
    </el-dialog>

    <!-- Add/Edit Wiki Page Dialog -->
    <el-dialog :title="pageDialogMode === 'add' ? $t('wikiManagement.addPage') : $t('wikiManagement.editPage')" :visible.sync="pageDialogVisible" width="800px">
      <el-form :model="pageForm" label-width="100px">
        <el-form-item :label="$t('wikiManagement.pageTitle')" required>
          <el-input v-model="pageForm.title" />
        </el-form-item>
        <el-form-item :label="$t('wikiManagement.slug')" required>
          <el-input v-model="pageForm.slug" placeholder="my-page-slug" />
        </el-form-item>
        <el-form-item :label="$t('wikiManagement.content')" required>
          <el-input v-model="pageForm.bodyMd" type="textarea" :rows="15" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="pageDialogVisible = false">{{ $t('wikiManagement.cancel') }}</el-button>
        <el-button type="primary" @click="saveWikiPage">{{ $t('wikiManagement.save') }}</el-button>
      </span>
    </el-dialog>

    <!-- View Wiki Page Dialog -->
    <el-dialog :title="viewingPage.title" :visible.sync="viewDialogVisible" width="900px">
      <div class="wiki-page-content" v-html="renderedContent"></div>
      <span slot="footer">
        <el-button @click="viewDialogVisible = false">{{ $t('wikiManagement.close') }}</el-button>
      </span>
    </el-dialog>

    <!-- Version History Dialog -->
    <el-dialog :title="$t('wikiManagement.versionHistory')" :visible.sync="versionDialogVisible" width="700px">
      <el-table :data="pageVersions" style="width: 100%">
        <el-table-column prop="version" :label="$t('wikiManagement.version')" width="100" />
        <el-table-column prop="author" :label="$t('wikiManagement.author')" />
        <el-table-column prop="createdAt" :label="$t('wikiManagement.createdAt')" />
        <el-table-column :label="$t('wikiManagement.operation')" width="120">
          <template slot-scope="scope">
            <CustomButton icon="el-icon-view" @click="viewVersion(scope.row)">
              {{ $t('wikiManagement.view') }}
            </CustomButton>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import wikiKnowledgeApi from '@/apis/module/wikiKnowledge'
import HeaderBar from '@/components/HeaderBar.vue'
import CustomButton from '@/components/CustomButton.vue'

export default {
  name: 'WikiManagement',
  components: {
    HeaderBar,
    CustomButton
  },
  data() {
    return {
      loading: false,
      wikiSpaces: [],
      wikiPages: [],
      selectedSpace: null,
      searchSpaceName: '',
      spaceDialogVisible: false,
      spaceDialogMode: 'add',
      spaceForm: {
        id: null,
        name: '',
        description: ''
      },
      pageDialogVisible: false,
      pageDialogMode: 'add',
      pageForm: {
        id: null,
        spaceId: '',
        title: '',
        slug: '',
        bodyMd: ''
      },
      viewDialogVisible: false,
      viewingPage: {},
      renderedContent: '',
      versionDialogVisible: false,
      pageVersions: []
    };
  },
  mounted() {
    this.loadWikiSpaces();
  },
  methods: {
    loadWikiSpaces() {
      this.loading = true;
      wikiKnowledgeApi.getWikiSpaceList(
        { page: 1, page_size: 100, name: this.searchSpaceName },
        (res) => {
          this.wikiSpaces = res.data || [];
          this.loading = false;
        },
        (err) => {
          console.error('Failed to load wiki spaces:', err);
          this.loading = false;
          this.$message.error(this.$t('wikiManagement.loadSpacesError'));
        }
      );
    },
    handleSearchSpace() {
      this.loadWikiSpaces();
    },
    selectWikiSpace(space) {
      this.selectedSpace = space;
      this.loadWikiPages(space.id);
    },
    loadWikiPages(spaceId) {
      wikiKnowledgeApi.getWikiPageList(
        { page: 1, page_size: 100, spaceId: spaceId },
        (res) => {
          this.wikiPages = res.data || [];
        },
        (err) => {
          console.error('Failed to load wiki pages:', err);
          this.$message.error(this.$t('wikiManagement.loadPagesError'));
        }
      );
    },
    showAddSpaceDialog() {
      this.spaceDialogMode = 'add';
      this.spaceForm = { id: null, name: '', description: '' };
      this.spaceDialogVisible = true;
    },
    editWikiSpace(space) {
      this.spaceDialogMode = 'edit';
      this.spaceForm = { ...space };
      this.spaceDialogVisible = true;
    },
    saveWikiSpace() {
      if (!this.spaceForm.name) {
        this.$message.warning(this.$t('wikiManagement.spaceNameRequired'));
        return;
      }

      const data = {
        name: this.spaceForm.name,
        description: this.spaceForm.description
      };

      if (this.spaceDialogMode === 'add') {
        wikiKnowledgeApi.createWikiSpace(
          data,
          (res) => {
            this.$message.success(this.$t('wikiManagement.spaceCreated'));
            this.spaceDialogVisible = false;
            this.loadWikiSpaces();
          },
          (err) => {
            console.error('Failed to create wiki space:', err);
            this.$message.error(this.$t('wikiManagement.createSpaceError'));
          }
        );
      } else {
        wikiKnowledgeApi.updateWikiSpace(
          this.spaceForm.id,
          data,
          (res) => {
            this.$message.success(this.$t('wikiManagement.spaceUpdated'));
            this.spaceDialogVisible = false;
            this.loadWikiSpaces();
          },
          (err) => {
            console.error('Failed to update wiki space:', err);
            this.$message.error(this.$t('wikiManagement.updateSpaceError'));
          }
        );
      }
    },
    deleteWikiSpace(space) {
      this.$confirm(this.$t('wikiManagement.confirmDeleteSpace', { name: space.name }), 'Warning', {
        confirmButtonText: this.$t('wikiManagement.confirm'),
        cancelButtonText: this.$t('wikiManagement.cancel'),
        type: 'warning'
      }).then(() => {
        wikiKnowledgeApi.deleteWikiSpace(
          space.id,
          (res) => {
            this.$message.success(this.$t('wikiManagement.spaceDeleted'));
            this.loadWikiSpaces();
            if (this.selectedSpace && this.selectedSpace.id === space.id) {
              this.selectedSpace = null;
              this.wikiPages = [];
            }
          },
          (err) => {
            console.error('Failed to delete wiki space:', err);
            this.$message.error(this.$t('wikiManagement.deleteSpaceError'));
          }
        );
      }).catch(() => {});
    },
    showAddPageDialog() {
      this.pageDialogMode = 'add';
      this.pageForm = {
        id: null,
        spaceId: this.selectedSpace.id,
        title: '',
        slug: '',
        bodyMd: ''
      };
      this.pageDialogVisible = true;
    },
    editWikiPage(page) {
      this.pageDialogMode = 'edit';
      this.pageForm = { ...page };
      this.pageDialogVisible = true;
    },
    saveWikiPage() {
      if (!this.pageForm.title || !this.pageForm.slug || !this.pageForm.bodyMd) {
        this.$message.warning(this.$t('wikiManagement.pageFieldsRequired'));
        return;
      }

      const data = {
        spaceId: this.pageForm.spaceId,
        title: this.pageForm.title,
        slug: this.pageForm.slug,
        bodyMd: this.pageForm.bodyMd
      };

      if (this.pageDialogMode === 'add') {
        wikiKnowledgeApi.createWikiPage(
          data,
          (res) => {
            this.$message.success(this.$t('wikiManagement.pageCreated'));
            this.pageDialogVisible = false;
            this.loadWikiPages(this.selectedSpace.id);
          },
          (err) => {
            console.error('Failed to create wiki page:', err);
            this.$message.error(this.$t('wikiManagement.createPageError'));
          }
        );
      } else {
        wikiKnowledgeApi.updateWikiPage(
          this.pageForm.id,
          data,
          (res) => {
            this.$message.success(this.$t('wikiManagement.pageUpdated'));
            this.pageDialogVisible = false;
            this.loadWikiPages(this.selectedSpace.id);
          },
          (err) => {
            console.error('Failed to update wiki page:', err);
            this.$message.error(this.$t('wikiManagement.updatePageError'));
          }
        );
      }
    },
    viewWikiPage(page) {
      this.viewingPage = page;
      this.renderedContent = page.bodyMd || '';
      this.viewDialogVisible = true;
    },
    submitWikiPage(page) {
      wikiKnowledgeApi.submitWikiPage(
        page.id,
        (res) => {
          this.$message.success(this.$t('wikiManagement.pageSubmitted'));
          this.loadWikiPages(this.selectedSpace.id);
        },
        (err) => {
          console.error('Failed to submit wiki page:', err);
          this.$message.error(this.$t('wikiManagement.submitPageError'));
        }
      );
    },
    approveWikiPage(page) {
      this.$confirm(this.$t('wikiManagement.confirmApprove', { title: page.title }), 'Confirm', {
        confirmButtonText: this.$t('wikiManagement.confirm'),
        cancelButtonText: this.$t('wikiManagement.cancel'),
        type: 'info'
      }).then(() => {
        wikiKnowledgeApi.approveWikiPage(
          page.id,
          (res) => {
            this.$message.success(this.$t('wikiManagement.pageApproved'));
            this.loadWikiPages(this.selectedSpace.id);
          },
          (err) => {
            console.error('Failed to approve wiki page:', err);
            this.$message.error(this.$t('wikiManagement.approvePageError'));
          }
        );
      }).catch(() => {});
    },
    rejectWikiPage(page) {
      this.$prompt(this.$t('wikiManagement.rejectReasonPrompt'), 'Reject Page', {
        confirmButtonText: this.$t('wikiManagement.confirm'),
        cancelButtonText: this.$t('wikiManagement.cancel'),
        inputType: 'textarea'
      }).then(({ value }) => {
        wikiKnowledgeApi.rejectWikiPage(
          page.id,
          { reason: value },
          (res) => {
            this.$message.success(this.$t('wikiManagement.pageRejected'));
            this.loadWikiPages(this.selectedSpace.id);
          },
          (err) => {
            console.error('Failed to reject wiki page:', err);
            this.$message.error(this.$t('wikiManagement.rejectPageError'));
          }
        );
      }).catch(() => {});
    },
    retireWikiPage(page) {
      this.$confirm(this.$t('wikiManagement.confirmRetire', { title: page.title }), 'Warning', {
        confirmButtonText: this.$t('wikiManagement.confirm'),
        cancelButtonText: this.$t('wikiManagement.cancel'),
        type: 'warning'
      }).then(() => {
        wikiKnowledgeApi.retireWikiPage(
          page.id,
          (res) => {
            this.$message.success(this.$t('wikiManagement.pageRetired'));
            this.loadWikiPages(this.selectedSpace.id);
          },
          (err) => {
            console.error('Failed to retire wiki page:', err);
            this.$message.error(this.$t('wikiManagement.retirePageError'));
          }
        );
      }).catch(() => {});
    },
    getStatusType(status) {
      const types = {
        draft: 'info',
        in_review: 'warning',
        approved: 'success',
        retired: 'danger'
      };
      return types[status] || 'info';
    },
    getStatusText(status) {
      const texts = {
        draft: this.$t('wikiManagement.statusDraft'),
        in_review: this.$t('wikiManagement.statusInReview'),
        approved: this.$t('wikiManagement.statusApproved'),
        retired: this.$t('wikiManagement.statusRetired')
      };
      return texts[status] || status;
    }
  }
};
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
  background: #ffffff;
  border-radius: 8px;
  padding: 20px;
}

.wiki-section {
  margin-bottom: 40px;
}

.wiki-section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.right-operations {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  width: 250px;
}

.wiki-pages-section {
  margin-top: 40px;
}

.wiki-pages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #999;
}

.wiki-page-content {
  max-height: 600px;
  overflow: auto;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}
</style>
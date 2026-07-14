<template>
  <div class="page admin-page">
    <div class="topbar">
      <div>
        <h1 class="title">{{ $t('adminTitle') }}</h1>
        <div class="subtle">{{ $t('adminSub') }}</div>
      </div>
      <div class="admin-head-actions">
        <van-button size="small" plain type="primary" @click="$router.push('/index')">{{ $t('collectionBatches') }}</van-button>
        <van-button size="small" plain type="danger" @click="logout">{{ $t('logout') }}</van-button>
      </div>
    </div>

    <section class="metric-grid">
      <div class="metric"><strong>{{ stats.counselors || 0 }}</strong><span>{{ $t('counselor') }}</span></div>
      <div class="metric"><strong>{{ stats.batches || 0 }}</strong><span>{{ $t('batches') }}</span></div>
      <div class="metric"><strong>{{ stats.pending || 0 }}</strong><span>{{ $t('pendingReview') }}</span></div>
      <div class="metric"><strong>{{ stats.changePending || 0 }}</strong><span>{{ $t('changePending') }}</span></div>
      <div class="metric danger"><strong>{{ stats.rejected || 0 }}</strong><span>{{ $t('rejected') }}</span></div>
    </section>

    <van-tabs v-model="active" color="#16735f" sticky>
      <van-tab :title="$t('review')">
        <section class="card">
          <div class="filter-panel">
            <van-search v-model="recordKeyword" :placeholder="$t('searchReview')" shape="round" @search="loadRecords" />
            <van-field :model-value="recordStatusDisplay" :label="$t('status')" readonly clickable right-icon="arrow" @click="recordStatusPicker = true" />
            <van-field :model-value="recordBatchDisplay" :label="$t('batches')" readonly clickable right-icon="arrow" :placeholder="$t('allBatches')" @click="recordBatchPicker = true" />
            <van-button size="small" plain type="primary" @click="clearRecordFilters">{{ $t('resetFilters') }}</van-button>
          </div>
          <van-cell v-for="item in records" :key="item.id" :title="`${$d(item.userName)} · ${$d(item.batchName)}`" :label="`${statusText(item.status)} ${item.submitTime || ''}`">
            <template #right-icon>
              <div class="actions-inline">
                <van-button size="mini" plain type="primary" @click.stop="viewProfile(item)">{{ $t('view') }}</van-button>
                <van-button v-if="item.status === 2" size="mini" type="primary" @click.stop="approve(item)">{{ $t('approve') }}</van-button>
                <van-button v-if="item.status === 2" size="mini" plain type="danger" @click.stop="reject(item)">{{ $t('reject') }}</van-button>
              </div>
            </template>
          </van-cell>
          <van-empty v-if="records.length === 0" :description="$t('noReviewRecords')" />
        </section>
      </van-tab>

      <van-tab :title="$t('change')">
        <section class="card">
          <div class="filter-panel">
            <van-search v-model="changeKeyword" :placeholder="$t('searchChange')" shape="round" @search="loadChanges" />
            <van-field :model-value="changeStatusDisplay" :label="$t('status')" readonly clickable right-icon="arrow" @click="changeStatusPicker = true" />
          </div>
          <van-cell
            v-for="item in changes"
            :key="item.id"
            :title="`${$d(item.userName)} · ${item.jobNo}`"
            :label="`${changeText(item.status)} · ${$d(item.changeContent)}`"
          >
            <template #right-icon>
              <div class="actions-inline">
                <van-button v-if="item.status === 1" size="mini" type="primary" @click.stop="approveChange(item)">{{ $t('approve') }}</van-button>
                <van-button v-if="item.status === 1" size="mini" plain type="danger" @click.stop="rejectChange(item)">{{ $t('reject') }}</van-button>
              </div>
            </template>
          </van-cell>
          <van-empty v-if="changes.length === 0" :description="$t('noChangeRequests')" />
        </section>
      </van-tab>

      <van-tab :title="$t('users')">
        <section class="card">
          <div class="row">
            <van-search v-model="userKeyword" :placeholder="$t('searchUser')" shape="round" @search="loadUsers" />
            <van-button size="small" type="primary" @click="openUser()">{{ $t('add') }}</van-button>
          </div>
          <article v-for="item in users" :key="item.id" class="user-card" @click="openUser(item)">
            <img v-if="item.certImg" :src="item.certImg" alt="avatar">
            <div v-else class="user-avatar">{{ ($d(item.name) || 'C').slice(0, 1) }}</div>
            <div class="user-main">
              <strong>{{ $d(item.name) }} · {{ item.jobNo }}</strong>
              <span>{{ roleText(item.role) }} · {{ $d(item.college) || '-' }}</span>
              <small>{{ item.phone || $t('noPhone') }} · {{ item.email || $t('noEmail') }}</small>
            </div>
            <div class="user-actions">
              <van-button size="mini" plain type="danger" @click.stop="deleteUser(item)">{{ $t('delete') }}</van-button>
              <van-icon name="arrow" />
            </div>
          </article>
        </section>
      </van-tab>

      <van-tab :title="$t('batches')">
        <section class="card">
          <div class="row">
            <h2>{{ $t('collectionBatches') }}</h2>
            <van-button size="small" type="primary" @click="openBatch()">{{ $t('add') }}</van-button>
          </div>
          <van-cell v-for="item in batches" :key="item.id" :title="$d(item.batchName)" :label="`${item.startTime} - ${item.endTime}`" is-link @click="openBatch(item)">
            <template #right-icon>
              <van-tag :type="item.isOpen === 1 ? 'success' : 'default'">{{ item.isOpen === 1 ? $t('enabled') : $t('disabled') }}</van-tag>
            </template>
          </van-cell>
        </section>
      </van-tab>

      <van-tab :title="$t('announcements')">
        <section class="card">
          <div class="row">
            <h2>{{ $t('noticeAnnouncements') }}</h2>
            <van-button size="small" type="primary" @click="openAnnouncement()">{{ $t('add') }}</van-button>
          </div>
          <van-cell v-for="item in announcements" :key="item.id" :title="$d(item.title)" :label="$d(item.content)" is-link @click="openAnnouncement(item)">
            <template #right-icon>
              <van-tag :type="item.level === 'urgent' ? 'danger' : item.level === 'warn' ? 'warning' : 'primary'">{{ levelText(item.level) }}</van-tag>
            </template>
          </van-cell>
        </section>
      </van-tab>

      <van-tab :title="$t('statistics')">
        <section class="card">
          <div class="row">
            <h2>{{ $t('counselorStats') }}</h2>
            <van-button size="small" plain type="primary" @click="clearAnalyticsFilters">{{ $t('clearFilters') }}</van-button>
          </div>
          <div class="filter-panel stats-filter">
            <van-field :model-value="filterDisplay('college')" :label="$t('college')" readonly clickable right-icon="arrow" :placeholder="$t('allColleges')" @click="openAnalyticsPicker('college')" />
            <van-field :model-value="filterDisplay('highestEdu')" :label="$t('highestEdu')" readonly clickable right-icon="arrow" :placeholder="$t('allEducation')" @click="openAnalyticsPicker('highestEdu')" />
            <van-field :model-value="filterDisplay('politics')" :label="$t('politics')" readonly clickable right-icon="arrow" :placeholder="$t('allPolitics')" @click="openAnalyticsPicker('politics')" />
            <van-field :model-value="filterDisplay('campus')" :label="$t('campus')" readonly clickable right-icon="arrow" :placeholder="$t('allCampuses')" @click="openAnalyticsPicker('campus')" />
          </div>
          <div class="analytics-summary">
            <div><strong>{{ analytics.total || 0 }}</strong><span>{{ $t('filteredUsers') }}</span></div>
            <div><strong>{{ analytics.completeProfile || 0 }}</strong><span>{{ $t('completedProfiles') }}</span></div>
          </div>
          <div class="analytics-grid">
            <section class="mini-chart">
              <h3>{{ $t('byCollege') }}</h3>
              <div v-for="item in analytics.byCollege" :key="`college-${item.name}`" class="bar-row">
                <span>{{ $d(item.name) }}</span><i :style="{ width: ratio(item.value, analytics.total) }"></i><strong>{{ item.value }}</strong>
              </div>
            </section>
            <section class="mini-chart">
              <h3>{{ $t('byEducation') }}</h3>
              <div v-for="item in analytics.byEducation" :key="`edu-${item.name}`" class="bar-row">
                <span>{{ $d(item.name) }}</span><i :style="{ width: ratio(item.value, analytics.total) }"></i><strong>{{ item.value }}</strong>
              </div>
            </section>
            <section class="mini-chart">
              <h3>{{ $t('byPolitics') }}</h3>
              <div v-for="item in analytics.byPolitics" :key="`politics-${item.name}`" class="bar-row">
                <span>{{ $d(item.name) }}</span><i :style="{ width: ratio(item.value, analytics.total) }"></i><strong>{{ item.value }}</strong>
              </div>
            </section>
            <section class="mini-chart">
              <h3>{{ $t('byCampus') }}</h3>
              <div v-for="item in analytics.byCampus" :key="`campus-${item.name}`" class="bar-row">
                <span>{{ $d(item.name) }}</span><i :style="{ width: ratio(item.value, analytics.total) }"></i><strong>{{ item.value }}</strong>
              </div>
            </section>
          </div>
        </section>
      </van-tab>
    </van-tabs>

    <van-popup v-model:show="userPopup" round position="bottom">
      <div class="popup-body">
        <h3>{{ $t('userForm') }}</h3>
        <van-field v-model="userForm.jobNo" :label="$t('jobNo')" />
        <van-field v-model="userForm.name" :label="$t('name')" />
        <van-field v-model="userForm.college" :label="$t('college')" />
        <van-field v-model="userForm.gender" :label="$t('gender')" />
        <van-field :model-value="roleText(userForm.role)" :label="$t('role')" readonly clickable right-icon="arrow" :placeholder="$t('selectRole')" @click="rolePicker = true" />
        <van-field v-model="userForm.phone" :label="$t('phone')" />
        <van-field v-model="userForm.email" :label="$t('email')" />
        <van-field v-model.number="userForm.age" type="number" :label="$t('age')" />
        <van-field v-if="!userForm.id" v-model="userForm.password" :label="$t('password')" :placeholder="$t('defaultPassword')" />
        <van-button block type="primary" @click="saveUser">{{ $t('save') }}</van-button>
      </div>
    </van-popup>

    <van-popup v-model:show="batchPopup" round position="bottom">
      <div class="popup-body">
        <h3>{{ $t('batchInfo') }}</h3>
        <van-field v-model="batchForm.batchName" :label="$t('batchName')" />
        <van-field v-model="batchForm.startTime" :label="$t('startTime')" placeholder="YYYY-MM-DD HH:mm:ss" />
        <van-field v-model="batchForm.endTime" :label="$t('endTime')" placeholder="YYYY-MM-DD HH:mm:ss" />
        <van-field v-model.number="batchForm.isOpen" type="number" :label="$t('status')" :placeholder="$t('enabledValue')" />
        <van-button block type="primary" @click="saveBatch">{{ $t('save') }}</van-button>
      </div>
    </van-popup>

    <van-popup v-model:show="announcementPopup" round position="bottom">
      <div class="popup-body">
        <h3>{{ $t('noticeAnnouncements') }}</h3>
        <van-field v-model="announcementForm.title" :label="$t('title')" />
        <van-field :model-value="levelText(announcementForm.level)" :label="$t('level')" readonly clickable right-icon="arrow" :placeholder="$t('level')" @click="levelPicker = true" />
        <van-field v-model.number="announcementForm.isTop" type="number" :label="$t('top')" :placeholder="$t('pinnedValue')" />
        <van-field v-model="announcementForm.content" rows="3" autosize type="textarea" :label="$t('content')" />
        <van-button block type="primary" @click="saveAnnouncement">{{ $t('save') }}</van-button>
      </div>
    </van-popup>

    <van-popup v-model:show="levelPicker" round position="bottom">
      <van-picker
        show-toolbar
        :title="$t('announcementLevel')"
        :columns="levelColumnsI18n"
        @cancel="levelPicker = false"
        @confirm="confirmLevel"
      />
    </van-popup>

    <van-popup v-model:show="rolePicker" round position="bottom">
      <van-picker show-toolbar :title="$t('role')" :columns="roleColumnsI18n" @cancel="rolePicker = false" @confirm="confirmRole" />
    </van-popup>

    <van-popup v-model:show="recordStatusPicker" round position="bottom">
      <van-picker show-toolbar :title="$t('reviewStatus')" :columns="recordStatusColumnsI18n" @cancel="recordStatusPicker = false" @confirm="confirmRecordStatus" />
    </van-popup>

    <van-popup v-model:show="recordBatchPicker" round position="bottom">
      <van-picker show-toolbar :title="$t('collectionBatch')" :columns="recordBatchColumns" @cancel="recordBatchPicker = false" @confirm="confirmRecordBatch" />
    </van-popup>

    <van-popup v-model:show="changeStatusPicker" round position="bottom">
      <van-picker show-toolbar :title="$t('changeStatus')" :columns="changeStatusColumnsI18n" @cancel="changeStatusPicker = false" @confirm="confirmChangeStatus" />
    </van-popup>

    <van-popup v-model:show="analyticsPicker" round position="bottom">
      <van-picker show-toolbar :title="analyticsPickerTitle" :columns="analyticsColumns" @cancel="analyticsPicker = false" @confirm="confirmAnalyticsFilter" />
    </van-popup>

    <van-popup v-model:show="profilePopup" round position="right" class="profile-popup">
      <div class="profile-body">
        <van-nav-bar :title="$t('auditedProfile')" :left-text="$t('close')" left-arrow @click-left="profilePopup = false" />
        <section class="profile-head">
          <div class="avatar">{{ ($d(profile.user.name) || 'C').slice(0, 1) }}</div>
          <div>
            <h3>{{ $d(profile.user.name) || '-' }}</h3>
            <p>{{ profile.user.jobNo || '-' }} · {{ $d(profile.user.college) || '-' }}</p>
          </div>
        </section>
        <section class="detail-section">
          <h3>{{ $t('baseInfo') }}</h3>
          <div class="kv-grid">
            <div><span>{{ $t('gender') }}</span><strong>{{ $d(profile.user.gender) || '-' }}</strong></div>
            <div><span>{{ $t('politics') }}</span><strong>{{ $d(profile.user.politics) || '-' }}</strong></div>
            <div><span>{{ $t('highestEdu') }}</span><strong>{{ $d(profile.user.highestEdu) || '-' }}</strong></div>
            <div><span>{{ $t('campus') }}</span><strong>{{ $d(profile.user.campus) || '-' }}</strong></div>
            <div><span>{{ $t('officeAddr') }}</span><strong>{{ $d(profile.user.officeAddr) || '-' }}</strong></div>
            <div><span>{{ $t('phone') }}</span><strong>{{ profile.user.phone || '-' }}</strong></div>
            <div><span>{{ $t('email') }}</span><strong>{{ profile.user.email || '-' }}</strong></div>
            <div><span>{{ $t('age') }}</span><strong>{{ profile.user.age || '-' }}</strong></div>
            <div><span>{{ $t('photo') }}</span><strong>{{ profile.user.certImg ? $t('uploaded') : $t('notUploaded') }}</strong></div>
          </div>
          <img v-if="profile.user.certImg" class="profile-photo" :src="profile.user.certImg" :alt="$t('photo')" loading="lazy" decoding="async">
        </section>
        <section class="detail-section">
          <h3>{{ $t('workExp') }}</h3>
          <van-cell v-for="item in profile.work" :key="item.id" :title="$d(item.unit)" :label="`${item.startDate || ''} - ${item.endDate || $t('current')} · ${$d(item.workType) || ''} · ${item.studentCount || 0}${$t('peopleCount')}`" />
          <van-empty v-if="profile.work.length === 0" :description="$t('noWorkExp')" />
        </section>
        <section class="detail-section">
          <h3>{{ $t('studyExp') }}</h3>
          <van-cell v-for="item in profile.study" :key="item.id" :title="$d(item.school)" :label="`${$d(item.eduType) || ''} · ${$d(item.major) || ''} · ${item.inDate || ''} - ${item.outDate || ''}`" />
          <van-empty v-if="profile.study.length === 0" :description="$t('noStudyExp')" />
        </section>
        <section class="detail-section">
          <h3>{{ $t('reviewHistory') }}</h3>
          <van-cell
            v-for="item in profile.records"
            :key="item.id"
            :title="$d(item.batchName) || `${$t('batches')} #${item.batchId}`"
            :label="`${statusText(item.status)} ${item.submitTime || ''}${item.rejectReason ? ' · ' + $d(item.rejectReason) : ''}`"
          />
          <van-empty v-if="profile.records.length === 0" :description="$t('noReviewHistory')" />
        </section>
        <div class="profile-actions" v-if="currentRecord && currentRecord.status === 2">
          <van-button block type="primary" @click="approve(currentRecord)">{{ $t('approveReview') }}</van-button>
          <van-button block plain type="danger" @click="reject(currentRecord)">{{ $t('rejectRequest') }}</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { Dialog, Toast } from '@/utils/vantFeedback'
import {
  adminAnnouncements,
  adminAnalytics,
  adminApproveChange,
  adminApproveRecord,
  adminBatches,
  adminChanges,
  adminDeleteUser,
  adminRecords,
  adminRejectChange,
  adminRejectRecord,
  adminSaveAnnouncement,
  adminSaveBatch,
  adminSaveUser,
  adminStats,
  adminUserProfile,
  adminUsers,
  getDict
} from '@/api'

export default {
  data() {
    return {
      active: 0,
      stats: {},
      records: [],
      changes: [],
      users: [],
      batches: [],
      announcements: [],
      userKeyword: '',
      recordKeyword: '',
      recordBatchId: '',
      recordBatchText: '全部',
      recordStatus: '',
      recordStatusText: '全部',
      changeKeyword: '',
      changeStatus: '',
      changeStatusText: '全部',
      userPopup: false,
      batchPopup: false,
      announcementPopup: false,
      levelPicker: false,
      rolePicker: false,
      recordStatusPicker: false,
      recordBatchPicker: false,
      changeStatusPicker: false,
      analyticsPicker: false,
      analyticsPickerTitle: '',
      analyticsField: '',
      analyticsColumns: [],
      profilePopup: false,
      currentRecord: null,
      profile: { user: {}, work: [], study: [], records: [] },
      userForm: {},
      batchForm: {},
      announcementForm: {},
      analyticsFilters: { college: '', highestEdu: '', politics: '', campus: '' },
      filterOptions: { college: ['全部'], highestEdu: ['全部'], politics: ['全部'], campus: ['全部'] },
      analytics: {},
      fallbackOptions: {
        college: ['A学院', 'B学院', '城市学院', '信息工程学院', '马克思主义学院', '学生工作部'],
        highestEdu: ['本科', '硕士研究生', '博士研究生', '研究生教育'],
        politics: ['中共党员', '中共预备党员', '共青团员', '群众', '民主党派'],
        campus: ['主校区', '南校区', '东校区', '西校区']
      }
    }
  },
  created() {
    this.loadAll()
  },
  computed: {
    recordStatusDisplay() {
      return this.recordStatus === '' ? this.$t('all') : this.statusText(this.recordStatus)
    },
    changeStatusDisplay() {
      return this.changeStatus === '' ? this.$t('all') : this.changeText(this.changeStatus)
    },
    recordBatchDisplay() {
      if (!this.recordBatchId) return this.$t('allBatches')
      const batch = this.batches.find(item => String(item.id) === String(this.recordBatchId))
      return batch ? this.$d(batch.batchName) : this.$t('allBatches')
    },
    recordBatchColumns() {
      return [this.option(this.$t('allBatches'), '')].concat(this.batches.map(item => this.option(this.$d(item.batchName), item.id)))
    },
    levelColumnsI18n() {
      return [
        this.option(this.$t('normal'), 'info'),
        this.option(this.$t('reminder'), 'warn'),
        this.option(this.$t('urgent'), 'urgent')
      ]
    },
    roleColumnsI18n() {
      return [
        this.option(this.$t('counselor'), 'COUNSELOR'),
        this.option(this.$t('admin'), 'ADMIN')
      ]
    },
    recordStatusColumnsI18n() {
      return [
        this.option(this.$t('all'), ''),
        this.option(this.$t('notFilled'), 1),
        this.option(this.$t('reviewing'), 2),
        this.option(this.$t('approved'), 3),
        this.option(this.$t('rejectedStatus'), 4)
      ]
    },
    changeStatusColumnsI18n() {
      return [
        this.option(this.$t('all'), ''),
        this.option(this.$t('reviewing'), 1),
        this.option(this.$t('passed'), 2),
        this.option(this.$t('rejectedStatus'), 3)
      ]
    }
  },
  methods: {
    async loadAll() {
      await Promise.all([this.loadStats(), this.loadUsers(), this.loadBatches(), this.loadAnnouncements()])
      await this.loadFilterOptions()
      await Promise.all([this.loadRecords(), this.loadChanges(), this.loadAnalytics()])
    },
    async loadStats() {
      const res = await adminStats()
      this.stats = res.data || {}
    },
    async loadRecords() {
      const res = await adminRecords({
        keyword: this.recordKeyword,
        status: this.recordStatus || undefined,
        batchId: this.recordBatchId || undefined
      })
      this.records = res.data || []
    },
    async loadChanges() {
      const res = await adminChanges({
        keyword: this.changeKeyword,
        status: this.changeStatus || undefined
      })
      this.changes = res.data || []
    },
    async loadAnalytics() {
      const res = await adminAnalytics(this.analyticsFilters)
      this.analytics = res.data || {}
    },
    async loadUsers() {
      const res = await adminUsers({ keyword: this.userKeyword, size: 50 })
      this.users = res.data?.list || []
    },
    async loadBatches() {
      const res = await adminBatches()
      this.batches = res.data || []
    },
    option(text, value) {
      return { text, value }
    },
    uniqueOptions(...groups) {
      return [...new Set(groups.flat().filter(Boolean).map(item => String(item).trim()).filter(Boolean))]
    },
    dictValues(res) {
      return (res?.data || []).map(item => item.value || item.label).filter(Boolean)
    },
    async loadFilterOptions() {
      const [college, edu, politic] = await Promise.all([
        getDict('college'),
        getDict('edu'),
        getDict('politic')
      ])
      const userRows = this.users || []
      const userColleges = userRows.map(item => item.college).filter(Boolean)
      const userEdu = userRows.map(item => item.highestEdu).filter(Boolean)
      const userPolitics = userRows.map(item => item.politics).filter(Boolean)
      const campus = userRows.map(item => item.campus).filter(Boolean)
      this.filterOptions = {
        college: ['全部'].concat(this.uniqueOptions(this.dictValues(college), userColleges, this.fallbackOptions.college)),
        highestEdu: ['全部'].concat(this.uniqueOptions(this.dictValues(edu), userEdu, this.fallbackOptions.highestEdu)),
        politics: ['全部'].concat(this.uniqueOptions(this.dictValues(politic), userPolitics, this.fallbackOptions.politics)),
        campus: ['全部'].concat(this.uniqueOptions(campus, this.fallbackOptions.campus))
      }
    },
    async loadAnnouncements() {
      const res = await adminAnnouncements()
      this.announcements = res.data || []
    },
    statusText(status) {
      return ({ 1: this.$t('notFilled'), 2: this.$t('reviewing'), 3: this.$t('approved'), 4: this.$t('rejectedStatus') })[status] || this.$t('unknown')
    },
    statusValue(text) {
      return ({
        [this.$t('all')]: '',
        [this.$t('notFilled')]: 1,
        [this.$t('reviewing')]: 2,
        [this.$t('approved')]: 3,
        [this.$t('rejectedStatus')]: 4
      })[text]
    },
    changeText(status) {
      return ({ 1: this.$t('reviewing'), 2: this.$t('passed'), 3: this.$t('rejectedStatus') })[status] || this.$t('unknown')
    },
    changeValue(text) {
      return ({
        [this.$t('all')]: '',
        [this.$t('reviewing')]: 1,
        [this.$t('passed')]: 2,
        [this.$t('rejectedStatus')]: 3
      })[text]
    },
    roleText(role) {
      return ({ ADMIN: this.$t('admin'), COUNSELOR: this.$t('counselor') })[role] || this.$t('unknown')
    },
    roleValue(text) {
      return ({ [this.$t('admin')]: 'ADMIN', [this.$t('counselor')]: 'COUNSELOR' })[text] || 'COUNSELOR'
    },
    ratio(value, total) {
      if (!total) {
        return '0%'
      }
      return `${Math.max(8, Math.round((Number(value) / Number(total)) * 100))}%`
    },
    levelText(level) {
      return ({ info: this.$t('normal'), warn: this.$t('reminder'), urgent: this.$t('urgent') })[level] || this.$t('normal')
    },
    levelValue(text) {
      return ({ [this.$t('normal')]: 'info', [this.$t('reminder')]: 'warn', [this.$t('urgent')]: 'urgent' })[text] || 'info'
    },
    filterDisplay(field) {
      const value = this.analyticsFilters[field]
      return value ? this.$d(value) : this.$t('all')
    },
    openUser(item) {
      const form = item ? { ...item } : { role: 'COUNSELOR', password: '123456' }
      this.userForm = form
      this.userPopup = true
    },
    pickerValue(value) {
      if (value && value.selectedOptions && value.selectedOptions.length) {
        const option = value.selectedOptions[0]
        return option.value
      }
      if (value && Array.isArray(value.selectedValues)) {
        return value.selectedValues[0]
      }
      return value
    },
    confirmRole(value) {
      value = this.pickerValue(value)
      this.userForm.role = value || 'COUNSELOR'
      this.rolePicker = false
    },
    async saveUser() {
      await adminSaveUser(this.userForm)
      Toast.success(this.$t('saved'))
      this.userPopup = false
      await Promise.all([this.loadUsers(), this.loadStats()])
      this.loadFilterOptions()
    },
    async deleteUser(item) {
      if (!item || !item.id) return
      const currentId = Number(sessionStorage.getItem('userId') || localStorage.getItem('userId') || 0)
      if (currentId && Number(item.id) === currentId) {
        Toast(this.$t('cannotDeleteSelf'))
        return
      }
      await Dialog.confirm({
        title: this.$t('deleteUser'),
        message: this.$t('deleteUserConfirm'),
        confirmButtonText: this.$t('delete'),
        cancelButtonText: this.$t('close')
      })
      await adminDeleteUser(item.id)
      Toast.success(this.$t('deleteSuccess'))
      await Promise.all([this.loadUsers(), this.loadStats(), this.loadRecords(), this.loadChanges(), this.loadAnalytics()])
      this.loadFilterOptions()
    },
    openBatch(item) {
      this.batchForm = item ? { ...item } : { isOpen: 1 }
      this.batchPopup = true
    },
    async saveBatch() {
      await adminSaveBatch(this.batchForm)
      Toast.success(this.$t('saved'))
      this.batchPopup = false
      this.loadBatches()
      this.loadStats()
    },
    openAnnouncement(item) {
      const form = item ? { ...item } : { level: 'info', isTop: 0 }
      this.announcementForm = form
      this.announcementPopup = true
    },
    confirmLevel(value) {
      value = this.pickerValue(value)
      this.announcementForm.level = value || 'info'
      this.levelPicker = false
    },
    confirmRecordStatus(value) {
      value = this.pickerValue(value)
      this.recordStatus = value
      this.recordStatusPicker = false
      this.loadRecords()
    },
    confirmRecordBatch(value) {
      value = this.pickerValue(value)
      this.recordBatchId = value || ''
      this.recordBatchPicker = false
      this.loadRecords()
    },
    confirmChangeStatus(value) {
      value = this.pickerValue(value)
      this.changeStatus = value
      this.changeStatusPicker = false
      this.loadChanges()
    },
    openAnalyticsPicker(field) {
      const titleMap = {
        college: this.$t('filterByCollege'),
        highestEdu: this.$t('filterByEdu'),
        politics: this.$t('filterByPolitics'),
        campus: this.$t('filterByCampus')
      }
      this.analyticsField = field
      this.analyticsPickerTitle = titleMap[field]
      this.analyticsColumns = (this.filterOptions[field] || ['全部']).map(item => {
        return item === '全部' ? this.option(this.$t('all'), '') : this.option(this.$d(item), item)
      })
      this.analyticsPicker = true
    },
    confirmAnalyticsFilter(value) {
      value = this.pickerValue(value)
      this.analyticsFilters[this.analyticsField] = value || ''
      this.analyticsPicker = false
      this.loadAnalytics()
    },
    clearRecordFilters() {
      this.recordKeyword = ''
      this.recordBatchId = ''
      this.recordBatchText = this.$t('allBatches')
      this.recordStatus = ''
      this.recordStatusText = '全部'
      this.loadRecords()
    },
    clearAnalyticsFilters() {
      this.analyticsFilters = { college: '', highestEdu: '', politics: '', campus: '' }
      this.loadAnalytics()
    },
    async saveAnnouncement() {
      await adminSaveAnnouncement(this.announcementForm)
      Toast.success(this.$t('saved'))
      this.announcementPopup = false
      this.loadAnnouncements()
    },
    async approve(item) {
      await adminApproveRecord(item.id)
      Toast.success(this.$t('approvedToast'))
      this.profilePopup = false
      this.loadRecords()
      this.loadStats()
    },
    async reject(item) {
      await adminRejectRecord(item.id, { rejectReason: this.$t('infoIncompleteReason') })
      Toast.success(this.$t('rejectedToast'))
      this.profilePopup = false
      this.loadRecords()
      this.loadStats()
    },
    async approveChange(item) {
      await adminApproveChange(item.id)
      Toast.success(this.$t('changeApprovedToast'))
      this.loadChanges()
      this.loadStats()
    },
    async rejectChange(item) {
      await adminRejectChange(item.id, { rejectReason: this.$t('changeIncompleteReason') })
      Toast.success(this.$t('changeRejectedToast'))
      this.loadChanges()
      this.loadStats()
    },
    async viewProfile(item) {
      this.currentRecord = item
      const res = await adminUserProfile(item.userId)
      this.profile = {
        user: res.data?.user || {},
        work: res.data?.work || [],
        study: res.data?.study || [],
        records: res.data?.records || []
      }
      this.profilePopup = true
    },
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('role')
      sessionStorage.removeItem('userId')
      this.$router.replace('/login')
    }
  }
}
</script>

<style scoped>
.admin-page {
  max-width: 1180px;
  margin: 0 auto;
}

h2 {
  margin: 0;
  font-size: 17px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 12px;
}

.admin-head-actions {
  display: inline-flex;
  gap: 8px;
}

.metric {
  padding: 16px 12px;
  border: 1px solid #d9e4dc;
  border-radius: 18px;
  background: #fff;
  text-align: center;
  box-shadow: 0 10px 24px rgba(20, 67, 56, 0.06);
}

.metric strong {
  display: block;
  color: #16735f;
  font-size: 22px;
}

.metric span {
  color: #667085;
  font-size: 12px;
}

.metric.danger strong {
  color: #c24131;
}

.actions-inline {
  display: inline-flex;
  gap: 6px;
}

.filter-panel {
  display: grid;
  grid-template-columns: minmax(220px, 1.4fr) minmax(180px, 0.8fr) minmax(220px, 1fr) auto;
  gap: 8px;
  align-items: center;
  margin-bottom: 10px;
}

.stats-filter {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.filter-panel .van-field,
.stats-filter .van-field {
  min-width: 0;
  border-radius: 12px;
  background: #f8fbf9;
}

.filter-panel .van-field__label {
  flex: 0 0 76px;
}

.filter-panel .van-field__control {
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-card {
  display: grid;
  grid-template-columns: 54px 1fr 18px;
  gap: 12px;
  align-items: center;
  padding: 12px 4px;
  border-bottom: 1px solid #eef2ef;
}

.user-card img,
.user-avatar {
  width: 54px;
  height: 54px;
  border-radius: 16px;
}

.user-card img {
  object-fit: cover;
}

.user-avatar {
  display: grid;
  place-items: center;
  color: #fff;
  background: linear-gradient(135deg, #0d7a63, #c87822);
  font-size: 22px;
  font-weight: 800;
}

.user-main {
  min-width: 0;
}

.user-main strong,
.user-main span,
.user-main small {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-main span {
  margin-top: 4px;
  color: #667085;
}

.user-main small {
  margin-top: 4px;
  color: #8a9692;
}

.analytics-summary {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin: 12px 0;
}

.analytics-summary div,
.mini-chart {
  border: 1px solid #d9e4dc;
  border-radius: 18px;
  background: #f8fbf9;
}

.analytics-summary div {
  padding: 14px;
  text-align: center;
}

.analytics-summary strong {
  display: block;
  color: #16735f;
  font-size: 24px;
}

.analytics-summary span {
  color: #667085;
  font-size: 12px;
}

.analytics-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.mini-chart {
  padding: 12px;
}

.mini-chart h3 {
  margin: 0 0 10px;
  font-size: 15px;
}

.bar-row {
  display: grid;
  grid-template-columns: 86px 1fr 34px;
  gap: 8px;
  align-items: center;
  margin: 8px 0;
  color: #45514d;
  font-size: 12px;
}

.bar-row span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.bar-row i {
  display: block;
  height: 8px;
  border-radius: 999px;
  background: linear-gradient(90deg, #16735f, #d7802f);
}

.bar-row strong {
  text-align: right;
  color: #172b26;
}

.popup-body {
  padding: 18px 14px 24px;
}

.profile-popup {
  width: min(720px, 100vw);
  height: 100%;
}

.profile-body {
  height: 100%;
  overflow-y: auto;
  background: #f4f7f3;
  contain: content;
  -webkit-overflow-scrolling: touch;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 12px;
  padding: 14px;
  border: 1px solid #d9e4dc;
  border-radius: 18px;
  background: #fff;
}

.profile-head h3,
.detail-section h3 {
  margin: 0;
}

.profile-head p {
  margin: 6px 0 0;
  color: #667085;
}

.avatar {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(135deg, #0f5d4d, #16735f 68%, #d8892d);
  font-size: 24px;
  font-weight: 800;
}

.detail-section {
  margin: 12px;
  padding: 14px;
  border: 1px solid #d9e4dc;
  border-radius: 18px;
  background: #fff;
}

.kv-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 12px;
}

.kv-grid div {
  padding: 10px;
  border-radius: 12px;
  background: #f8fbf9;
}

.kv-grid span {
  display: block;
  color: #667085;
  font-size: 12px;
}

.kv-grid strong {
  display: block;
  margin-top: 4px;
  color: #172b26;
}

.profile-photo {
  display: block;
  width: min(180px, 100%);
  margin-top: 12px;
  border-radius: 16px;
  border: 1px solid #d9e4dc;
  background: #f8fbf9;
}

.profile-actions {
  display: grid;
  gap: 10px;
  margin: 12px;
  padding-bottom: 16px;
}

@media (max-width: 640px) {
  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .kv-grid {
    grid-template-columns: 1fr;
  }

  .filter-panel,
  .stats-filter,
  .analytics-grid {
    grid-template-columns: 1fr;
  }

  .filter-panel .van-field__label {
    flex-basis: 88px;
  }

  .actions-inline {
    flex-direction: column;
  }
}
</style>

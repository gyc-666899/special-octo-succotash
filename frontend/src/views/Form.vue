<template>
  <div class="page">
    <van-nav-bar :title="$t('formTitle')" left-arrow @click-left="$router.back()" />
    <van-notice-bar v-if="record.status === 4" color="#c24131" background="#fff0ed" :text="$d(record.rejectReason) || $t('rejectedNotice')" />
    <van-notice-bar v-if="readonly" color="#16735f" background="#edf7f3" :text="$t('readonlyNotice')" />

    <SectionAnchor :items="formSections" :aria-label="$t('formTitle')" />

    <section class="ai-strip" @click="$router.push('/ai')">
      <div>
        <strong>{{ $t('aiCheck') }}：{{ aiReport.score || 0 }} {{ $t('point') }}</strong>
        <p>{{ firstSuggestion }}</p>
      </div>
      <van-icon name="arrow" />
    </section>

    <section id="form-base-info" class="card form-section">
      <h2>{{ $t('baseInfo') }}</h2>
      <div class="upload-grid">
        <div>
          <div class="upload-title">{{ $t('photo') }}</div>
          <van-uploader v-model="certFiles" :max-count="1" :disabled="readonly" :preview-options="uploadPreviewOptions" :before-read="beforeImageRead" :after-read="afterCertRead" :before-delete="removeCertImage" />
        </div>
        <div>
          <div class="upload-title">{{ $t('lifePhoto') }}</div>
          <van-uploader v-model="lifeFiles" multiple :max-count="5" :disabled="readonly" :preview-options="uploadPreviewOptions" :before-read="beforeImageRead" :after-read="afterLifeRead" :before-delete="removeLifeImage" />
        </div>
      </div>
      <van-form>
        <van-field v-model="user.name" :label="$t('name')" :disabled="readonly" />
        <van-field :model-value="$d(user.gender)" :label="$t('gender')" readonly clickable right-icon="arrow" :disabled="readonly" @click="openPicker('gender')" />
        <van-field :model-value="$d(user.college)" :label="$t('college')" readonly clickable right-icon="arrow" :disabled="readonly" @click="openPicker('college')" />
        <van-field :model-value="$d(user.politics)" :label="$t('politics')" readonly clickable right-icon="arrow" :disabled="readonly" @click="openPicker('politic')" />
        <van-field :model-value="$d(user.highestEdu)" :label="$t('highestEdu')" readonly clickable right-icon="arrow" :disabled="readonly" @click="openPicker('edu')" />
        <van-field :model-value="$d(user.campus)" :label="$t('campus')" readonly clickable right-icon="arrow" :disabled="readonly" @click="openPicker('campus')" />
        <van-field v-model="user.officeAddr" :label="$t('officeAddr')" :disabled="readonly" />
        <van-field v-model="user.phone" :label="$t('phone')" :disabled="readonly" />
        <van-field v-model="user.email" :label="$t('email')" :disabled="readonly" />
        <van-field v-model.number="user.age" type="number" :label="$t('age')" :disabled="readonly" />
      </van-form>
    </section>

    <section id="form-work-exp" class="card form-section">
      <div class="row">
        <h2>{{ $t('workExp') }}</h2>
        <van-button size="mini" type="primary" :disabled="readonly" @click="openWork()">{{ $t('add') }}</van-button>
      </div>
      <van-empty v-if="work.length === 0" :description="$t('noWorkExp')" />
      <van-cell v-for="item in work" :key="item.id" :title="$d(item.unit)" :label="`${item.startDate || ''} - ${item.endDate || $t('current')} · ${$d(item.workType) || ''}`" is-link @click="openWork(item)">
        <template #right-icon>
          <van-icon v-if="!readonly" name="delete-o" @click.stop="removeWork(item)" />
        </template>
      </van-cell>
    </section>

    <section id="form-study-exp" class="card form-section">
      <div class="row">
        <h2>{{ $t('studyExp') }}</h2>
        <van-button size="mini" type="primary" :disabled="readonly" @click="openStudy()">{{ $t('add') }}</van-button>
      </div>
      <van-empty v-if="study.length === 0" :description="$t('noStudyExp')" />
      <van-cell v-for="item in study" :key="item.id" :title="$d(item.school)" :label="`${$d(item.eduType) || ''} · ${$d(item.major) || ''}`" is-link @click="openStudy(item)">
        <template #right-icon>
          <van-icon v-if="!readonly" name="delete-o" @click.stop="removeStudy(item)" />
        </template>
      </van-cell>
    </section>

    <div class="actions">
      <van-button block plain type="primary" :disabled="readonly" @click="saveInfo">{{ $t('saveInfo') }}</van-button>
      <van-button block type="primary" :disabled="readonly" @click="submit">{{ $t('submitReview') }}</van-button>
      <van-button v-if="readonly" block plain type="danger" @click="cancel">{{ $t('cancelRequest') }}</van-button>
    </div>

    <van-popup v-model:show="showWork" round position="bottom">
      <div class="popup-body">
        <h3>{{ $t('workExp') }}</h3>
        <van-field v-model="workForm.unit" :label="$t('unit')" />
        <van-field v-model="workForm.startDate" :label="$t('startDate')" placeholder="YYYY-MM-DD" />
        <van-field v-model="workForm.endDate" :label="$t('endDate')" placeholder="YYYY-MM-DD" />
        <van-field v-model="workForm.workType" :label="$t('workType')" />
        <van-field v-model="workForm.studentType" :label="$t('studentType')" />
        <van-field v-model="workForm.studentCount" type="number" :label="$t('studentCount')" />
        <van-field v-model="workForm.grade" :label="$t('grade')" />
        <van-button block type="primary" @click="saveWork">{{ $t('save') }}</van-button>
      </div>
    </van-popup>

    <van-popup v-model:show="showStudy" round position="bottom">
      <div class="popup-body">
        <h3>{{ $t('studyExp') }}</h3>
        <van-field v-model="studyForm.eduType" :label="$t('eduType')" />
        <van-field v-model="studyForm.school" :label="$t('school')" />
        <van-field v-model="studyForm.major" :label="$t('major')" />
        <van-field v-model="studyForm.inDate" :label="$t('inDate')" placeholder="YYYY-MM-DD" />
        <van-field v-model="studyForm.outDate" :label="$t('outDate')" placeholder="YYYY-MM-DD" />
        <van-button block type="primary" @click="saveStudy">{{ $t('save') }}</van-button>
      </div>
    </van-popup>

    <van-popup v-model:show="picker.show" round position="bottom">
      <van-picker
        show-toolbar
        :title="picker.title"
        :columns="picker.columns"
        @cancel="picker.show = false"
        @confirm="confirmPicker"
      />
    </van-popup>
  </div>
</template>

<script>
import { Toast } from '@/utils/vantFeedback'
import { addStudy, addWork, cancelBatch, deleteStudy, deleteWork, getAiProfileReport, getBatchRecord, getDict, getExpList, getMe, saveMe, submitBatch, updateStudy, updateWork, uploadFile } from '@/api'
import SectionAnchor from '@/components/SectionAnchor.vue'

export default {
  components: { SectionAnchor },
  data() {
    return {
      user: {},
      record: {},
      work: [],
      study: [],
      certFiles: [],
      lifeFiles: [],
      uploadPreviewOptions: {
        closeable: true,
        closeIcon: 'cross',
        closeIconPosition: 'top-right',
        closeOnClickImage: true,
        closeOnClickOverlay: true
      },
      aiReport: {},
      showWork: false,
      showStudy: false,
      workForm: {},
      studyForm: {},
      dicts: {
        gender: [{ label: '男', value: '男' }, { label: '女', value: '女' }],
        college: [],
        politic: [],
        edu: [],
        campus: []
      },
      fallbackOptions: {
        college: ['A学院', 'B学院', '城市学院', '信息工程学院', '马克思主义学院', '学生工作部'],
        politic: ['中共党员', '中共预备党员', '共青团员', '群众', '民主党派'],
        edu: ['本科', '硕士研究生', '博士研究生', '研究生教育'],
        campus: ['主校区', '南校区', '东校区', '西校区']
      },
      picker: {
        show: false,
        title: '',
        field: '',
        columns: []
      }
    }
  },
  computed: {
    formSections() {
      return [
        { id: 'form-base-info', label: this.$t('baseInfo') },
        { id: 'form-work-exp', label: this.$t('workExp') },
        { id: 'form-study-exp', label: this.$t('studyExp') }
      ]
    },
    batchId() {
      return this.$route.query.batchId
    },
    readonly() {
      return this.record.status === 2
    },
    firstSuggestion() {
      return this.aiReport.suggestions && this.aiReport.suggestions.length
        ? this.$d(this.aiReport.suggestions[0])
        : this.$t('aiDefaultSuggestion')
    }
  },
  created() {
    this.load()
    this.loadDicts()
    this.loadAiReport().catch(() => {})
  },
  methods: {
    async loadDicts() {
      const [college, politic, edu, campus] = await Promise.all([
        getDict('college'),
        getDict('politic'),
        getDict('edu'),
        getDict('campus')
      ])
      this.dicts.college = this.withFallback(college.data, 'college')
      this.dicts.politic = this.withFallback(politic.data, 'politic')
      this.dicts.edu = this.withFallback(edu.data, 'edu')
      this.dicts.campus = this.withFallback(campus.data, 'campus')
    },
    async load() {
      const [me, record, exp] = await Promise.all([
        getMe(),
        getBatchRecord(this.batchId),
        getExpList()
      ])
      this.user = me.data
      this.record = record.data
      this.work = exp.data.work
      this.study = exp.data.study
      this.certFiles = this.user.certImg ? [{ url: this.user.certImg }] : []
      this.lifeFiles = this.user.lifeImgs ? this.user.lifeImgs.split(',').filter(Boolean).map(url => ({ url })) : []
    },
    async loadAiReport() {
      const ai = await getAiProfileReport()
      this.aiReport = ai.data || {}
    },
    withFallback(data, type) {
      const values = (data || []).map(item => item.value || item.label).filter(Boolean)
      const merged = [...new Set(values.concat(this.fallbackOptions[type] || []))]
      return merged.map(item => ({ label: item, value: item }))
    },
    option(text, value) {
      return { text, value }
    },
    async saveInfo() {
      this.syncImages()
      await saveMe(this.user)
      Toast.success(this.$t('saved'))
    },
    async submit() {
      this.syncImages()
      await saveMe(this.user)
      await submitBatch(this.batchId)
      Toast.success(this.$t('submittedReview'))
      this.load()
    },
    async cancel() {
      await cancelBatch(this.batchId)
      Toast.success(this.$t('canceled'))
      this.load()
    },
    openWork(item) {
      if (this.readonly) return
      this.workForm = item ? { ...item } : {}
      this.showWork = true
    },
    openStudy(item) {
      if (this.readonly) return
      this.studyForm = item ? { ...item } : {}
      this.showStudy = true
    },
    openPicker(type) {
      if (this.readonly) return
      const fieldMap = {
        gender: 'gender',
        college: 'college',
        politic: 'politics',
        edu: 'highestEdu',
        campus: 'campus'
      }
      const titleMap = {
        gender: this.$t('gender'),
        college: this.$t('college'),
        politic: this.$t('politics'),
        edu: this.$t('highestEdu'),
        campus: this.$t('campus')
      }
      this.picker = {
        show: true,
        title: titleMap[type],
        type,
        field: fieldMap[type],
        columns: (this.dicts[type] || []).map(item => this.option(this.$d(item.label), item.value || item.label))
      }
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
    confirmPicker(value) {
      value = this.pickerValue(value)
      this.user[this.picker.field] = value
      this.picker.show = false
    },
    async saveWork() {
      if (!this.workForm.unit) {
        Toast(this.$t('unitRequired'))
        return
      }
      if (this.workForm.id) {
        await updateWork(this.workForm.id, this.workForm)
      } else {
        await addWork(this.workForm)
      }
      this.showWork = false
      this.load()
    },
    async saveStudy() {
      if (!this.studyForm.school) {
        Toast(this.$t('schoolRequired'))
        return
      }
      if (this.studyForm.id) {
        await updateStudy(this.studyForm.id, this.studyForm)
      } else {
        await addStudy(this.studyForm)
      }
      this.showStudy = false
      this.load()
    },
    async afterCertRead(file) {
      file.status = 'uploading'
      file.message = this.$t('uploading')
      try {
        const url = await this.uploadImage(file)
        this.user.certImg = url
        this.certFiles = [{ url, status: 'done' }]
      } catch (error) {
        this.certFiles = []
        Toast.fail(this.$t('uploadFailed'))
      }
    },
    removeCertImage() {
      this.user.certImg = ''
      this.certFiles = []
      return true
    },
    async afterLifeRead(file) {
      const files = Array.isArray(file) ? file : [file]
      for (const item of files) {
        item.status = 'uploading'
        item.message = this.$t('uploading')
        try {
          const url = await this.uploadImage(item)
          item.url = url
          item.status = 'done'
          item.message = ''
        } catch (error) {
          item.status = 'failed'
          item.message = this.$t('uploadFailed')
          this.lifeFiles = this.lifeFiles.filter(existing => existing !== item)
          Toast.fail(this.$t('uploadFailed'))
        }
      }
      this.user.lifeImgs = this.lifeFiles.map(item => item.url).filter(Boolean).join(',')
    },
    removeLifeImage(file) {
      this.lifeFiles = this.lifeFiles.filter(item => item.url !== file.url)
      this.syncImages()
      return true
    },
    syncImages() {
      this.user.certImg = this.certFiles[0]?.url || this.user.certImg || ''
      this.user.lifeImgs = this.lifeFiles.map(item => item.url).filter(Boolean).join(',')
    },
    async uploadImage(file) {
      const form = new FormData()
      form.append('file', file.file)
      const res = await uploadFile(form)
      return res.data.url
    },
    beforeImageRead(file) {
      const files = Array.isArray(file) ? file : [file]
      const allowedTypes = ['image/jpeg', 'image/png', 'image/webp', 'image/gif', 'image/bmp']
      const allowedExt = /\.(jpe?g|png|webp|gif|bmp)$/i
      for (const item of files) {
        const typeOk = allowedTypes.includes((item.type || '').toLowerCase())
        const extOk = allowedExt.test(item.name || '')
        if (!typeOk && !extOk) {
          Toast.fail(this.$t('uploadImageOnly'))
          return false
        }
        if (item.size > 10 * 1024 * 1024) {
          Toast.fail(this.$t('uploadImageSize'))
          return false
        }
      }
      return true
    },
    async removeWork(item) {
      await deleteWork(item.id)
      this.load()
    },
    async removeStudy(item) {
      await deleteStudy(item.id)
      this.load()
    }
  }
}
</script>

<style scoped>
h2 {
  margin: 0 0 10px;
  font-size: 17px;
  color: #10231e;
}

.form-section {
  scroll-margin-top: 74px;
}

.actions {
  display: grid;
  gap: 10px;
  margin: 14px 0;
}

.ai-strip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin: 12px 0;
  padding: 14px;
  border-radius: 20px;
  color: #fff;
  background:
    radial-gradient(circle at 92% 8%, rgba(255, 255, 255, 0.2), transparent 26%),
    linear-gradient(135deg, #102f29, #16735f 64%, #d8892d);
  box-shadow: 0 12px 28px rgba(22, 115, 95, 0.16);
}

.ai-strip p {
  margin: 4px 0 0;
  font-size: 12px;
  opacity: 0.92;
}

.upload-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 12px;
}

.upload-title {
  margin-bottom: 8px;
  color: #667085;
  font-size: 13px;
  font-weight: 700;
}

.popup-body {
  padding: 18px 14px 24px;
}

:deep(.van-uploader__upload),
:deep(.van-uploader__preview-image) {
  border-radius: 16px;
  background: #f4f8f6;
}

:deep(.van-uploader__upload) {
  border: 1px dashed rgba(22, 115, 95, 0.32);
}

:deep(.van-cell) {
  border-radius: 14px;
}

@media (min-width: 860px) {
  .upload-grid {
    grid-template-columns: 280px 1fr;
  }

  .actions {
    grid-template-columns: 1fr 1.2fr;
  }

  .actions .van-button:last-child:nth-child(3) {
    grid-column: 1 / -1;
  }
}
</style>

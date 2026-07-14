<template>
  <div class="page record-page">
    <section class="record-hero">
      <div>
        <span>{{ $t('recordOverview') }}</span>
        <strong>{{ totalCount }}</strong>
      </div>
      <div class="hero-mini">
        <b>{{ pendingCount }}</b>
        <small>{{ $t('pendingCount') }}</small>
      </div>
      <div class="hero-mini">
        <b>{{ rejectedCount }}</b>
        <small>{{ $t('rejectedCount') }}</small>
      </div>
    </section>

    <van-tabs v-model="active" color="#16735f">
      <van-tab :title="$t('batchRecords')">
        <div class="filter-chips">
          <button :class="{ active: statusFilter === '' }" @click="statusFilter = ''">{{ $t('all') }}</button>
          <button :class="{ active: statusFilter === 2 }" @click="statusFilter = 2">{{ $t('reviewing') }}</button>
          <button :class="{ active: statusFilter === 3 }" @click="statusFilter = 3">{{ $t('approved') }}</button>
          <button :class="{ active: statusFilter === 4 }" @click="statusFilter = 4">{{ $t('rejectedStatus') }}</button>
        </div>

        <div class="record-list">
          <article
            v-for="item in filteredBatchRecords"
            :key="item.id"
            class="record-card"
            @click="toggle(`batch-${item.id}`)"
          >
            <div class="row">
              <strong>{{ $t('batches') }} #{{ item.batchId }}</strong>
              <span :class="['tag', statusClass(item.status)]">{{ statusText(item.status) }}</span>
            </div>
            <p class="subtle">{{ $t('submitTime') }}: {{ item.submitTime || $t('notSubmitted') }}</p>
            <div v-if="expanded === `batch-${item.id}`" class="record-detail">
              <p>ID: {{ item.id }}</p>
              <p>{{ $t('status') }}: {{ statusText(item.status) }}</p>
              <p v-if="item.rejectReason" class="reject">{{ $d(item.rejectReason) }}</p>
            </div>
          </article>
        </div>

        <van-empty v-if="filteredBatchRecords.length === 0" :description="$t('noBatchRecords')" />
      </van-tab>

      <van-tab :title="$t('changeRecords')">
        <div class="filter-chips">
          <button :class="{ active: changeFilter === '' }" @click="changeFilter = ''">{{ $t('all') }}</button>
          <button :class="{ active: changeFilter === 1 }" @click="changeFilter = 1">{{ $t('reviewing') }}</button>
          <button :class="{ active: changeFilter === 2 }" @click="changeFilter = 2">{{ $t('passed') }}</button>
          <button :class="{ active: changeFilter === 3 }" @click="changeFilter = 3">{{ $t('rejectedStatus') }}</button>
        </div>

        <div class="record-list">
          <article
            v-for="item in filteredChanges"
            :key="item.id"
            class="record-card change-card"
            @click="toggle(`change-${item.id}`)"
          >
            <div class="row">
              <strong>{{ $t('changeRequest') }} #{{ item.id }}</strong>
              <span :class="['tag', item.status === 3 ? 'danger' : item.status === 2 ? '' : 'warn']">
                {{ changeText(item.status) }}
              </span>
            </div>
            <p class="subtle">{{ item.createTime }}</p>
            <p class="change-summary">{{ formatChange(item.changeContent) }}</p>
            <div v-if="expanded === `change-${item.id}`" class="record-detail">
              <p>{{ $t('status') }}: {{ changeText(item.status) }}</p>
              <p v-if="item.rejectReason" class="reject">{{ $d(item.rejectReason) }}</p>
            </div>
          </article>
        </div>

        <van-empty v-if="filteredChanges.length === 0" :description="$t('noChangeRecords')" />
      </van-tab>
    </van-tabs>
  </div>
</template>

<script>
import { getBatchRecords, getChanges } from '@/api'

export default {
  data() {
    return {
      active: 0,
      batchRecords: [],
      changes: [],
      statusFilter: '',
      changeFilter: '',
      expanded: ''
    }
  },
  computed: {
    filteredBatchRecords() {
      return this.statusFilter === '' ? this.batchRecords : this.batchRecords.filter(item => item.status === this.statusFilter)
    },
    filteredChanges() {
      return this.changeFilter === '' ? this.changes : this.changes.filter(item => item.status === this.changeFilter)
    },
    totalCount() {
      return this.batchRecords.length + this.changes.length
    },
    pendingCount() {
      return this.batchRecords.filter(item => item.status === 2).length + this.changes.filter(item => item.status === 1).length
    },
    rejectedCount() {
      return this.batchRecords.filter(item => item.status === 4).length + this.changes.filter(item => item.status === 3).length
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const [records, changes] = await Promise.all([getBatchRecords(), getChanges()])
      this.batchRecords = records.data || []
      this.changes = changes.data || []
    },
    statusText(status) {
      return ({ 1: this.$t('notFilled'), 2: this.$t('reviewing'), 3: this.$t('approved'), 4: this.$t('rejectedStatus') })[status] || this.$t('unknown')
    },
    statusClass(status) {
      return status === 4 ? 'danger' : status === 2 ? 'warn' : ''
    },
    changeText(status) {
      return ({ 1: this.$t('reviewing'), 2: this.$t('passed'), 3: this.$t('rejectedStatus') })[status] || this.$t('unknown')
    },
    toggle(key) {
      this.expanded = this.expanded === key ? '' : key
    },
    formatChange(content) {
      if (!content) return '-'
      const text = String(content).trim()
      if (!text.startsWith('{')) {
        return this.$d(text)
      }
      try {
        const data = JSON.parse(text.replace(/＂/g, '"'))
        return Object.keys(data)
          .filter(key => key !== 'remark')
          .map(key => `${this.fieldText(key)}: ${data[key]}`)
          .join(' / ') || data.remark || text
      } catch (e) {
        return this.$d(text)
      }
    },
    fieldText(key) {
      const map = {
        phone: this.$t('phone'),
        email: this.$t('email'),
        age: this.$t('age'),
        campus: this.$t('campus'),
        officeAddr: this.$t('officeAddr'),
        highestEdu: this.$t('highestEdu')
      }
      return map[key] || key
    }
  }
}
</script>

<style scoped>
.record-page {
  background:
    radial-gradient(circle at 88% 2%, rgba(216, 137, 45, 0.14), transparent 230px),
    linear-gradient(180deg, rgba(22, 115, 95, 0.1), transparent 220px),
    #f3f6f4;
}

.record-hero {
  display: grid;
  grid-template-columns: 1fr 76px 76px;
  gap: 10px;
  margin-bottom: 12px;
  padding: 14px;
  border-radius: 18px;
  color: #fff;
  background:
    radial-gradient(circle at 92% 12%, rgba(255, 255, 255, 0.2), transparent 28%),
    linear-gradient(135deg, #102f29, #16735f 64%, #d8892d);
  box-shadow: 0 12px 28px rgba(22, 115, 95, 0.18);
}

.record-hero span,
.record-hero small {
  opacity: 0.85;
  font-size: 12px;
}

.record-hero strong {
  display: block;
  margin-top: 4px;
  font-size: 34px;
  line-height: 1;
}

.hero-mini {
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.16);
}

.hero-mini b {
  font-size: 20px;
}

.filter-chips {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
  margin: 10px 0;
}

.filter-chips button {
  height: 34px;
  border: 0;
  border-radius: 999px;
  background: #fff;
  color: #64748b;
  font-size: 12px;
}

.filter-chips button.active {
  color: #fff;
  background: linear-gradient(135deg, #0f5d4d, #16735f);
  box-shadow: 0 7px 16px rgba(22, 115, 95, 0.16);
}

.record-list {
  display: grid;
  gap: 10px;
}

.record-card {
  padding: 14px;
  border: 1px solid #d8e5de;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(20, 67, 56, 0.06);
}

.record-card strong {
  font-size: 17px;
}

.record-detail {
  margin-top: 10px;
  padding: 10px;
  border-radius: 12px;
  background: #eef7f3;
  color: #49625a;
}

.record-detail p {
  margin: 4px 0;
}

.change-summary {
  margin: 8px 0 0;
  color: #334155;
  line-height: 1.5;
}

.reject {
  color: #ff3b30;
}
</style>

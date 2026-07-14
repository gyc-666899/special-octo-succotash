<template>
  <div class="page announcements-page">
    <div class="topbar">
      <div>
        <h1 class="title">{{ $t('allAnnouncements') }}</h1>
        <div class="subtle">{{ $t('dragAnnouncementTip') }}</div>
      </div>
      <van-button size="small" type="primary" icon="replay" :loading="loading" @click="load">
        {{ $t('refresh') }}
      </van-button>
    </div>

    <section class="notice-hero">
      <strong>{{ notices.length }}</strong>
      <span>{{ $t('announcements') }}</span>
      <p>{{ $t('notificationCenter') }}</p>
    </section>

    <div v-if="notices.length" class="notice-list">
      <article
        v-for="item in notices"
        :key="item.id"
        :class="['notice-item', item.level]"
        tabindex="0"
        @click="open(item)"
        @keyup.enter="open(item)"
      >
        <div class="notice-row">
          <span>{{ levelText(item.level) }}</span>
          <small>{{ formatTime(item.publishTime) }}</small>
        </div>
        <strong>{{ $d(item.title) }}</strong>
        <p>{{ $d(item.content) }}</p>
      </article>
    </div>
    <van-empty v-else :description="$t('noAnnouncements')" />

    <van-popup v-model:show="detailVisible" round position="bottom" safe-area-inset-bottom>
      <div class="announcement-detail">
        <h3>{{ $t('announcementDetail') }}</h3>
        <span v-if="active.level" :class="['detail-level', active.level]">{{ levelText(active.level) }}</span>
        <strong>{{ $d(active.title) }}</strong>
        <small>{{ $t('publishTime') }}: {{ formatTime(active.publishTime) }}</small>
        <p>{{ $d(active.content) }}</p>
        <van-button block type="primary" @click="detailVisible = false">{{ $t('close') }}</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { getAnnouncements } from '@/api'

export default {
  data() {
    return {
      loading: false,
      notices: [],
      active: {},
      detailVisible: false
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const res = await getAnnouncements({ limit: 20 })
        this.notices = res.data || []
      } finally {
        this.loading = false
      }
    },
    open(item) {
      this.active = item || {}
      this.detailVisible = true
    },
    levelText(level) {
      return ({ urgent: this.$t('urgent'), warn: this.$t('reminder'), info: this.$t('normal') })[level] || this.$t('normal')
    },
    formatTime(value) {
      if (!value) return ''
      return String(value).replace('T', ' ').slice(0, 16)
    }
  }
}
</script>

<style scoped>
.announcements-page {
  background:
    radial-gradient(circle at 84% 0, rgba(216, 137, 45, 0.14), transparent 220px),
    linear-gradient(180deg, rgba(22, 115, 95, 0.1), transparent 210px),
    #f3f6f4;
}

.notice-hero {
  margin-bottom: 12px;
  padding: 16px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(135deg, #102f29, #16735f 66%, #d8892d);
  box-shadow: 0 14px 28px rgba(22, 115, 95, 0.18);
}

.notice-hero strong {
  margin-right: 6px;
  font-size: 34px;
}

.notice-hero p {
  margin: 6px 0 0;
  opacity: 0.86;
  font-size: 12px;
}

.notice-list {
  display: grid;
  gap: 10px;
}

.notice-item {
  padding: 14px;
  border: 1px solid #d8e5de;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 8px 18px rgba(18, 24, 38, 0.04);
}

.notice-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.notice-row span,
.detail-level {
  display: inline-flex;
  align-items: center;
  min-height: 22px;
  padding: 0 8px;
  border-radius: 999px;
  color: #0f6a57;
  background: #eaf6f1;
  font-size: 12px;
}

.notice-item.urgent .notice-row span,
.detail-level.urgent {
  color: #ff3b30;
  background: #fff0f0;
}

.notice-item.warn .notice-row span,
.detail-level.warn {
  color: #ff8c1a;
  background: #fff5e8;
}

.notice-row small,
.announcement-detail small {
  color: #7b8493;
  font-size: 11px;
}

.notice-item strong,
.announcement-detail strong {
  display: block;
  color: #121826;
  font-size: 15px;
  line-height: 1.4;
}

.notice-item p {
  display: -webkit-box;
  overflow: hidden;
  margin: 8px 0 0;
  color: #667085;
  font-size: 12px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.announcement-detail {
  padding: 18px 14px 24px;
  background: #fff;
}

.announcement-detail h3 {
  margin: 0 0 12px;
  font-size: 17px;
}

.announcement-detail p {
  margin: 12px 0 18px;
  color: #667085;
  font-size: 13px;
  line-height: 1.75;
}
</style>

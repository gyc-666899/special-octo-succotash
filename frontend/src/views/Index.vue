<template>
  <div class="page workspace-page">
    <div class="topbar">
      <div>
        <h1 class="title">{{ $t('workspaceTitle') }}</h1>
        <div class="subtle">{{ $t('workspaceSub') }}</div>
      </div>
    </div>

    <div class="operation-tip">
      <van-icon name="info-o" />
      <span>{{ $t('batchOperationTip') }}</span>
    </div>

    <section v-if="dashboardLoading" class="announcement-block">
      <div class="section-title">
        <strong>{{ $t('latestAnnouncements') }}</strong>
        <span>{{ $t('dragAnnouncementTip') }}</span>
      </div>
      <div class="announcement-rail">
        <article v-for="item in 2" :key="item" class="announcement-card skeleton-card">
          <i></i>
          <b></b>
          <em></em>
        </article>
      </div>
    </section>

    <section v-else-if="announcements.length" class="announcement-block">
      <div class="section-title">
        <strong>{{ $t('latestAnnouncements') }}</strong>
        <button class="more-link" type="button" @click="$router.push('/announcements')">
          {{ $t('viewMore') }}
          <van-icon name="arrow" />
        </button>
      </div>
      <div class="announcement-carousel">
        <button
          class="carousel-btn prev"
          type="button"
          :aria-label="$t('previousAnnouncement')"
          @click="scrollAnnouncement(-1)"
        >
          <van-icon name="arrow-left" />
        </button>
        <div
          ref="announcementRail"
          class="announcement-rail"
          aria-label="announcements"
          @scroll.passive="updateAnnouncementIndex"
          @mousedown="startAnnouncementDrag"
          @mousemove="moveAnnouncementDrag"
          @mouseup="endAnnouncementDrag"
          @mouseleave="leaveAnnouncementRail"
          @touchstart.passive="startAnnouncementDrag"
          @touchmove.passive="moveAnnouncementDrag"
          @touchend="endAnnouncementDrag"
        >
          <article
            v-for="item in announcements"
            :key="item.id"
            :class="['announcement-card', item.level]"
            tabindex="0"
            @click="handleAnnouncementClick(item)"
            @keyup.enter="openAnnouncement(item)"
          >
            <span>{{ levelText(item.level) }}</span>
            <strong>{{ $d(item.title) }}</strong>
            <p>{{ $d(item.content) }}</p>
          </article>
        </div>
        <button
          class="carousel-btn next"
          type="button"
          :aria-label="$t('nextAnnouncement')"
          @click="scrollAnnouncement(1)"
        >
          <van-icon name="arrow" />
        </button>
      </div>
      <div class="carousel-dots" aria-hidden="true">
        <button
          v-for="(item, index) in announcements"
          :key="item.id"
          type="button"
          :class="{ active: index === announcementIndex }"
          @click="scrollToAnnouncement(index)"
        ></button>
      </div>
    </section>

    <div class="panel filters">
      <van-search v-model="keyword" :placeholder="$t('searchBatch')" shape="round" @search="reload" />
      <van-checkbox v-model="openOnly" checked-color="#16735f" @change="reload">{{ $t('ongoingOnly') }}</van-checkbox>
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="refreshAll">
      <van-list v-model:loading="loading" :finished="finished" :finished-text="$t('noMoreBatches')" @load="load">
        <van-empty v-if="!loading && finished && !list.length" :description="loadError || $t('noMatchedBatches')">
          <van-button v-if="loadError" type="primary" size="small" @click="reload">{{ $t('tapRetry') }}</van-button>
        </van-empty>
        <div class="card-list">
        <article v-for="item in list" :key="item.id" class="card batch-card">
            <div class="row">
              <strong>{{ $d(item.batchName) }}</strong>
              <span :class="['tag', item.isOpen === 1 ? '' : 'warn']">
                {{ item.isOpen === 1 ? $t('ongoing') : $t('closed') }}
              </span>
            </div>
            <p>{{ $t('startTime') }}: {{ item.startTime }}</p>
            <p>{{ $t('endTime') }}: {{ item.endTime }}</p>
            <div class="row batch-actions">
              <span :class="['tag', statusClass(item.recordStatus)]">{{ statusText(item.recordStatus) }}</span>
              <van-button
                type="primary"
                size="small"
                :disabled="item.isOpen !== 1 && item.recordStatus !== 3"
                @click="goForm(item)"
              >
                {{ actionText(item.recordStatus) }}
              </van-button>
            </div>
            <p v-if="item.rejectReason" class="reject">{{ $d(item.rejectReason) }}</p>
          </article>
        </div>
      </van-list>
    </van-pull-refresh>

    <van-popup v-model:show="announcementPopup" round position="bottom" safe-area-inset-bottom>
      <div class="announcement-detail">
        <h3>{{ $t('announcementDetail') }}</h3>
        <span v-if="selectedAnnouncement.level" :class="['detail-level', selectedAnnouncement.level]">
          {{ levelText(selectedAnnouncement.level) }}
        </span>
        <strong>{{ $d(selectedAnnouncement.title) }}</strong>
        <p>{{ $d(selectedAnnouncement.content) }}</p>
        <van-button block type="primary" @click="announcementPopup = false">{{ $t('close') }}</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { getBatchList, getDashboard } from '@/api'

export default {
  data() {
    return {
      keyword: '',
      openOnly: false,
      page: 1,
      list: [],
      loading: false,
      finished: false,
      refreshing: false,
      dashboardLoading: false,
      loadError: '',
      dashboard: {},
      announcementPopup: false,
      selectedAnnouncement: {},
      announcementIndex: 0,
      draggingAnnouncement: false,
      dragMoved: false,
      dragStartX: 0,
      dragStartScroll: 0
    }
  },
  computed: {
    announcements() {
      return this.dashboard.announcements || []
    }
  },
  created() {
    this.loadDashboard()
  },
  methods: {
    async loadDashboard() {
      this.dashboardLoading = true
      try {
        const res = await getDashboard()
        this.dashboard = res.data || {}
      } catch (error) {
        this.dashboard = {}
      } finally {
        this.dashboardLoading = false
      }
    },
    async load() {
      try {
        const res = await getBatchList({
          page: this.page,
          size: 10,
          keyword: this.keyword,
          openOnly: this.openOnly ? 1 : undefined
        })
        const data = res.data || { list: [], total: 0 }
        if (this.refreshing) {
          this.list = []
        }
        this.list = this.list.concat(data.list || [])
        this.finished = this.list.length >= (data.total || 0)
        this.page += 1
        this.loadError = ''
      } catch (error) {
        if (error && error.code === 'ERR_CANCELED') {
          return
        }
        this.loadError = this.$t('loadFailed')
        this.finished = true
      } finally {
        this.loading = false
        this.refreshing = false
      }
    },
    reload() {
      this.page = 1
      this.finished = false
      this.loadError = ''
      this.refreshing = true
      this.load()
    },
    refreshAll() {
      this.loadDashboard()
      this.reload()
    },
    goForm(item) {
      this.$router.push({ path: '/form', query: { batchId: item.id, batchName: item.batchName } })
    },
    handleAnnouncementClick(item) {
      if (this.dragMoved) {
        this.dragMoved = false
        return
      }
      this.openAnnouncement(item)
    },
    openAnnouncement(item) {
      this.selectedAnnouncement = item || {}
      this.announcementPopup = true
    },
    scrollAnnouncement(direction) {
      const next = Math.max(0, Math.min(this.announcements.length - 1, this.announcementIndex + direction))
      this.scrollToAnnouncement(next)
    },
    scrollToAnnouncement(index) {
      const rail = this.$refs.announcementRail
      const target = rail && rail.children[index]
      if (!rail || !target) return
      rail.scrollLeft = target.offsetLeft - rail.offsetLeft
      this.announcementIndex = index
    },
    leaveAnnouncementRail() {
      this.endAnnouncementDrag()
    },
    updateAnnouncementIndex() {
      const rail = this.$refs.announcementRail
      if (!rail || !rail.children.length) return
      const first = rail.children[0]
      const gap = 10
      const step = first.offsetWidth + gap
      this.announcementIndex = Math.max(0, Math.min(this.announcements.length - 1, Math.round(rail.scrollLeft / step)))
    },
    dragPoint(event) {
      return event.touches && event.touches.length ? event.touches[0] : event
    },
    startAnnouncementDrag(event) {
      const rail = this.$refs.announcementRail
      if (!rail) return
      const point = this.dragPoint(event)
      this.draggingAnnouncement = true
      this.dragMoved = false
      this.dragStartX = point.clientX
      this.dragStartScroll = rail.scrollLeft
      rail.classList.add('dragging')
    },
    moveAnnouncementDrag(event) {
      if (!this.draggingAnnouncement) return
      const rail = this.$refs.announcementRail
      const point = this.dragPoint(event)
      const delta = point.clientX - this.dragStartX
      if (Math.abs(delta) > 6) {
        this.dragMoved = true
      }
      rail.scrollLeft = this.dragStartScroll - delta
    },
    endAnnouncementDrag() {
      const rail = this.$refs.announcementRail
      if (!this.draggingAnnouncement || !rail) return
      this.draggingAnnouncement = false
      rail.classList.remove('dragging')
      this.updateAnnouncementIndex()
      window.setTimeout(() => {
        this.dragMoved = false
      }, 120)
    },
    levelText(level) {
      return ({ urgent: this.$t('urgent'), warn: this.$t('reminder'), info: this.$t('normal') })[level] || this.$t('normal')
    },
    statusText(status) {
      return ({ 1: this.$t('notFilled'), 2: this.$t('reviewing'), 3: this.$t('approved'), 4: this.$t('rejectedStatus') })[status] || this.$t('notFilled')
    },
    statusClass(status) {
      return status === 4 ? 'danger' : status === 2 ? 'warn' : ''
    },
    actionText(status) {
      return status === 4 ? this.$t('refill') : status === 2 ? this.$t('reviewing') : status === 3 ? this.$t('viewProfile') : this.$t('enterForm')
    }
  }
}
</script>

<style scoped>
.workspace-page {
  background:
    radial-gradient(circle at 86% 6%, rgba(216, 137, 45, 0.16), transparent 26%),
    linear-gradient(180deg, rgba(22, 115, 95, 0.13), transparent 190px),
    #f3f6f4;
}

.topbar {
  position: relative;
  overflow: hidden;
  margin-bottom: 12px;
  padding: 18px 16px;
  border-radius: 24px;
  color: #fff;
  background:
    radial-gradient(circle at 92% 8%, rgba(255, 255, 255, 0.22), transparent 28%),
    linear-gradient(135deg, #102f29, #16735f 62%, #d8892d);
  box-shadow: 0 14px 30px rgba(22, 115, 95, 0.14);
}

.topbar::after {
  content: "";
  position: absolute;
  right: -34px;
  bottom: -48px;
  width: 150px;
  height: 150px;
  border: 24px solid rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.topbar .title,
.topbar .subtle {
  position: relative;
  z-index: 1;
}

.topbar .title {
  color: #fff;
  font-size: 24px;
}

.topbar .subtle {
  margin-top: 5px;
  color: rgba(255, 255, 255, 0.78);
}

.filters {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
  padding: 12px;
  border-radius: 22px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(250, 253, 251, 0.96));
}

.operation-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  min-height: 36px;
  margin-bottom: 10px;
  padding: 0 10px;
  border: 1px solid #d7e5ff;
  border-radius: 16px;
  color: #155f50;
  background: #edf8f4;
  font-size: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin: 4px 2px 8px;
}

.section-title strong {
  color: #10231e;
  font-size: 16px;
}

.section-title span {
  color: var(--muted);
  font-size: 11px;
}

.more-link {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  min-height: 30px;
  padding: 0 8px;
  border: 0;
  border-radius: 999px;
  color: #263548;
  background: rgba(255, 255, 255, 0.72);
  font-size: 13px;
  box-shadow: 0 6px 14px rgba(29, 65, 56, 0.06);
}

.announcement-block {
  margin-bottom: 10px;
}

.announcement-carousel {
  position: relative;
}

.announcement-rail {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 2px 4px 10px;
  scroll-snap-type: x mandatory;
  touch-action: pan-x;
  -webkit-overflow-scrolling: touch;
  cursor: grab;
  user-select: none;
}

.announcement-rail::-webkit-scrollbar {
  display: none;
}

.announcement-rail.dragging {
  cursor: grabbing;
  scroll-snap-type: none;
}

.announcement-card {
  flex: 0 0 calc(100% - 36px);
  min-height: 108px;
  padding: 14px;
  border: 1px solid rgba(214, 225, 219, 0.94);
  border-radius: 20px;
  background:
    radial-gradient(circle at 94% 10%, rgba(22, 115, 95, 0.08), transparent 28%),
    #fff;
  scroll-snap-align: start;
  box-shadow: 0 10px 22px rgba(21, 63, 54, 0.06);
}

.carousel-btn {
  position: absolute;
  z-index: 2;
  top: 50%;
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  padding: 0;
  border: 1px solid rgba(22, 115, 95, 0.22);
  border-radius: 50%;
  color: #fff;
  background: rgba(22, 115, 95, 0.92);
  box-shadow: 0 8px 20px rgba(22, 115, 95, 0.2);
  transform: translateY(-50%);
}

.carousel-btn.prev {
  left: 0;
}

.carousel-btn.next {
  right: 0;
}

.carousel-btn:active {
  transform: translateY(-50%) scale(0.94);
}

.carousel-dots {
  display: flex;
  justify-content: center;
  gap: 6px;
  padding: 0 0 2px;
}

.carousel-dots button {
  width: 6px;
  height: 6px;
  padding: 0;
  border: 0;
  border-radius: 999px;
  background: #c4cad8;
}

.carousel-dots button.active {
  width: 18px;
  background: var(--brand);
}

.announcement-card span,
.detail-level {
  display: inline-flex;
  align-items: center;
  min-height: 22px;
  padding: 0 8px;
  margin-bottom: 8px;
  border-radius: 999px;
  color: var(--brand-deep);
  background: #edf8f4;
  font-size: 12px;
}

.announcement-card.urgent span,
.detail-level.urgent {
  color: var(--danger);
  background: #fff0f0;
}

.announcement-card.warn span,
.detail-level.warn {
  color: var(--warning);
  background: #fff5e8;
}

.announcement-card strong {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
}

.announcement-card p {
  display: -webkit-box;
  overflow: hidden;
  margin: 0;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.55;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.skeleton-card {
  pointer-events: none;
}

.skeleton-card i,
.skeleton-card b,
.skeleton-card em {
  display: block;
  border-radius: 999px;
  background: #edf0f6;
}

.skeleton-card i {
  width: 54px;
  height: 22px;
  margin-bottom: 10px;
}

.skeleton-card b {
  width: 78%;
  height: 16px;
  margin-bottom: 10px;
}

.skeleton-card em {
  width: 92%;
  height: 12px;
}

.announcement-detail {
  padding: 18px 14px 24px;
  background: #fff;
}

.announcement-detail h3 {
  margin: 0 0 12px;
  font-size: 17px;
}

.announcement-detail strong {
  display: block;
  margin-bottom: 8px;
  font-size: 16px;
}

.announcement-detail p {
  margin: 0 0 18px;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.7;
}

.batch-actions {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #e5e8ef;
}

.reject {
  color: #ff3b30;
}

.batch-card {
  position: relative;
  overflow: hidden;
  border-color: rgba(212, 225, 218, 0.95);
  border-radius: 20px;
  font-size: 12px;
  background:
    radial-gradient(circle at 98% 0%, rgba(22, 115, 95, 0.07), transparent 28%),
    #fff;
}

.batch-card::before {
  content: "";
  position: absolute;
  inset: 0 auto 0 0;
  width: 4px;
  background: linear-gradient(180deg, #16735f, #d8892d);
}

.batch-card strong {
  color: #10231e;
  font-size: 15px;
}

.batch-card p {
  margin: 4px 0;
}

.batch-card .van-button {
  min-width: 78px;
  height: 26px;
  border-radius: 999px;
}

@media (min-width: 860px) {
  .workspace-page {
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    align-content: start;
  }

  .topbar {
    padding: 22px 24px;
  }

  .topbar .title {
    font-size: 30px;
  }

  .operation-tip {
    max-width: 760px;
  }

  .announcement-card {
    flex-basis: min(420px, 42vw);
  }

  .filters {
    grid-template-columns: minmax(260px, 520px) auto;
    max-width: 820px;
  }

  .card-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(310px, 1fr));
    gap: 14px;
  }

  .batch-card {
    margin-bottom: 0;
    min-height: 166px;
  }
}
</style>

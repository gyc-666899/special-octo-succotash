<template>
  <div id="app" :style="{ '--app-zoom': zoom }">
    <AppLoader v-if="routeLoading.visible" :label="$lang.lang === 'zh' ? '正在装载工作台' : 'Loading workspace'" />
    <div v-if="networkActivity.visible" class="network-progress" role="progressbar" aria-label="Loading data"><i></i></div>
    <div class="language-switch">
      <button :class="{ active: $lang.lang === 'zh' }" @click="$setLang('zh')">中文</button>
      <button :class="{ active: $lang.lang === 'en' }" @click="$setLang('en')">EN</button>
    </div>

    <div class="desktop-layout">
      <aside v-if="showShell && !focusMode" class="desktop-nav">
        <router-link v-for="item in shellNavigation" :key="item.path" :to="item.path">
          <van-icon :name="item.icon" />
          <span>{{ $t(item.labelKey) }}</span>
        </router-link>
      </aside>

      <div class="mobile-frame" :class="{ 'wide-frame': !showShell }">
        <header v-if="showShell" class="mini-header">
          <button v-if="canBack" class="header-back" type="button" @click="$router.back()">
            <van-icon name="arrow-left" />
          </button>
          <span v-else></span>
          <strong>{{ routeTitle }}</strong>
          <button class="mini-menu" type="button" @click="quickMenu = true">
            <span></span><span></span><span></span><i></i>
          </button>
        </header>

        <main class="app-shell" :class="{ 'wide-shell': !showShell }">
          <router-view />
        </main>
      </div>
    </div>

    <van-popup v-model:show="quickMenu" position="right" class="quick-menu" teleport="body">
      <h3>{{ $t('quickActions') }}</h3>
      <button v-for="item in quickNavigation" :key="item.path" type="button" @click="go(item.path)">
        {{ $t(item.labelKey) }}
      </button>
      <button type="button" @click="toggleLang">{{ $t('switchLanguage') }}</button>

      <div class="quick-zoom">
        <button type="button" @click="setZoom(-0.05)">{{ $t('zoomOut') }}</button>
        <button type="button" @click="resetZoom">{{ $t('resetZoom') }}</button>
        <button type="button" @click="setZoom(0.05)">{{ $t('zoomIn') }}</button>
      </div>

      <button type="button" @click="toggleFocusMode">
        {{ focusMode ? $t('exitFocusMode') : $t('focusMode') }}
      </button>
      <button type="button" @click="reloadPage">{{ $t('refresh') }}</button>
      <button type="button" class="danger" @click="logout">{{ $t('logoutLogin') }}</button>
    </van-popup>

    <van-popup v-model:show="noticePopup" round position="bottom" teleport="body">
      <div class="popup-body notice-popup">
        <div class="row notice-head">
          <h3>{{ $t('notificationCenter') }}</h3>
          <span class="subtle">{{ notices.length }}</span>
        </div>

        <div v-if="notices.length" class="notice-list">
          <article
            v-for="item in notices"
            :key="item.id"
            class="notice-card"
            @click="activeNotice = item"
          >
            <div class="row">
              <strong>{{ $d(item.title) }}</strong>
              <span :class="['tag', noticeTag(item.level)]">{{ noticeLevel(item.level) }}</span>
            </div>
            <p>{{ $d(item.content) }}</p>
          </article>
        </div>
        <van-empty v-else :description="$t('noAnnouncements')" />

        <section v-if="activeNotice.id" class="notice-detail">
          <h4>{{ $t('announcementDetail') }}</h4>
          <strong>{{ $d(activeNotice.title) }}</strong>
          <p>{{ $d(activeNotice.content) }}</p>
        </section>
      </div>
    </van-popup>

    <button v-if="showShell" class="ai-float" type="button" :aria-label="$t('aiAssistantTitle')" @click="aiPanel = true">
      <span>AI</span>
      <small>{{ $t('onlineAssistant') }}</small>
    </button>

    <van-popup v-model:show="aiPanel" position="right" class="ai-side-panel" teleport="body">
      <section class="ai-side-head">
        <button type="button" class="ai-close" @click="aiPanel = false">
          <van-icon name="cross" />
        </button>
        <span>{{ $t('onlineAssistant') }}</span>
        <strong>{{ $t('aiAssistantTitle') }}</strong>
        <p>{{ $t('aiAssistantSub') }}</p>
      </section>
      <div class="ai-side-status">
        <i></i>
        <span>{{ $t('aiReady') }}</span>
        <button type="button" @click="openFullAi">{{ $t('fullAiPage') }}</button>
      </div>
      <div class="ai-side-suggestions">
        <button v-for="item in aiQuickQuestions" :key="item.label" type="button" @click="aiQuestion = item.question">
          {{ item.label }}
        </button>
      </div>
      <van-field
        v-model="aiQuestion"
        rows="4"
        autosize
        type="textarea"
        :placeholder="$t('questionPlaceholder')"
      />
      <div class="ai-side-actions">
        <van-button block plain type="primary" @click="clearSideAi">{{ $t('clear') }}</van-button>
        <van-button block type="primary" :loading="aiLoading" @click="askSideAi">{{ $t('askAi') }}</van-button>
      </div>
      <div v-if="aiLoading" class="ai-thinking">
        <i></i><i></i><i></i>
        <span>{{ $t('aiThinking') }}</span>
      </div>
      <div v-if="aiAnswer.answer" class="ai-side-answer">
        <strong>{{ $t('aiAnswer') }}</strong>
        <p>{{ $d(aiAnswer.answer) }}</p>
        <div class="ai-action-tags">
          <van-tag v-for="item in aiAnswer.recommendedActions" :key="item" plain type="success">{{ $d(item) }}</van-tag>
        </div>
      </div>
    </van-popup>

    <van-tabbar v-if="showShell" route active-color="#16735f" inactive-color="#66746f">
      <van-tabbar-item v-for="item in shellNavigation" :key="item.path" :to="item.path" :icon="item.icon">
        {{ $t(item.labelKey) }}
      </van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script>
import { askAi, getAnnouncements } from '@/api'
import AppLoader from '@/components/AppLoader.vue'
import { quickNavigation, shellNavigation } from '@/config/navigation'
import { routeLoading } from '@/utils/routeLoading'
import { networkActivity } from '@/utils/networkActivity'

export default {
  components: { AppLoader },
  data() {
    return {
      routeLoading,
      networkActivity,
      quickNavigation,
      shellNavigation,
      zoom: Number(localStorage.getItem('appZoom')) || 1,
      quickMenu: false,
      focusMode: localStorage.getItem('appFocusMode') === '1',
      noticePopup: false,
      notices: [],
      activeNotice: {},
      aiPanel: false,
      aiQuestion: '',
      aiAnswer: {},
      aiLoading: false
    }
  },
  computed: {
    showTabbar() {
      return !['/login', '/form', '/contactDetail'].includes(this.$route.path)
    },
    showShell() {
      return this.showTabbar && !this.$route.path.startsWith('/admin')
    },
    canBack() {
      return ['/ai', '/mine', '/announcements', '/mail', '/map'].includes(this.$route.path)
    },
    routeTitle() {
      const item = [...this.shellNavigation, ...this.quickNavigation].find(entry => entry.path === this.$route.path)
      return item ? this.$t(item.labelKey) : this.$t('appName')
    },
    aiQuickQuestions() {
      return [
        { label: this.$t('riskTips'), question: this.$t('aiRiskQuestion') },
        { label: this.$t('smartSuggestions'), question: this.$t('aiSuggestionQuestion') },
        { label: this.$t('reviewHistory'), question: this.$t('aiReviewQuestion') }
      ]
    }
  },
  methods: {
    setZoom(step) {
      const next = Math.min(1.3, Math.max(0.85, Number((this.zoom + step).toFixed(2))))
      this.zoom = next
      localStorage.setItem('appZoom', String(next))
    },
    resetZoom() {
      this.zoom = 1
      localStorage.setItem('appZoom', '1')
      this.quickMenu = false
    },
    go(path) {
      this.quickMenu = false
      if (this.$route.path !== path) {
        this.$router.push(path)
      }
    },
    async openNotices() {
      this.quickMenu = false
      const res = await getAnnouncements({ limit: 6 })
      this.notices = res.data || []
      this.activeNotice = this.notices[0] || {}
      this.noticePopup = true
    },
    noticeLevel(level) {
      return ({ info: this.$t('normal'), warn: this.$t('reminder'), urgent: this.$t('urgent') })[level] || this.$t('normal')
    },
    noticeTag(level) {
      return level === 'urgent' ? 'danger' : level === 'warn' ? 'warn' : ''
    },
    toggleLang() {
      this.$setLang(this.$lang.lang === 'zh' ? 'en' : 'zh')
      this.quickMenu = false
    },
    toggleFocusMode() {
      this.focusMode = !this.focusMode
      localStorage.setItem('appFocusMode', this.focusMode ? '1' : '0')
      this.quickMenu = false
    },
    reloadPage() {
      this.quickMenu = false
      window.location.reload()
    },
    async askSideAi() {
      if (!this.aiQuestion.trim()) return
      this.aiLoading = true
      try {
        const res = await askAi({ question: this.aiQuestion })
        this.aiAnswer = res.data || {}
      } finally {
        this.aiLoading = false
      }
    },
    clearSideAi() {
      this.aiQuestion = ''
      this.aiAnswer = {}
    },
    openFullAi() {
      this.aiPanel = false
      this.go('/ai')
    },
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('role')
      sessionStorage.removeItem('userId')
      this.quickMenu = false
      this.$router.replace('/login')
    }
  }
}
</script>

<style>
.network-progress {
  position: fixed;
  top: 0;
  left: 0;
  z-index: 9998;
  width: 100%;
  height: 3px;
  overflow: hidden;
  background: rgba(22, 115, 95, 0.1);
}

.network-progress i {
  display: block;
  width: 42%;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #16735f, #d8892d);
  animation: network-slide 900ms ease-in-out infinite;
}

@keyframes network-slide {
  from { transform: translateX(-110%); }
  to { transform: translateX(250%); }
}

.mini-header {
  position: sticky;
  top: 0;
  z-index: 50;
  display: grid;
  grid-template-columns: 48px 1fr 84px;
  align-items: center;
  width: 100%;
  height: 64px;
  margin: 0 auto;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.16);
  background:
    radial-gradient(circle at 92% 8%, rgba(255, 255, 255, 0.2), transparent 26%),
    linear-gradient(135deg, #102f29, #16735f 66%, #b97728);
}

.mini-header strong {
  text-align: center;
  font-size: 16px;
  letter-spacing: 0.04em;
}

.header-back {
  display: inline-grid;
  place-items: center;
  width: 44px;
  height: 44px;
  margin-left: 4px;
  border: 0;
  background: transparent;
  color: #fff;
  font-size: 20px;
}

.mini-menu {
  border: 0;
  color: inherit;
  justify-self: end;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-right: 14px;
  padding: 7px 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.16);
}

.mini-menu span {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #fff;
}

.mini-menu i {
  width: 14px;
  height: 14px;
  margin-left: 6px;
  border: 2px solid #fff;
  border-radius: 50%;
}

.language-switch {
  position: fixed;
  top: 10px;
  right: 10px;
  z-index: 80;
  display: inline-flex;
  gap: 4px;
  padding: 4px;
  border: 1px solid rgba(31, 77, 65, 0.14);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 6px 14px rgba(20, 50, 43, 0.08);
}

.language-switch button {
  border: 0;
  border-radius: 999px;
  padding: 5px 9px;
  background: transparent;
  color: #64746f;
  font-size: 12px;
}

.language-switch button.active {
  color: #fff;
  background: linear-gradient(135deg, #16735f, #0f8d70);
}

.app-shell {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  min-height: calc(100vh - 64px);
  background: #f3f6f4;
  transform: scale(var(--app-zoom));
  transform-origin: top center;
}

.app-shell.wide-shell {
  max-width: 1180px;
  background: transparent;
}

.desktop-layout {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  gap: 26px;
  max-width: 1320px;
  margin: 0 auto;
  padding: 18px 16px 24px;
}

.mobile-frame {
  width: min(430px, 100vw);
  margin: 0 auto;
  overflow: hidden;
  border: 1px solid rgba(207, 220, 213, 0.88);
  border-radius: 28px;
  background: #f3f6f4;
  box-shadow: 0 24px 58px rgba(25, 74, 63, 0.12);
}

.mobile-frame.wide-frame {
  width: 100%;
  border: 0;
  border-radius: 0;
  box-shadow: none;
  background: transparent;
}

.desktop-nav {
  position: sticky;
  top: 70px;
  display: none;
  width: 210px;
  margin-top: 18px;
  padding: 12px;
  border: 1px solid rgba(211, 226, 218, 0.92);
  border-radius: 24px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(249, 252, 250, 0.94));
  box-shadow: 0 18px 42px rgba(21, 63, 54, 0.08);
}

.desktop-nav a {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 13px;
  border-radius: 14px;
  color: #172b26;
  text-decoration: none;
  font-weight: 700;
}

.desktop-nav .van-icon {
  width: 22px;
  font-size: 19px;
  text-align: center;
}

.desktop-nav a.router-link-active {
  color: #fff;
  background: linear-gradient(135deg, #16735f, #0f8d70);
  box-shadow: 0 10px 20px rgba(22, 115, 95, 0.18);
}

.desktop-nav a:hover {
  background: rgba(22, 115, 95, 0.08);
}

.quick-menu {
  width: min(286px, 78vw);
  height: 100%;
  padding: 18px 14px;
  background: #f4f8f6;
}

.quick-menu h3 {
  margin: 0 0 12px;
  color: #142b25;
  font-size: 18px;
}

.quick-menu button {
  display: block;
  width: 100%;
  margin-bottom: 10px;
  padding: 12px 13px;
  border: 1px solid #d8e5de;
  border-radius: 12px;
  background: #fff;
  color: #203b33;
  text-align: left;
  font-size: 14px;
}

.quick-zoom {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  margin-bottom: 10px;
}

.quick-zoom button {
  margin-bottom: 0;
  text-align: center;
}

.quick-menu button.danger {
  color: #e23d3d;
}

.notice-popup {
  max-height: 78vh;
  overflow-y: auto;
}

.notice-head {
  margin-bottom: 10px;
}

.notice-list {
  display: grid;
  gap: 10px;
}

.notice-card {
  padding: 12px;
  border: 1px solid #dde5f6;
  border-radius: 14px;
  background: #fff;
}

.notice-card strong,
.notice-detail strong {
  font-size: 14px;
}

.notice-card p,
.notice-detail p {
  margin: 8px 0 0;
  color: #64748b;
  font-size: 12px;
  line-height: 1.6;
}

.notice-detail {
  margin-top: 12px;
  padding: 14px;
  border-radius: 14px;
  background: #fff;
}

.notice-detail h4 {
  margin: 0 0 8px;
  font-size: 14px;
}

.ai-float {
  position: fixed;
  right: 0;
  top: 58%;
  z-index: 70;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 74px;
  border: 1px solid rgba(255, 255, 255, 0.42);
  border-right: 0;
  border-radius: 24px 0 0 24px;
  color: #fff;
  background:
    radial-gradient(circle at 24% 14%, rgba(255, 255, 255, 0.32), transparent 30%),
    linear-gradient(160deg, #d8892d, #16735f 72%);
  box-shadow: 0 8px 18px rgba(22, 115, 95, 0.2);
  transform: translateY(-50%);
  touch-action: manipulation;
}

.ai-float:active {
  transform: translateY(-50%) scale(0.96);
}

.ai-float::before {
  content: "";
  position: absolute;
  left: -8px;
  width: 8px;
  height: 38px;
  border-radius: 999px 0 0 999px;
  background: rgba(22, 115, 95, 0.18);
}

.ai-float span {
  font-size: 20px;
  font-weight: 900;
}

.ai-float small {
  margin-top: 3px;
  font-size: 10px;
  line-height: 1.1;
}

.ai-side-panel {
  width: min(372px, 90vw);
  height: 100%;
  padding: 16px;
  overflow-y: auto;
  background:
    radial-gradient(circle at 92% 8%, rgba(216, 137, 45, 0.18), transparent 30%),
    linear-gradient(180deg, #f3faf7, #f8faf9 220px, #f5f8f6);
  -webkit-overflow-scrolling: touch;
}

.ai-side-head {
  position: relative;
  margin-bottom: 14px;
  padding: 18px 48px 18px 18px;
  border-radius: 24px;
  color: #fff;
  background:
    radial-gradient(circle at 90% 20%, rgba(255, 255, 255, 0.26), transparent 26%),
    linear-gradient(135deg, #102f29, #16735f 66%, #d8892d);
  box-shadow: 0 16px 34px rgba(22, 115, 95, 0.18);
}

.ai-close {
  position: absolute;
  top: 12px;
  right: 12px;
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border: 1px solid rgba(255, 255, 255, 0.26);
  border-radius: 50%;
  color: #fff;
  background: rgba(255, 255, 255, 0.14);
}

.ai-side-head > span {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  margin-bottom: 10px;
  padding: 0 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  font-size: 12px;
}

.ai-side-head strong {
  display: block;
  font-size: 22px;
}

.ai-side-head p {
  margin: 8px 0 0;
  opacity: 0.9;
  font-size: 12px;
  line-height: 1.55;
}

.ai-side-status {
  display: grid;
  grid-template-columns: 10px 1fr auto;
  gap: 8px;
  align-items: center;
  margin-bottom: 12px;
  padding: 10px 12px;
  border: 1px solid #edf0f7;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.8);
}

.ai-side-status i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10a65a;
  box-shadow: 0 0 0 5px rgba(16, 166, 90, 0.12);
}

.ai-side-status span {
  color: #394456;
  font-size: 12px;
}

.ai-side-status button {
  border: 0;
  color: #16735f;
  background: transparent;
  font-size: 12px;
}

.ai-side-suggestions {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
  overflow-x: auto;
}

.ai-side-suggestions button {
  flex: 0 0 auto;
  border: 1px solid #cfe2d9;
  border-radius: 999px;
  padding: 8px 10px;
  color: #16735f;
  background: #fff;
  font-size: 12px;
}

.ai-side-actions {
  display: grid;
  grid-template-columns: 0.72fr 1fr;
  gap: 8px;
  margin-top: 10px;
}

.ai-thinking {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 12px;
  color: #7a8494;
  font-size: 12px;
}

.ai-thinking i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #d8892d;
  animation: ai-dot 0.9s ease-in-out infinite alternate;
}

.ai-thinking i:nth-child(2) {
  animation-delay: 0.15s;
}

.ai-thinking i:nth-child(3) {
  animation-delay: 0.3s;
}

@keyframes ai-dot {
  from {
    opacity: 0.35;
    transform: translateY(0);
  }

  to {
    opacity: 1;
    transform: translateY(-4px);
  }
}

.ai-side-answer {
  margin-top: 12px;
  padding: 14px;
  border: 1px solid #edf0f7;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.ai-side-answer strong {
  display: block;
  margin-bottom: 8px;
  color: #111827;
  font-size: 14px;
}

.ai-side-answer p {
  margin: 0 0 8px;
  color: #263548;
  font-size: 13px;
  line-height: 1.7;
}

.ai-action-tags .van-tag {
  margin: 4px 4px 0 0;
}

@media (min-width: 860px) {
  .desktop-layout {
    width: 100%;
    max-width: none;
    min-height: 100vh;
    justify-content: stretch;
    gap: 22px;
    padding: 28px 32px 32px;
  }

  .desktop-nav {
    display: block;
    flex: 0 0 210px;
  }

  .mobile-frame:not(.wide-frame) {
    flex: 1 1 auto;
    width: auto;
    max-width: none;
    min-width: 0;
    min-height: calc(100vh - 60px);
    margin: 0;
  }

  .mobile-frame:not(.wide-frame) .app-shell {
    max-width: none;
    min-height: calc(100vh - 124px);
  }

  .mobile-frame:not(.wide-frame) .page {
    min-height: calc(100vh - 124px);
    padding: 18px 22px 36px;
  }

  .mobile-frame:not(.wide-frame) .mini-header {
    border-radius: 28px 28px 0 0;
  }

  #app > .van-tabbar {
    display: none;
  }
}

@media (max-width: 640px) {
  .desktop-layout {
    padding: 0;
  }

  .mobile-frame {
    border: 0;
    border-radius: 0;
    box-shadow: none;
  }

  .app-shell {
    transform: none;
  }

  .ai-float {
    top: auto;
    right: 0;
    bottom: calc(76px + env(safe-area-inset-bottom));
    transform: none;
  }

  .ai-float:active {
    transform: scale(0.96);
  }
}
</style>

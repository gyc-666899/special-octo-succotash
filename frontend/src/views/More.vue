<template>
  <div class="page more-page">
    <section class="more-hero">
      <div>
        <span class="hero-kicker">{{ $t('moreFeatures') }}</span>
        <strong>{{ $t('shortcutCenter') }}</strong>
        <p>{{ $t('shortcutCenterTip') }}</p>
      </div>
      <span class="role-chip">{{ $t('quickActions') }}</span>
    </section>

    <section class="card shortcuts-panel">
      <div class="row section-head">
        <h2>{{ $t('quickActions') }}</h2>
        <small class="subtle">6</small>
      </div>
      <div class="shortcut-grid">
        <button v-for="item in dashboardShortcuts" :key="item.path" class="shortcut-card" @click="$router.push(item.path)">
          <b><van-icon :name="item.icon" /></b>
          <strong>{{ $t(item.labelKey) }}</strong>
          <span>{{ $t(item.descriptionKey) }}</span>
          <van-icon class="shortcut-arrow" name="arrow" />
        </button>
      </div>
    </section>
  </div>
</template>

<script>
import { dashboardShortcuts } from '@/config/navigation'

export default {
  data() {
    return { dashboardShortcuts }
  }
}
</script>

<style scoped>
.more-page {
  padding-top: 18px;
}

.more-hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  padding: 18px;
  border-radius: 20px;
  color: #fff;
  background:
    radial-gradient(circle at 90% 16%, rgba(255, 255, 255, 0.24), transparent 26%),
    radial-gradient(circle at 12% 88%, rgba(255, 255, 255, 0.14), transparent 28%),
    linear-gradient(135deg, #102f29, #16735f 62%, #d8892d);
  box-shadow: 0 14px 30px rgba(22, 115, 95, 0.14);
}

.hero-kicker {
  display: inline-block;
  margin-bottom: 6px;
  opacity: 0.72;
  font-size: 12px;
  letter-spacing: 0.08em;
}

.more-hero strong {
  display: block;
  font-size: 24px;
}

.more-hero p {
  margin: 8px 0 0;
  opacity: 0.9;
  font-size: 13px;
  line-height: 1.6;
}

.role-chip {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 12px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  font-size: 12px;
}

.section-head {
  margin-bottom: 12px;
}

.section-head h2 {
  margin: 0;
  font-size: 17px;
}

.shortcut-grid {
  display: grid;
  gap: 10px;
}

.shortcut-card {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(214, 225, 219, 0.94);
  border-radius: 18px;
  background:
    radial-gradient(circle at 100% 0%, rgba(22, 115, 95, 0.08), transparent 28%),
    #fff;
  text-align: left;
  box-shadow: 0 8px 18px rgba(29, 65, 56, 0.05);
  transition: transform 160ms ease, border-color 160ms ease, box-shadow 160ms ease;
}

.shortcut-card strong {
  display: block;
  color: #10231e;
  font-size: 15px;
}

.shortcut-card span {
  display: block;
  margin-top: 6px;
  color: #64748b;
  font-size: 12px;
}

.shortcut-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.shortcut-card {
  padding: 14px;
}

.shortcut-card b {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  margin-bottom: 12px;
  border-radius: 10px;
  color: #16735f;
  background: #edf8f4;
  font-size: 17px;
}

.shortcut-arrow {
  position: absolute;
  right: 14px;
  bottom: 14px;
  color: #9aaba4;
}

@media (hover: hover) {
  .shortcut-card:hover {
    border-color: rgba(22, 115, 95, 0.34);
    box-shadow: 0 14px 28px rgba(29, 65, 56, 0.1);
    transform: translateY(-3px);
  }
}

@media (min-width: 860px) {
  .more-page {
    max-width: 1080px;
  }

  .shortcut-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .shortcut-card {
    min-height: 138px;
  }
}
</style>

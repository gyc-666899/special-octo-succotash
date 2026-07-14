<template>
  <div class="page map-page">
    <section class="map-hero">
      <div>
        <span>{{ $t('campusMap') }}</span>
        <strong>{{ $t('classroomFinder') }}</strong>
        <p>{{ $t('mapTip') }}</p>
      </div>
    </section>

    <van-search v-model="keyword" shape="round" :placeholder="$t('searchClassroom')" />

    <section class="map-board">
      <div class="map-grid">
        <span v-for="item in filteredPlaces" :key="item.id" :style="{ left: item.x + '%', top: item.y + '%' }">
          {{ item.short }}
        </span>
      </div>
    </section>

    <section class="place-list">
      <article v-for="item in filteredPlaces" :key="item.id" class="place-card">
        <div>
          <strong>{{ item.name }}</strong>
          <p>{{ item.address }}</p>
          <small>{{ item.rooms.join(' / ') }}</small>
        </div>
        <div class="place-actions">
          <van-button size="small" plain type="primary" @click="copy(item)">{{ $t('copyLocation') }}</van-button>
          <van-button size="small" type="primary" @click="openMap(item)">{{ $t('openMap') }}</van-button>
        </div>
      </article>
    </section>
  </div>
</template>

<script>
import { Toast } from '@/utils/vantFeedback'

export default {
  data() {
    return {
      keyword: '',
      places: [
        { id: 1, short: 'A', name: 'A 教学楼', address: '主校区东区 A 教学楼', rooms: ['A101', 'A203', 'A305'], x: 22, y: 30 },
        { id: 2, short: 'B', name: 'B 教学楼', address: '主校区中心 B 教学楼', rooms: ['B102', 'B208', 'B401'], x: 54, y: 36 },
        { id: 3, short: '实', name: '实验楼', address: '主校区实验教学中心', rooms: ['实验室 201', '机房 302'], x: 72, y: 58 },
        { id: 4, short: '图', name: '图书馆', address: '主校区图书馆', rooms: ['研讨室 1', '电子阅览室'], x: 34, y: 66 },
        { id: 5, short: '学', name: '学生事务中心', address: '学生工作部服务大厅', rooms: ['一站式服务大厅', '咨询室'], x: 58, y: 74 }
      ]
    }
  },
  computed: {
    filteredPlaces() {
      const key = this.keyword.trim().toLowerCase()
      if (!key) return this.places
      return this.places.filter(item => {
        const text = `${item.name} ${item.address} ${item.rooms.join(' ')}`.toLowerCase()
        return text.includes(key)
      })
    }
  },
  methods: {
    async copy(item) {
      const text = `${item.name} ${item.address}`
      if (navigator.clipboard) {
        await navigator.clipboard.writeText(text)
      }
      Toast.success(this.$t('copied'))
    },
    openMap(item) {
      const query = encodeURIComponent(item.address)
      window.open(`https://map.baidu.com/search/${query}`, '_blank')
    }
  }
}
</script>

<style scoped>
.map-page {
  background: linear-gradient(180deg, #edf7f3, #f3f6f4 260px);
}

.map-hero {
  margin-bottom: 12px;
  padding: 18px;
  border-radius: 22px;
  color: #fff;
  background:
    radial-gradient(circle at 90% 20%, rgba(255, 255, 255, 0.28), transparent 26%),
    linear-gradient(135deg, #102f29, #16735f 62%, #d8892d);
  box-shadow: 0 14px 28px rgba(22, 115, 95, 0.16);
}

.map-hero span {
  opacity: 0.82;
  font-size: 12px;
}

.map-hero strong {
  display: block;
  margin-top: 4px;
  font-size: 24px;
}

.map-hero p {
  margin: 8px 0 0;
  opacity: 0.9;
  font-size: 12px;
}

.map-board {
  margin: 12px 0;
  padding: 12px;
  border-radius: 20px;
  background: #fff;
}

.map-grid {
  position: relative;
  height: 210px;
  overflow: hidden;
  border-radius: 16px;
  background:
    linear-gradient(30deg, rgba(22, 163, 74, 0.16) 0 18%, transparent 18% 100%),
    linear-gradient(120deg, transparent 0 38%, rgba(216, 137, 45, 0.12) 38% 46%, transparent 46% 100%),
    repeating-linear-gradient(90deg, rgba(148, 163, 184, 0.18) 0 1px, transparent 1px 56px),
    repeating-linear-gradient(0deg, rgba(148, 163, 184, 0.14) 0 1px, transparent 1px 42px),
    #f5faf7;
}

.map-grid span {
  position: absolute;
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 14px 14px 14px 4px;
  color: #fff;
  background: #16735f;
  box-shadow: 0 8px 20px rgba(22, 115, 95, 0.22);
  transform: translate(-50%, -50%) rotate(-45deg);
}

.map-grid span::first-letter {
  transform: rotate(45deg);
}

.place-list {
  display: grid;
  gap: 10px;
}

.place-card {
  display: grid;
  gap: 10px;
  padding: 14px;
  border: 1px solid #d8e5de;
  border-radius: 18px;
  background: #fff;
}

.place-card strong {
  font-size: 15px;
}

.place-card p {
  margin: 6px 0;
  color: #667085;
  font-size: 12px;
}

.place-card small {
  color: #16735f;
  font-size: 12px;
}

.place-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}
</style>

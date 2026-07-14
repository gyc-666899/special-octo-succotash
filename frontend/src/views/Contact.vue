<template>
  <div class="page">
    <section class="compact-page-head">
      <div>
        <span>{{ $t('contacts') }}</span>
        <h1 class="title">{{ $t('contactTitle') }}</h1>
        <p>{{ $t('contactSub') }}</p>
      </div>
      <van-icon name="friends-o" />
    </section>

    <div class="panel search">
      <van-search v-model="keyword" :placeholder="$t('searchNameJobNo')" shape="round" @search="reload" />
    </div>

    <van-list v-model:loading="loading" :finished="finished" :finished-text="$t('noMorePeople')" @load="load">
      <van-cell
        v-for="item in list"
        :key="item.id"
        :title="$d(item.name)"
        :label="`${item.jobNo} · ${$d(item.college) || ''}`"
        is-link
        @click="$router.push({ path: '/contactDetail', query: { id: item.id } })"
      />
    </van-list>
  </div>
</template>

<script>
import { getContacts } from '@/api'

export default {
  data() {
    return {
      keyword: '',
      page: 1,
      list: [],
      loading: false,
      finished: false
    }
  },
  methods: {
    async load() {
      const res = await getContacts({ page: this.page, size: 15, keyword: this.keyword })
      this.list = this.list.concat(res.data.list)
      this.finished = this.list.length >= res.data.total
      this.page += 1
      this.loading = false
    },
    reload() {
      this.page = 1
      this.list = []
      this.finished = false
      this.load()
    }
  }
}
</script>

<style scoped>
.search {
  margin: 12px 0;
}

:deep(.van-list) {
  display: grid;
  gap: 8px;
}

:deep(.van-list .van-cell) {
  border: 1px solid var(--ui-border);
  border-radius: 16px;
  box-shadow: 0 8px 18px rgba(20, 67, 56, 0.05);
}
</style>

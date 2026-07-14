<template>
  <div class="page">
    <van-nav-bar :title="$t('readonlyProfile')" left-arrow @click-left="$router.back()" />
    <section class="card profile">
      <img v-if="user.certImg" class="profile-img" :src="user.certImg" alt="avatar">
      <div v-else class="avatar">{{ ($d(user.name) || 'C').slice(0, 1) }}</div>
      <h1>{{ $d(user.name) }}</h1>
      <p>{{ user.jobNo }} · {{ $d(user.college) }}</p>
    </section>

    <section class="card">
      <h2>{{ $t('userInfo') }}</h2>
      <van-cell :title="$t('jobNo')" :value="user.jobNo || '-'" />
      <van-cell :title="$t('name')" :value="$d(user.name) || '-'" />
      <van-cell :title="$t('college')" :value="$d(user.college) || '-'" />
      <van-cell :title="$t('gender')" :value="$d(user.gender) || '-'" />
      <van-cell :title="$t('role')" :value="roleText(user.role)" />
      <van-cell :title="$t('phone')" :value="user.phone || '-'" />
      <van-cell :title="$t('email')" :value="user.email || '-'" />
      <van-cell :title="$t('age')" :value="user.age || '-'" />
      <van-cell :title="$t('politics')" :value="$d(user.politics) || '-'" />
      <van-cell :title="$t('highestEdu')" :value="$d(user.highestEdu) || '-'" />
      <van-cell :title="$t('campus')" :value="$d(user.campus) || '-'" />
      <van-cell :title="$t('officeAddr')" :value="$d(user.officeAddr) || '-'" />
    </section>

    <section class="card">
      <h2>{{ $t('workExp') }}</h2>
      <van-cell v-for="item in work" :key="item.id" :title="$d(item.unit)" :label="`${item.startDate || ''} - ${item.endDate || $t('current')} · ${$d(item.grade) || ''}`" />
      <van-empty v-if="work.length === 0" :description="$t('noWorkExp')" />
    </section>

    <section class="card">
      <h2>{{ $t('studyExp') }}</h2>
      <van-cell v-for="item in study" :key="item.id" :title="$d(item.school)" :label="`${$d(item.eduType) || ''} · ${$d(item.major) || ''}`" />
      <van-empty v-if="study.length === 0" :description="$t('noStudyExp')" />
    </section>
  </div>
</template>

<script>
import { getContact } from '@/api'

export default {
  data() {
    return {
      user: {},
      work: [],
      study: []
    }
  },
  async created() {
    const res = await getContact(this.$route.query.id)
    this.user = res.data?.user || {}
    this.work = res.data?.work || []
    this.study = res.data?.study || []
  },
  methods: {
    roleText(role) {
      return ({ ADMIN: this.$t('admin'), COUNSELOR: this.$t('counselor') })[role] || this.$t('unknown')
    }
  }
}
</script>

<style scoped>
.profile {
  position: relative;
  overflow: hidden;
  padding: 24px 16px;
  text-align: center;
  background:
    radial-gradient(circle at 88% 4%, rgba(216, 137, 45, 0.14), transparent 30%),
    linear-gradient(180deg, #f2faf6, #fff);
}

.avatar {
  display: grid;
  place-items: center;
  width: 68px;
  height: 68px;
  margin: 0 auto 10px;
  border-radius: 20px;
  color: #fff;
  background: linear-gradient(135deg, #0f5d4d, #16735f 68%, #d8892d);
  font-size: 30px;
  font-weight: 800;
}

.profile-img {
  width: 72px;
  height: 72px;
  margin-bottom: 10px;
  border-radius: 22px;
  object-fit: cover;
  box-shadow: 0 12px 28px rgba(20, 50, 43, 0.14);
}

h1 {
  margin: 0;
}

h2 {
  margin: 0 0 10px;
  font-size: 17px;
}
</style>

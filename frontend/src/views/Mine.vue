<template>
  <div class="page">
    <section class="compact-page-head">
      <div>
        <span>{{ $t('userInfo') }}</span>
        <h1 class="title">{{ $t('profileCenter') }}</h1>
      </div>
      <van-icon name="contact-o" />
    </section>
    <section class="card profile">
      <div class="avatar">{{ ($d(user.name) || 'M').slice(0, 1) }}</div>
      <div>
        <strong>{{ $d(user.name) }}</strong>
        <p class="subtle">{{ user.jobNo }} · {{ $d(user.college) }}</p>
      </div>
    </section>

    <section class="card">
      <van-cell :title="$t('campus')" :value="$d(user.campus) || '-'" />
      <van-cell :title="$t('officeAddr')" :value="$d(user.officeAddr) || '-'" />
      <van-cell :title="$t('highestEdu')" :value="$d(user.highestEdu) || '-'" />
    </section>

    <section class="card">
      <h2>{{ $t('selfChange') }}</h2>
      <van-field v-model="changeForm.phone" :label="$t('phone')" :placeholder="user.phone || $t('enterPhone')" />
      <van-field v-model="changeForm.email" :label="$t('email')" :placeholder="user.email || $t('enterEmail')" />
      <van-field v-model.number="changeForm.age" type="number" :label="$t('age')" :placeholder="String(user.age || '')" />
      <van-field v-model="changeForm.campus" :label="$t('campus')" :placeholder="$d(user.campus) || '-'" />
      <van-field v-model="changeForm.officeAddr" :label="$t('officeAddr')" :placeholder="$d(user.officeAddr) || '-'" />
      <van-field v-model="changeForm.highestEdu" :label="$t('highestEdu')" :placeholder="$d(user.highestEdu) || '-'" />
      <van-field v-model="changeForm.remark" rows="2" autosize type="textarea" :label="$t('changeRemark')" :placeholder="$t('changeRemarkPlaceholder')" />
      <van-button block type="primary" icon="records" @click="submitChangeRequest">{{ $t('submitChange') }}</van-button>
    </section>

    <van-button block type="danger" plain @click="logout">{{ $t('logoutLogin') }}</van-button>
  </div>
</template>

<script>
import { Toast } from '@/utils/vantFeedback'
import { getMe, submitChange } from '@/api'

export default {
  data() {
    return {
      user: {},
      changeForm: {
        phone: '',
        email: '',
        age: '',
        campus: '',
        officeAddr: '',
        highestEdu: '',
        remark: ''
      }
    }
  },
  async created() {
    const res = await getMe()
    this.user = res.data || {}
  },
  methods: {
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('role')
      sessionStorage.removeItem('userId')
      this.$router.replace('/login')
    },
    async submitChangeRequest() {
      const payload = Object.keys(this.changeForm).reduce((data, key) => {
        const value = this.changeForm[key]
        if (value !== undefined && value !== null && String(value).trim() !== '') {
          data[key] = value
        }
        return data
      }, {})
      if (Object.keys(payload).length === 0) {
        Toast(this.$t('changeContentRequired'))
        return
      }
      await submitChange(payload)
      Toast.success(this.$t('changeSubmitted'))
      this.changeForm = { phone: '', email: '', age: '', campus: '', officeAddr: '', highestEdu: '', remark: '' }
      this.$router.push('/record')
    }
  }
}
</script>

<style scoped>
.profile {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 14px;
}

.avatar {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(135deg, #0f5d4d, #16735f 68%, #d8892d);
  box-shadow: 0 10px 22px rgba(22, 115, 95, 0.18);
  font-size: 24px;
  font-weight: 800;
}

h2 {
  margin: 0 0 10px;
  font-size: 17px;
}
</style>

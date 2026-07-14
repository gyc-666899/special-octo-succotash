<template>
  <div class="login-page">
    <section class="portal-hero">
      <div class="school-brand">
        <div class="brand-seal">C</div>
        <div>
          <strong>辅导员信息管理系统</strong>
          <span>COUNSELOR PORTAL</span>
        </div>
      </div>
      <div class="hero-copy">
        <p>您好，</p>
        <h1>{{ isRegister ? $t('registerTitle') : $t('loginTitle') }}</h1>
      </div>
    </section>

    <van-form class="login-form" @submit="onSubmit">
      <div class="account-preview">
        <strong>{{ form.jobNo || '1001' }}</strong>
        <span>{{ isRegister ? $t('registerSub') : '账号认证服务' }}</span>
      </div>

      <van-field
        v-model="form.jobNo"
        name="jobNo"
        :label="$t('jobNo')"
        :placeholder="$t('enterJobNo')"
        :rules="[{ required: true, message: $t('enterJobNo') }]"
      />
      <van-field
        v-if="isRegister"
        v-model="form.name"
        name="name"
        :label="$t('name')"
        :placeholder="$t('enterName')"
        :rules="[{ required: true, message: $t('enterName') }]"
      />
      <van-field v-if="isRegister" v-model="form.college" name="college" :label="$t('college')" :placeholder="$t('enterCollege')" />
      <van-field
        v-if="isRegister"
        :model-value="form.gender"
        name="gender"
        :label="$t('gender')"
        readonly
        clickable
        right-icon="arrow"
        :placeholder="$t('selectGender')"
        :rules="[{ required: true, message: $t('selectGender') }]"
        @click="openPicker('gender')"
      />
      <van-field
        v-if="isRegister"
        :model-value="form.highestEdu"
        name="highestEdu"
        :label="$t('highestEdu')"
        readonly
        clickable
        right-icon="arrow"
        :placeholder="$t('selectHighestEdu')"
        :rules="[{ required: true, message: $t('selectHighestEdu') }]"
        @click="openPicker('highestEdu')"
      />
      <van-field
        v-if="isRegister"
        v-model="form.phone"
        type="tel"
        name="phone"
        :label="$t('phone')"
        :placeholder="$t('enterPhone')"
        :rules="phoneRules"
      />
      <van-field
        v-if="isRegister"
        v-model="form.email"
        type="email"
        name="email"
        :label="$t('email')"
        :placeholder="$t('enterEmail')"
        :rules="emailRules"
      />
      <van-field v-if="isRegister" v-model.number="form.age" type="number" name="age" :label="$t('age')" :placeholder="$t('enterAge')" />
      <van-field
        v-model="form.password"
        type="password"
        name="password"
        :label="$t('passwordLabel')"
        :placeholder="$t('enterPassword')"
        :rules="[{ required: true, message: $t('enterPassword') }]"
      />

      <van-checkbox v-model="agreed" class="agreement" checked-color="#16735f">
        <span>
          已阅读并同意
          <button type="button" @click.stop="openAgreement('service')">《服务协议》</button>
          <button type="button" @click.stop="openAgreement('privacy')">《隐私政策》</button>
          和
          <button type="button" @click.stop="openAgreement('security')">《数据安全承诺》</button>
        </span>
      </van-checkbox>

      <van-button block class="login-main-btn" type="primary" native-type="submit" :loading="loading">
        {{ isRegister ? $t('registerAndEnter') : $t('loginAction') }}
      </van-button>
      <button class="text-btn" type="button" @click="toggleMode">
        {{ isRegister ? $t('backToLogin') : $t('goRegister') }}
      </button>
      <p class="hint">{{ $t('demoAccount') }}</p>
    </van-form>

    <van-popup v-model:show="agreementVisible" round position="bottom" safe-area-inset-bottom>
      <section class="agreement-popup">
        <h2>{{ agreementContent.title }}</h2>
        <p v-for="item in agreementContent.lines" :key="item">{{ item }}</p>
        <van-button block type="primary" @click="agreementVisible = false">我已了解</van-button>
      </section>
    </van-popup>

    <van-popup v-model:show="picker.show" round position="bottom" safe-area-inset-bottom>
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
import { login, register } from '@/api'

export default {
  data() {
    return {
      isRegister: false,
      loading: false,
      agreed: true,
      agreementVisible: false,
      agreementType: 'service',
      picker: {
        show: false,
        field: '',
        title: '',
        columns: []
      },
      form: {
        jobNo: '1001',
        password: '123456'
      }
    }
  },
  computed: {
    phoneRules() {
      return [
        { required: true, message: this.$t('enterPhone') },
        { validator: this.validPhone, message: this.$t('phoneFormatError') }
      ]
    },
    emailRules() {
      return [
        { required: true, message: this.$t('enterEmail') },
        { validator: this.validEmail, message: this.$t('emailFormatError') }
      ]
    },
    agreementContent() {
      const map = {
        service: {
          title: '服务协议',
          lines: [
            '本系统用于辅导员基础信息采集、档案维护、审核流转、通知公告和辅助办公。',
            '用户应保证提交的信息真实、准确、完整，不得冒用他人身份或上传违法违规内容。',
            '系统会记录必要的操作日志，用于安全审计、问题排查和业务追溯。'
          ]
        },
        privacy: {
          title: '隐私政策',
          lines: [
            '系统仅收集完成辅导员信息管理所需的工号、姓名、联系方式、学历经历等数据。',
            '个人敏感信息仅用于身份校验、业务审核和联系通知，未经授权不会用于无关场景。',
            '用户可在个人中心查看和发起信息变更申请，管理员审核后生效。'
          ]
        },
        security: {
          title: '数据安全承诺',
          lines: [
            '系统采用登录鉴权、权限控制、输入校验和安全响应头降低越权与注入风险。',
            '邮箱授权码等敏感配置必须通过环境变量传入，不允许写入源码。',
            '管理员进行删除、审核等关键操作时，应遵循最小必要和可追溯原则。'
          ]
        }
      }
      return map[this.agreementType] || map.service
    }
  },
  methods: {
    option(text, value) {
      return { text, value }
    },
    validPhone(value) {
      return /^(1[3-9]\d{9}|0\d{2,3}-?\d{7,8})$/.test(String(value || '').trim())
    },
    validEmail(value) {
      return /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(String(value || '').trim())
    },
    pickerValue(value) {
      if (value && value.selectedOptions && value.selectedOptions.length) {
        return value.selectedOptions[0].value
      }
      if (value && Array.isArray(value.selectedValues)) {
        return value.selectedValues[0]
      }
      return value
    },
    openPicker(field) {
      const config = {
        gender: {
          title: this.$t('gender'),
          columns: [this.option(this.$t('male'), '男'), this.option(this.$t('female'), '女')]
        },
        highestEdu: {
          title: this.$t('highestEdu'),
          columns: [
            this.option(this.$t('juniorCollege'), '专科'),
            this.option(this.$t('bachelor'), '本科'),
            this.option(this.$t('master'), '硕士')
          ]
        }
      }[field]
      if (!config) return
      this.picker = { show: true, field, title: config.title, columns: config.columns }
    },
    confirmPicker(value) {
      this.form[this.picker.field] = this.pickerValue(value)
      this.picker.show = false
    },
    openAgreement(type) {
      this.agreementType = type
      this.agreementVisible = true
    },
    toggleMode() {
      this.isRegister = !this.isRegister
      this.form = this.isRegister
        ? { jobNo: '', name: '', college: '', gender: '', highestEdu: '', phone: '', email: '', age: '', password: '' }
        : { jobNo: '1001', password: '123456' }
    },
    async onSubmit() {
      if (!this.agreed) {
        Toast('请先阅读并同意相关协议')
        return
      }
      this.loading = true
      try {
        const res = await (this.isRegister ? register(this.form) : login(this.form))
        sessionStorage.setItem('token', res.data.token)
        sessionStorage.setItem('role', res.data.user.role || 'COUNSELOR')
        sessionStorage.setItem('userId', res.data.user.id)
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('role', res.data.user.role || 'COUNSELOR')
        localStorage.setItem('userId', res.data.user.id)
        this.$router.replace(res.data.user.role === 'ADMIN' ? '/admin' : '/index')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  max-width: 460px;
  margin: 0 auto;
  background:
    linear-gradient(180deg, #fff, #f7faf8 60%, #fff);
}

.portal-hero {
  position: relative;
  min-height: 330px;
  padding: 62px 24px 76px;
  color: #fff;
  overflow: hidden;
  background:
    radial-gradient(circle at 82% 30%, rgba(255, 255, 255, 0.17), transparent 26%),
    linear-gradient(135deg, rgba(15, 56, 47, 0.98), rgba(22, 115, 95, 0.96) 58%, rgba(216, 137, 45, 0.94));
}

.portal-hero::before,
.portal-hero::after {
  content: "";
  position: absolute;
  width: 220px;
  height: 42px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  transform: rotate(-28deg);
}

.portal-hero::before {
  right: -72px;
  top: 82px;
}

.portal-hero::after {
  right: 36px;
  bottom: 92px;
}

.school-brand {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-seal {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border: 2px solid rgba(255, 255, 255, 0.7);
  border-radius: 50%;
  font-size: 24px;
  font-weight: 900;
  box-shadow: inset 0 0 0 5px rgba(255, 255, 255, 0.08);
}

.school-brand strong,
.school-brand span {
  display: block;
}

.school-brand strong {
  font-size: 18px;
  letter-spacing: 0.08em;
}

.school-brand span {
  margin-top: 3px;
  opacity: 0.8;
  font-size: 10px;
  letter-spacing: 0.16em;
}

.hero-copy {
  position: relative;
  z-index: 1;
  margin-top: 70px;
}

.hero-copy p {
  margin: 0 0 8px;
  opacity: 0.8;
  font-size: 28px;
}

.hero-copy h1 {
  margin: 0;
  font-size: 38px;
  font-weight: 400;
  line-height: 1.25;
}

.login-form {
  position: relative;
  z-index: 2;
  margin-top: -42px;
  min-height: calc(100vh - 288px);
  padding: 58px 28px 34px;
  border-radius: 34px 34px 0 0;
  background:
    linear-gradient(180deg, #fff, #fbfdfc);
  box-shadow: 0 -18px 42px rgba(61, 34, 32, 0.08);
}

.account-preview {
  margin-bottom: 28px;
  text-align: center;
}

.account-preview strong {
  display: block;
  color: #10231e;
  font-size: 34px;
  font-weight: 400;
  letter-spacing: 0.08em;
}

.account-preview span {
  display: block;
  margin-top: 10px;
  color: #8b9099;
  font-size: 13px;
}

.agreement {
  align-items: flex-start;
  margin: 24px 0 18px;
  color: #525a66;
  font-size: 13px;
  line-height: 1.65;
}

.agreement button {
  padding: 0;
  border: 0;
  color: #16735f;
  background: transparent;
  font-size: inherit;
  line-height: inherit;
  font-weight: 700;
}

.agreement-popup {
  padding: 22px 18px 28px;
  background: #fff;
}

.agreement-popup h2 {
  margin: 0 0 14px;
  color: #111827;
  font-size: 20px;
}

.agreement-popup p {
  margin: 0 0 12px;
  color: #4b5563;
  font-size: 14px;
  line-height: 1.75;
}

.login-main-btn {
  height: 52px;
  border: 0;
  border-radius: 999px;
  background: linear-gradient(135deg, #0f5d4d, #16735f 68%, #b97728);
  box-shadow: 0 14px 28px rgba(22, 115, 95, 0.18);
  font-size: 17px;
}

.text-btn {
  display: block;
  width: 100%;
  margin-top: 18px;
  border: 0;
  color: #777f8b;
  background: transparent;
  font-size: 14px;
}

.hint {
  text-align: center;
  font-size: 12px;
  color: #9299a5;
}

@media (min-width: 860px) {
  .login-page {
    display: grid;
    grid-template-columns: 0.9fr 1fr;
    max-width: 1040px;
    min-height: calc(100vh - 56px);
    margin: 28px auto;
    overflow: hidden;
    border: 1px solid rgba(214, 225, 219, 0.94);
    border-radius: 30px;
    box-shadow: 0 24px 58px rgba(25, 74, 63, 0.12);
  }

  .portal-hero {
    min-height: auto;
    padding: 64px 42px;
  }

  .login-form {
    margin-top: 0;
    min-height: auto;
    padding: 70px 52px 42px;
    border-radius: 0;
  }
}
</style>

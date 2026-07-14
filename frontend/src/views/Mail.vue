<template>
  <div class="page mail-page">
    <section class="mail-hero">
      <div>
        <span>QQ Mail</span>
        <strong>{{ $t('emailCenter') }}</strong>
        <p>{{ status.message || status.hint || '请配置 QQ 邮箱授权码后使用真实收发件。' }}</p>
      </div>
      <van-button size="small" type="primary" :loading="loading" @click="load">{{ $t('refresh') }}</van-button>
    </section>

    <section class="card mail-config-card">
      <div class="row">
        <div>
          <strong>{{ status.configured ? '真实收发已启用' : '真实收发未启用' }}</strong>
          <p>{{ status.account || '未配置' }} · {{ status.smtp || 'smtp.qq.com:465' }} · {{ status.imap || 'imap.qq.com:993' }}</p>
        </div>
        <span :class="['mail-status', status.configured ? 'real' : 'demo']">
          {{ status.configured ? '真实模式' : '待配置' }}
        </span>
      </div>
      <van-button block plain type="primary" :loading="testing" :disabled="!status.configured" @click="testConnection">
        检测 QQ 邮箱连接
      </van-button>
      <p v-if="!status.configured" class="mail-help">
        QQ 邮箱必须在“设置-账户-POP3/IMAP/SMTP/Exchange/CardDAV/CalDAV 服务”里开启 IMAP/SMTP，并使用授权码，不是 QQ 密码。
      </p>
    </section>

    <section class="card compose-card">
      <h2>{{ $t('sendMail') }}</h2>
      <van-field v-model="form.to" :label="$t('recipient')" placeholder="example@qq.com" />
      <van-field v-model="form.subject" :label="$t('title')" :placeholder="$t('mailSubjectPlaceholder')" />
      <van-field v-model="form.content" rows="4" autosize type="textarea" :placeholder="$t('mailContentPlaceholder')" />
      <van-button block type="primary" :disabled="!status.configured" :loading="sending" @click="submit">
        {{ status.configured ? $t('send') : '请先配置 QQ 邮箱' }}
      </van-button>
    </section>

    <section class="card">
      <div class="row inbox-head">
        <h2>{{ $t('inbox') }}</h2>
        <van-button size="small" plain type="primary" :disabled="!status.configured" :loading="loadingInbox" @click="loadInbox">
          收取邮件
        </van-button>
      </div>
      <article v-for="item in inbox" :key="item.id" class="mail-item">
        <strong>{{ item.subject || '无主题' }}</strong>
        <small>{{ item.from || '未知发件人' }} · {{ formatTime(item.sentDate) }}</small>
        <p>{{ item.preview || '暂无正文预览' }}</p>
      </article>
      <van-empty v-if="!inbox.length" :description="status.configured ? $t('noMail') : '配置 QQ 邮箱后可查看真实收件箱'" />
    </section>
  </div>
</template>

<script>
import { Toast } from '@/utils/vantFeedback'
import { getMailInbox, getMailStatus, sendMail, testMailConnection } from '@/api'

const emailPattern = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/

export default {
  data() {
    return {
      loading: false,
      loadingInbox: false,
      sending: false,
      testing: false,
      status: {},
      inbox: [],
      form: {
        to: '',
        subject: '',
        content: ''
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const status = await getMailStatus()
        this.status = status.data || {}
        if (this.status.configured) {
          await this.loadInbox()
        } else {
          this.inbox = []
        }
      } finally {
        this.loading = false
      }
    },
    async loadInbox() {
      if (!this.status.configured) return
      this.loadingInbox = true
      try {
        const inbox = await getMailInbox({ limit: 8 })
        this.inbox = inbox.data || []
      } finally {
        this.loadingInbox = false
      }
    },
    async testConnection() {
      this.testing = true
      try {
        await testMailConnection()
        Toast.success('QQ 邮箱连接成功')
      } finally {
        this.testing = false
      }
    },
    async submit() {
      const error = this.validate()
      if (error) {
        Toast(error)
        return
      }
      this.sending = true
      try {
        await sendMail(this.form)
        Toast.success(this.$t('mailSent'))
        this.form = { to: '', subject: '', content: '' }
      } finally {
        this.sending = false
      }
    },
    validate() {
      if (!this.status.configured) return '请先配置 QQ 邮箱授权码'
      if (!emailPattern.test(this.form.to || '')) return '收件人邮箱格式有误'
      if (!this.form.subject || !this.form.subject.trim()) return '邮件主题不能为空'
      if (!this.form.content || !this.form.content.trim()) return '邮件正文不能为空'
      return ''
    },
    formatTime(value) {
      if (!value) return ''
      return String(value).replace('T', ' ').slice(0, 16)
    }
  }
}
</script>

<style scoped>
.mail-page {
  background:
    radial-gradient(circle at 88% 2%, rgba(216, 137, 45, 0.14), transparent 220px),
    linear-gradient(180deg, #edf7f3, #f3f6f4 220px);
}

.mail-hero {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  padding: 18px;
  border-radius: 20px;
  color: #fff;
  background:
    radial-gradient(circle at 92% 12%, rgba(255, 255, 255, 0.22), transparent 28%),
    linear-gradient(135deg, #102f29, #16735f 64%, #d8892d);
  box-shadow: 0 14px 28px rgba(22, 115, 95, 0.16);
}

.mail-hero span {
  opacity: 0.78;
  font-size: 12px;
}

.mail-hero strong {
  display: block;
  margin-top: 4px;
  font-size: 24px;
}

.mail-hero p {
  margin: 8px 0 0;
  opacity: 0.9;
  font-size: 12px;
  line-height: 1.55;
}

h2 {
  margin: 0 0 10px;
  font-size: 17px;
}

.mail-config-card {
  display: grid;
  gap: 10px;
}

.mail-config-card p,
.mail-help {
  margin: 5px 0 0;
  color: #667085;
  font-size: 12px;
  line-height: 1.55;
}

.compose-card .van-button {
  margin-top: 10px;
}

.inbox-head {
  margin-bottom: 10px;
}

.mail-status {
  flex: 0 0 auto;
  padding: 3px 8px;
  border-radius: 999px;
  font-size: 11px;
}

.mail-status.real {
  color: #0f8a48;
  background: #e9f9ef;
}

.mail-status.demo {
  color: #b25b00;
  background: #fff5e8;
}

.mail-item {
  padding: 12px 0;
  border-top: 1px solid #eef1f6;
}

.mail-item strong,
.mail-item small,
.mail-item p {
  display: block;
}

.mail-item small {
  margin-top: 5px;
  color: #7b8493;
  font-size: 11px;
}

.mail-item p {
  margin: 7px 0 0;
  color: #667085;
  font-size: 12px;
  line-height: 1.6;
}
</style>

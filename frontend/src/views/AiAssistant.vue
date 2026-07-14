<template>
  <div class="page">
    <div class="topbar">
      <div>
        <h1 class="title">{{ $t('aiAssistantTitle') }}</h1>
        <div class="subtle">{{ $t('aiAssistantSub') }}</div>
      </div>
      <van-button size="small" type="primary" icon="replay" @click="loadReport">{{ $t('refresh') }}</van-button>
    </div>

    <section class="score-panel">
      <div>
        <span class="score">{{ report.score || 0 }}</span>
        <span class="score-unit">{{ $t('point') }}</span>
      </div>
      <div>
        <strong>{{ $d(report.level) || $t('waitingAnalyze') }}</strong>
        <p>{{ $t('aiScoreDesc') }}</p>
      </div>
    </section>

    <div class="responsive-grid">
      <section class="card">
        <h2>{{ $t('smartSuggestions') }}</h2>
        <van-cell v-for="item in report.suggestions" :key="item" icon="checked" :title="$d(item)" />
        <van-empty v-if="!report.suggestions || report.suggestions.length === 0" :description="$t('noSuggestions')" />
      </section>

      <section class="card">
        <h2>{{ $t('riskTips') }}</h2>
        <van-cell v-for="item in report.risks" :key="item" icon="warning-o" :title="$d(item)" />
        <van-empty v-if="!report.risks || report.risks.length === 0" :description="$t('noRisks')" />
      </section>
    </div>

    <section class="card">
      <h2>{{ $t('textPolish') }}</h2>
      <van-field v-model="polishForm.scene" :label="$t('scene')" :placeholder="$t('polishScenePlaceholder')" />
      <van-field v-model="polishForm.text" rows="3" autosize type="textarea" :placeholder="$t('polishTextPlaceholder')" />
      <van-button block type="primary" icon="edit" @click="polish">{{ $t('generateFormal') }}</van-button>
      <div v-if="polishResult.polished" class="ai-result">
        {{ polishResult.polished }}
      </div>
    </section>

    <section class="card">
      <h2>{{ $t('businessQa') }}</h2>
      <van-field v-model="question" rows="2" autosize type="textarea" :placeholder="$t('questionPlaceholder')" />
      <van-button block plain type="primary" icon="bulb-o" @click="ask">{{ $t('askAi') }}</van-button>
      <div v-if="answer.answer" class="ai-result">
        <p>{{ $d(answer.answer) }}</p>
        <van-tag v-for="item in answer.recommendedActions" :key="item" plain type="success">{{ $d(item) }}</van-tag>
      </div>
    </section>
  </div>
</template>

<script>
import { askAi, getAiProfileReport, polishText } from '@/api'

export default {
  data() {
    return {
      report: {},
      polishForm: {
        scene: '',
        text: ''
      },
      polishResult: {},
      question: '',
      answer: {}
    }
  },
  created() {
    this.loadReport()
  },
  methods: {
    async loadReport() {
      const res = await getAiProfileReport()
      this.report = res.data || {}
    },
    async polish() {
      const res = await polishText(this.polishForm)
      this.polishResult = res.data || {}
    },
    async ask() {
      const res = await askAi({ question: this.question })
      this.answer = res.data || {}
    }
  }
}
</script>

<style scoped>
h2 {
  margin: 0 0 10px;
  font-size: 17px;
}

.score-panel {
  display: grid;
  grid-template-columns: 96px 1fr;
  gap: 14px;
  align-items: center;
  margin-bottom: 12px;
  padding: 18px 14px;
  border-radius: 22px;
  color: #fff;
  background: linear-gradient(135deg, #16735f, #2d806f 52%, #d7802f);
  box-shadow: 0 10px 26px rgba(22, 115, 95, 0.2);
}

.score {
  font-size: 46px;
  font-weight: 900;
  line-height: 1;
}

.score-unit {
  margin-left: 2px;
  font-size: 13px;
}

.score-panel p {
  margin: 6px 0 0;
  opacity: 0.9;
  font-size: 13px;
}

.ai-result {
  margin-top: 12px;
  padding: 12px;
  border: 1px solid #d9e4dc;
  border-radius: 16px;
  background: #f8fbf9;
  line-height: 1.65;
}

.van-tag {
  margin: 6px 6px 0 0;
}
</style>

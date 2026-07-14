<template>
  <nav class="section-anchor" :aria-label="ariaLabel">
    <span class="anchor-track" aria-hidden="true"></span>
    <button
      v-for="item in items"
      :key="item.id"
      type="button"
      :class="['anchor-item', { active: activeId === item.id }]"
      :aria-current="activeId === item.id ? 'location' : undefined"
      @click="scrollToSection(item.id)"
    >
      <span class="anchor-dot" aria-hidden="true"></span>
      <span>{{ item.label }}</span>
    </button>
  </nav>
</template>

<script setup>
import { computed } from 'vue'
import { useSectionAnchor } from '@/composables/useSectionAnchor'

const props = defineProps({
  items: {
    type: Array,
    default: () => []
  },
  ariaLabel: {
    type: String,
    default: 'Section navigation'
  }
})

const sectionIds = computed(() => props.items.map(item => item.id))
const { activeId, scrollToSection } = useSectionAnchor(sectionIds.value)
</script>

<style scoped>
.section-anchor {
  position: sticky;
  top: 0;
  z-index: 42;
  display: flex;
  gap: 6px;
  margin: 10px 0 12px;
  padding: 7px;
  overflow-x: auto;
  border: 1px solid rgba(207, 220, 213, 0.94);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 10px 24px rgba(29, 65, 56, 0.08);
  scrollbar-width: none;
}

.section-anchor::-webkit-scrollbar {
  display: none;
}

.anchor-track {
  display: none;
}

.anchor-item {
  position: relative;
  flex: 1 0 auto;
  min-width: 96px;
  min-height: 40px;
  padding: 0 13px;
  border: 0;
  border-radius: 12px;
  color: #66746f;
  background: transparent;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
}

.anchor-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 7px;
  border-radius: 50%;
  background: #bdc9c3;
  vertical-align: 1px;
}

.anchor-item.active {
  color: #fff;
  background: linear-gradient(135deg, #16735f, #0f8d70);
  box-shadow: 0 8px 16px rgba(22, 115, 95, 0.18);
}

.anchor-item.active .anchor-dot {
  background: #ffd58f;
  box-shadow: 0 0 0 4px rgba(255, 213, 143, 0.18);
}

@media (hover: hover) {
  .anchor-item:not(.active):hover {
    color: #16735f;
    background: #edf8f4;
  }
}

@media (min-width: 1540px) {
  .section-anchor {
    position: fixed;
    top: 132px;
    right: 42px;
    display: grid;
    width: 158px;
    gap: 2px;
    margin: 0;
    padding: 12px 10px;
    overflow: visible;
  }

  .anchor-track {
    position: absolute;
    top: 26px;
    bottom: 26px;
    left: 22px;
    display: block;
    width: 1px;
    background: #dce5df;
  }

  .anchor-item {
    min-width: 0;
    padding: 0 10px;
    text-align: left;
  }
}
</style>

import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'

export function useSectionAnchor(sectionIds, offset = 108) {
  const activeId = ref(sectionIds[0] || '')
  let ticking = false

  const updateActiveSection = () => {
    let current = sectionIds[0] || ''

    sectionIds.forEach(id => {
      const element = document.getElementById(id)
      if (element && element.getBoundingClientRect().top <= offset) {
        current = id
      }
    })

    activeId.value = current
    ticking = false
  }

  const onScroll = () => {
    if (ticking) return
    ticking = true
    window.requestAnimationFrame(updateActiveSection)
  }

  const scrollToSection = id => {
    const element = document.getElementById(id)
    if (!element) return

    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    element.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'start' })
    activeId.value = id
  }

  onMounted(async () => {
    await nextTick()
    updateActiveSection()
    window.addEventListener('scroll', onScroll, { passive: true })
    window.addEventListener('resize', onScroll, { passive: true })
  })

  onBeforeUnmount(() => {
    window.removeEventListener('scroll', onScroll)
    window.removeEventListener('resize', onScroll)
  })

  return { activeId, scrollToSection }
}

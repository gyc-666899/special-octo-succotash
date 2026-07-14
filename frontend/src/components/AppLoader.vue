<template>
  <div class="app-loader" role="status" aria-live="polite">
    <div class="loader-machine" aria-hidden="true">
      <span class="loader-ring"></span>
      <span class="loader-core">C</span>
      <i></i><i></i><i></i>
    </div>
    <strong>{{ label }}</strong>
    <span class="loader-line"><i></i></span>
  </div>
</template>

<script setup>
defineProps({
  label: {
    type: String,
    default: 'Loading'
  }
})
</script>

<style scoped>
.app-loader {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 14px;
  color: #17362e;
  background:
    radial-gradient(circle at 50% 42%, rgba(22, 115, 95, 0.12), transparent 210px),
    #f6faf8;
}

.loader-machine {
  position: relative;
  display: grid;
  place-items: center;
  width: 84px;
  height: 84px;
}

.loader-ring {
  position: absolute;
  inset: 0;
  border: 3px solid rgba(22, 115, 95, 0.12);
  border-top-color: #16735f;
  border-right-color: #d8892d;
  border-radius: 50%;
  animation: loader-spin 900ms linear infinite;
}

.loader-core {
  display: grid;
  place-items: center;
  width: 54px;
  height: 54px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(145deg, #173f35, #16735f);
  box-shadow: 0 12px 24px rgba(22, 115, 95, 0.2);
  font-size: 22px;
  font-weight: 900;
}

.loader-machine i {
  position: absolute;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #d8892d;
  animation: loader-pulse 800ms ease-in-out infinite alternate;
}

.loader-machine i:nth-of-type(1) { left: -4px; animation-delay: 0ms; }
.loader-machine i:nth-of-type(2) { bottom: -4px; animation-delay: 140ms; }
.loader-machine i:nth-of-type(3) { right: -4px; animation-delay: 280ms; }

.app-loader strong {
  font-size: 14px;
  letter-spacing: 0.08em;
}

.loader-line {
  width: 148px;
  height: 4px;
  overflow: hidden;
  border-radius: 999px;
  background: #dce8e2;
}

.loader-line i {
  display: block;
  width: 46%;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #16735f, #d8892d);
  animation: loader-slide 900ms ease-in-out infinite;
}

@keyframes loader-spin { to { transform: rotate(360deg); } }
@keyframes loader-pulse { to { transform: scale(1.55); opacity: 0.35; } }
@keyframes loader-slide { from { transform: translateX(-105%); } to { transform: translateX(220%); } }

@media (prefers-reduced-motion: reduce) {
  .loader-ring,
  .loader-machine i,
  .loader-line i {
    animation: none;
  }
}
</style>

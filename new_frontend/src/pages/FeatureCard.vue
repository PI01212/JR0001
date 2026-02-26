<!-- components/FeatureCard.vue -->
<template>
  <div class="feature-card" :style="{ borderColor: color }" @click="onClick">
    <div class="icon" :style="{ backgroundColor: color + '20' }">
      {{ icon }}
    </div>
    <div class="title">{{ title }}</div>
  </div>
</template>

<script setup>
defineProps({
  title: String,
  icon: String,
  color: { type: String, default: '#2563EB' }
})
const emit = defineEmits(['click'])
const onClick = () => emit('click')
</script>

<style scoped>
.feature-card {
  padding: 20px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  background: white;
}
.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.15);
}
.icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-bottom: 12px;
}
.title {
  font-weight: 600;
  color: #1e293b;
}
</style>
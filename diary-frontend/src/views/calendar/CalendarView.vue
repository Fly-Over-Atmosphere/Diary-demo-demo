<template>
  <div class="calendar-view">
    <el-card>
      <template #header>
        <span>主题日历</span>
      </template>
      <CalendarComponent />
    </el-card>
  </div>
</template>

<script setup>
import CalendarComponent from '@/components/CalendarComponent.vue'
</script>

<style scoped>
.calendar-view {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}
</style>
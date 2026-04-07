<template>
  <div class="theme-switch">
    <el-form-item label="主题设置">
      <el-select 
        v-model="currentTheme" 
        placeholder="选择主题" 
        @change="handleThemeChange"
      >
        <el-option 
          v-for="theme in themes" 
          :key="theme.value" 
          :label="theme.label" 
          :value="theme.value"
        />
      </el-select>
    </el-form-item>
  </div>
</template>

<script setup>
import { useThemeStore } from '@/store/theme'
import { computed } from 'vue'

const themeStore = useThemeStore()

const currentTheme = computed({
  get: () => themeStore.currentTheme,
  set: (value) => themeStore.switchTheme(value)
})

const themes = computed(() => themeStore.themes)

const handleThemeChange = (value) => {
  themeStore.switchTheme(value)
}
</script>

<style scoped>
.theme-switch {
  margin: 20px 0;
}
</style>
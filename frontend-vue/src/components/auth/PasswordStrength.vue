<template>
  <div class="flex flex-col gap-2">
    <div class="flex items-center gap-2">
      <div class="flex flex-1 gap-1">
        <div
          v-for="i in [0, 1, 2, 3]"
          :key="i"
          :class="[
            'h-1 flex-1 rounded-full transition-colors',
            i < passed ? barColor : 'bg-muted'
          ]"
        ></div>
      </div>
      <span
        :class="[
          'text-xs font-medium',
          passed <= 1
            ? 'text-destructive'
            : passed <= 2
              ? 'text-chart-5'
              : 'text-primary'
        ]"
      >
        {{ strength }}
      </span>
    </div>
    <div class="flex flex-wrap gap-x-3 gap-y-1">
      <span
        v-for="check in checks"
        :key="check.label"
        :class="[
          'text-xs',
          check.pass ? 'text-primary' : 'text-muted-foreground'
        ]"
      >
        {{ check.pass ? "+" : "-" }} {{ check.label }}
      </span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  password: {
    type: String,
    required: true
  }
})

const checks = computed(() => [
  { label: "至少8位", pass: props.password.length >= 8 },
  { label: "包含字母", pass: /[a-zA-Z]/.test(props.password) },
  { label: "包含数字", pass: /\d/.test(props.password) },
  { label: "包含特殊字符", pass: /[^a-zA-Z0-9]/.test(props.password) },
])

const passed = computed(() => checks.value.filter((c) => c.pass).length)

const strength = computed(() => {
  const p = passed.value
  return p <= 1 ? "弱" : p <= 2 ? "中" : p <= 3 ? "强" : "极强"
})

const barColor = computed(() => {
  const p = passed.value
  const colors = ["bg-destructive", "bg-yellow-500", "bg-primary", "bg-emerald-500"]
  return colors[Math.min(p - 1, 3)] || "bg-muted"
})
</script>

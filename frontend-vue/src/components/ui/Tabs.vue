<template>
  <div :class="cn('flex flex-col gap-2', $attrs.class)">
    <slot />
  </div>
</template>

<script setup>
import { provide, ref, watch } from 'vue'
import { cn } from '@/lib/utils'

const props = defineProps({
  modelValue: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['update:modelValue'])

provide('tabs', {
  value: props.modelValue,
  changeTab: (val) => emit('update:modelValue', val)
})

watch(() => props.modelValue, (newVal) => {
  // 可以在这里添加额外的逻辑
})
</script>

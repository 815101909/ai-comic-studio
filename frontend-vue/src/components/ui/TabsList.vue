<template>
  <div
    :class="cn(
      'bg-muted text-muted-foreground inline-flex h-9 w-fit items-center justify-center rounded-lg p-1',
      $attrs.class
    )"
  >
    <slot />
  </div>
</template>

<script setup>
import { cn } from '@/lib/utils'
</script>

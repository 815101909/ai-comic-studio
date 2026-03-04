<template>
  <section class="border-t border-border/40 bg-secondary/30 py-24">
    <div class="mx-auto max-w-3xl px-6 text-center">
      <h2 class="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
        准备好开始创作了吗？
      </h2>
      <p class="mx-auto mb-8 max-w-lg text-pretty text-muted-foreground">
        无需任何绘画技能，只需要你的创意想法，AI帮你完成一切
      </p>
      <router-link to="/create">
        <Button size="lg" class="gap-2 bg-primary px-10 text-primary-foreground hover:bg-primary/90">
          <Sparkles class="h-4 w-4" />
          立即开始创作
          <ArrowRight class="h-4 w-4" />
        </Button>
      </router-link>
    </div>
  </section>
</template>

<script setup>
import { Sparkles, ArrowRight } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'
</script>

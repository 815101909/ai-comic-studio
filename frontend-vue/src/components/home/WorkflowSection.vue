<template>
  <section class="py-24">
    <div class="mx-auto max-w-3xl px-6">
      <div class="mb-12 text-center">
        <h2 class="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
          简单五步，完成创作
        </h2>
        <p class="mx-auto max-w-lg text-pretty text-muted-foreground">
          清晰的创作流程，让复杂的漫剧制作变得简单直观
        </p>
      </div>
      <div class="flex flex-col gap-4">
        <div v-for="(item, index) in steps" :key="item.step">
          <div class="flex items-start gap-5 rounded-xl border border-border/40 bg-card p-5 transition-all duration-300 hover:border-primary/30">
            <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary/10 text-sm font-bold text-primary">
              {{ item.step }}
            </div>
            <div>
              <h3 class="mb-1 text-base font-semibold text-card-foreground">{{ item.title }}</h3>
              <p class="text-sm leading-relaxed text-muted-foreground">{{ item.description }}</p>
            </div>
          </div>
          <div v-if="index < steps.length - 1" class="flex justify-center py-1">
            <ArrowDown class="h-4 w-4 text-muted-foreground/40" />
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ArrowDown } from 'lucide-vue-next'

const steps = [
  {
    step: '01',
    title: '输入故事灵感',
    description: '写下你的创意想法，哪怕只是一句话的灵感也可以。',
  },
  {
    step: '02',
    title: 'AI扩写完善',
    description: 'DeepSeek大模型帮你将灵感扩展为完整的故事脚本。',
  },
  {
    step: '03',
    title: '生成封面与角色',
    description: 'AI自动生成精美封面图和角色形象设计。',
  },
  {
    step: '04',
    title: '分镜画面生成',
    description: '根据故事自动拆解分镜，逐帧生成高质量画面。',
  },
  {
    step: '05',
    title: '视频化输出',
    description: '将画面转换为动态视频，添加镜头运动效果，完成漫剧制作。',
  },
]
</script>

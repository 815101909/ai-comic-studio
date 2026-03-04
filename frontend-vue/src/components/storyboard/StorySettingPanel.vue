<template>
  <main class="mx-auto max-w-5xl px-4 py-8 lg:px-8">
    <h2 class="mb-6 text-xl font-bold text-foreground">故事设定</h2>
    <div class="grid gap-6 lg:grid-cols-[300px_1fr]">
      <div class="flex flex-col gap-4">
        <div class="overflow-hidden rounded-xl border border-border bg-card">
          <div class="relative aspect-[3/4] bg-secondary">
            <img
              v-if="coverUrl"
              :src="coverUrl"
              :alt="title"
              class="h-full w-full object-cover"
            />
            <div v-else class="flex h-full flex-col items-center justify-center">
              <BookOpen class="mb-2 h-10 w-10 text-muted-foreground/30" />
              <p class="text-xs text-muted-foreground">暂无封面</p>
            </div>
          </div>
        </div>
        <div class="rounded-xl border border-border bg-card p-4">
          <div class="mb-3 text-xs font-medium text-muted-foreground">
            角色列表
          </div>
          <div v-if="characters.length === 0" class="text-xs text-muted-foreground">
            暂无角色信息
          </div>
          <div v-else class="flex flex-col gap-3">
            <div
              v-for="(char, index) in characters"
              :key="`${index}-${char.name || '角色'}`"
              class="flex items-start gap-3 rounded-lg border border-border/60 bg-secondary/20 p-3"
            >
              <div class="h-9 w-9 overflow-hidden rounded-full bg-secondary">
                <img
                  v-if="char.imageUrl"
                  :src="char.imageUrl"
                  :alt="char.name || '角色'"
                  class="h-full w-full object-cover"
                />
                <div v-else class="flex h-full w-full items-center justify-center text-xs font-semibold text-muted-foreground">
                  {{ (char.name || '角色').slice(0, 1) }}
                </div>
              </div>
              <div class="flex-1">
                <div class="text-sm font-semibold text-foreground">
                  {{ char.name || '未命名角色' }}
                </div>
                <div class="mt-1 text-xs leading-relaxed text-muted-foreground">
                  {{ char.description || '暂无描述' }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="flex flex-col gap-5">
        <div class="rounded-xl border border-border bg-card p-5">
          <div class="mb-1 flex items-center gap-2 text-xs font-medium text-muted-foreground">
            <BookOpen class="h-3.5 w-3.5" />
            作品标题
          </div>
          <p class="text-lg font-semibold text-foreground">{{ title }}</p>
        </div>
        <div class="rounded-xl border border-border bg-card p-5">
          <div class="mb-1 flex items-center gap-2 text-xs font-medium text-muted-foreground">
            <Tag class="h-3.5 w-3.5" />
            故事类型
          </div>
          <p class="text-foreground">{{ genre || "未设置" }}</p>
        </div>
        <div class="rounded-xl border border-border bg-card p-5">
          <div class="mb-2 flex items-center gap-2 text-xs font-medium text-muted-foreground">
            <FileText class="h-3.5 w-3.5" />
            完整故事
          </div>
          <p class="whitespace-pre-wrap text-sm leading-relaxed text-foreground/90">
            {{ story || "暂无故事内容" }}
          </p>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { BookOpen, Tag, FileText } from 'lucide-vue-next'

defineProps({
  title: {
    type: String,
    required: true
  },
  genre: {
    type: String,
    required: true
  },
  story: {
    type: String,
    required: true
  },
  coverUrl: {
    type: String,
    required: true
  },
  characters: {
    type: Array,
    default: () => []
  }
})
</script>

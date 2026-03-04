<template>
  <div class="min-h-screen bg-background">
    <div class="pt-16"></div>
    <main class="mx-auto max-w-6xl px-6 py-8">
      <div class="mb-6 flex items-center justify-between">
        <h1 class="text-2xl font-bold text-foreground">创作中心</h1>
        <router-link to="/create">
          <Button class="gap-2 bg-primary text-black hover:bg-primary/90">
            <Sparkles class="h-4 w-4" />
            新建项目
          </Button>
        </router-link>
      </div>

      <div v-if="loading" class="flex items-center justify-center py-20 text-muted-foreground">
        加载中...
      </div>

      <div v-else>
        <div v-if="projects.length === 0" class="rounded-xl border border-border bg-card p-8 text-center text-muted-foreground">
          暂无作品，点击右上角“新建项目”开始创作吧
        </div>
        <div v-else class="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          <div
            v-for="p in projects"
            :key="p.id"
            class="rounded-xl border border-border/60 bg-card p-4 shadow-sm"
          >
            <div class="relative aspect-[16/9] overflow-hidden rounded-lg bg-secondary">
              <img v-if="p.coverUrl" :src="p.coverUrl" class="h-full w-full object-cover" alt="cover" />
              <div v-else class="flex h-full items-center justify-center text-muted-foreground/60 text-sm">无封面</div>
            </div>
            <div class="mt-3 flex items-center justify-between">
              <div>
                <div class="text-base font-semibold text-foreground line-clamp-1">{{ p.title }}</div>
                <div class="mt-0.5 text-xs text-muted-foreground">状态：{{ p.status }} · 分镜：{{ p.sceneCount || 0 }}</div>
              </div>
              <router-link :to="`/storyboard?projectId=${p.id}&from=studio`">
                <Button size="sm" variant="outline">继续</Button>
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
  </template>

<script setup>
import { ref, onMounted } from 'vue'
import Button from '@/components/ui/Button.vue'
import { Sparkles } from 'lucide-vue-next'

const loading = ref(true)
const projects = ref([])

onMounted(async () => {
  try {
    const res = await fetch('http://localhost:8081/api/projects', {
      credentials: 'include'
    })
    const data = await res.json()
    projects.value = data.projects || []
  } catch (e) {
  } finally {
    loading.value = false
  }
})
</script>

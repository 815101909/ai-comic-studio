<template>
  <footer class="border-t border-border/40 bg-background">
    <div class="mx-auto max-w-7xl px-6 py-12">
      <div class="flex flex-col items-center justify-between gap-6 md:flex-row">
        <div class="flex items-center gap-2.5">
          <div class="flex h-8 w-8 items-center justify-center rounded-lg bg-primary">
            <Film class="h-4 w-4 text-primary-foreground" />
          </div>
          <span class="text-base font-bold text-foreground">MangaAI</span>
        </div>

        <nav class="flex flex-wrap items-center justify-center gap-6">
          <router-link to="/" class="text-sm text-muted-foreground transition-colors hover:text-foreground">
            首页
          </router-link>
          <router-link to="/create" class="text-sm text-muted-foreground transition-colors hover:text-foreground">
            创作中心
          </router-link>
          <router-link to="#" class="text-sm text-muted-foreground transition-colors hover:text-foreground">
            帮助文档
          </router-link>
          <router-link to="#" class="text-sm text-muted-foreground transition-colors hover:text-foreground">
            隐私政策
          </router-link>
        </nav>

        <p class="text-sm text-muted-foreground">
          &copy; 2026 MangaAI. All rights reserved.
        </p>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { Film } from 'lucide-vue-next'
</script>

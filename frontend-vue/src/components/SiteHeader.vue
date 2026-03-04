<template>
  <header class="fixed top-0 left-0 right-0 z-50 border-b border-border/40 bg-background/80 backdrop-blur-xl">
    <div class="mx-auto flex h-16 max-w-7xl items-center justify-between px-6">
      <router-link to="/" class="flex items-center gap-2.5">
        <div class="flex h-9 w-9 items-center justify-center rounded-lg bg-primary">
          <Film class="h-5 w-5 text-black" />
        </div>
        <span class="text-lg font-bold tracking-tight text-foreground">MangaAI</span>
      </router-link>

      <nav class="hidden items-center gap-8 md:flex">
        <router-link to="/" class="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">
          首页
        </router-link>
        <router-link to="/studio" class="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">
          创作中心
        </router-link>
        <router-link to="/#showcase" class="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">
          作品展示
        </router-link>
      </nav>

      <div class="hidden items-center gap-3 md:flex">
        <template v-if="authState.user">
          <div class="relative" @mouseenter="openMenu" @mouseleave="scheduleCloseMenu">
            <button type="button" class="flex items-center gap-2" aria-haspopup="menu" :aria-expanded="userMenuOpen" @click="userMenuOpen = !userMenuOpen">
              <div class="h-8 w-8 rounded-full bg-primary text-black flex items-center justify-center font-bold">
                {{ initials }}
              </div>
              <span class="text-sm font-medium text-foreground">{{ displayName }}</span>
              <ChevronDown class="h-4 w-4 text-muted-foreground" />
            </button>
            <div v-show="userMenuOpen" class="absolute right-0 top-full mt-1 w-40 rounded-lg border border-border bg-popover text-popover-foreground shadow-xl z-50" @mouseenter="openMenu" @mouseleave="scheduleCloseMenu">
              <div class="py-1">
                <router-link to="/profile" class="block w-full text-left px-3 py-1.5 text-sm hover:bg-secondary/60">
                  个人信息
                </router-link>
                <button class="w-full text-left px-3 py-1.5 text-sm text-destructive hover:bg-secondary/60" @click="logout">
                  退出
                </button>
              </div>
            </div>
          </div>
        </template>
        <template v-else>
          <router-link to="/login">
            <Button variant="ghost" size="sm" class="text-muted-foreground hover:text-foreground">
              登录
            </Button>
          </router-link>
        </template>
        <router-link to="/create">
          <Button size="sm" class="gap-1.5 bg-primary text-black hover:bg-primary/90">
            <Sparkles class="h-3.5 w-3.5 text-black" />
            开始创作
          </Button>
        </router-link>
      </div>

      <button
        class="md:hidden text-foreground"
        @click="mobileMenuOpen = !mobileMenuOpen"
        aria-label="切换菜单"
      >
        <X v-if="mobileMenuOpen" class="h-6 w-6" />
        <Menu v-else class="h-6 w-6" />
      </button>
    </div>

    <div v-if="mobileMenuOpen" class="border-t border-border/40 bg-background/95 backdrop-blur-xl md:hidden">
      <nav class="flex flex-col gap-1 p-4">
        <router-link to="/" class="rounded-lg px-4 py-2.5 text-sm font-medium text-foreground hover:bg-secondary" @click="mobileMenuOpen = false">
          首页
        </router-link>
        <router-link to="/studio" class="rounded-lg px-4 py-2.5 text-sm font-medium text-foreground hover:bg-secondary" @click="mobileMenuOpen = false">
          创作中心
        </router-link>
        <router-link to="/#showcase" class="rounded-lg px-4 py-2.5 text-sm font-medium text-foreground hover:bg-secondary" @click="mobileMenuOpen = false">
          作品展示
        </router-link>
        <div class="mt-2 flex flex-col gap-2 border-t border-border/40 pt-3">
          <template v-if="authState.user">
            <div class="flex items-center justify-between">
              <div class="flex items-center gap-2">
                <div class="h-8 w-8 rounded-full bg-primary text-black flex items-center justify-center font-bold">
                  {{ initials }}
                </div>
                <span class="text-sm font-medium text-foreground">{{ displayName }}</span>
              </div>
              <Button variant="ghost" size="sm" class="justify-start text-muted-foreground" @click="logout; mobileMenuOpen=false">
                退出
              </Button>
            </div>
          </template>
          <template v-else>
            <router-link to="/login" class="w-full" @click="mobileMenuOpen = false">
              <Button variant="ghost" size="sm" class="justify-start text-muted-foreground">
                登录
              </Button>
            </router-link>
          </template>
          <router-link to="/create">
            <Button size="sm" class="w-full gap-1.5 bg-primary text-black">
              <Sparkles class="h-3.5 w-3.5 text-black" />
              开始创作
            </Button>
          </router-link>
        </div>
      </nav>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Film, Menu, X, Sparkles, ChevronDown } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'
import { authState, fetchMe, logout } from '@/lib/auth'

const mobileMenuOpen = ref(false)
const userMenuOpen = ref(false)
let closeTimer
const openMenu = () => {
  if (closeTimer) {
    clearTimeout(closeTimer)
    closeTimer = null
  }
  userMenuOpen.value = true
}
const scheduleCloseMenu = () => {
  if (closeTimer) clearTimeout(closeTimer)
  closeTimer = setTimeout(() => {
    userMenuOpen.value = false
    closeTimer = null
  }, 150)
}

onMounted(() => {
  fetchMe()
})

const displayName = computed(() => {
  if (!authState.user) return ''
  return authState.user.nickname || authState.user.email
})

const initials = computed(() => {
  const name = displayName.value
  if (!name) return ''
  const parts = name.split('@')[0]
  return parts.slice(0, 1).toUpperCase()
})
</script>

<template>
  <div class="flex min-h-screen">
    <!-- Left - Decorative Panel -->
    <div class="relative hidden w-1/2 lg:block bg-muted">
      <div class="absolute inset-0 bg-cover bg-center" style="background-image: url('/images/auth-bg.jpg')"></div>
      <div class="absolute inset-0 bg-gradient-to-r from-background/20 to-background"></div>
      <div class="absolute inset-0 bg-gradient-to-t from-background via-transparent to-background/60"></div>

      <!-- Brand Overlay -->
      <div class="relative z-10 flex h-full flex-col justify-between p-10">
        <router-link to="/" class="flex items-center gap-2.5">
          <div class="flex h-9 w-9 items-center justify-center rounded-lg bg-primary">
            <Film class="h-5 w-5 text-black" />
          </div>
          <span class="text-lg font-bold tracking-tight text-foreground">
            MangaAI
          </span>
        </router-link>

        <div class="max-w-md">
          <h2 class="text-3xl font-bold leading-tight text-foreground text-balance">
            用AI释放你的创作力
          </h2>
          <p class="mt-3 text-base leading-relaxed text-muted-foreground">
            从故事构思到分镜视频，一站式AI漫剧创作平台，让每个人都能成为漫剧大师。
          </p>
          <div class="mt-8 flex gap-8">
            <div v-for="stat in stats" :key="stat.label">
              <div class="text-xl font-bold text-primary">{{ stat.value }}</div>
              <div class="mt-0.5 text-xs text-muted-foreground">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Right - Auth Forms -->
    <div class="flex w-full flex-col lg:w-1/2 bg-background">
      <!-- Top Bar -->
      <div class="flex items-center justify-between p-6">
        <router-link
          to="/"
          class="flex items-center gap-2 text-sm text-muted-foreground transition-colors hover:text-foreground"
        >
          <ArrowLeft class="h-4 w-4" />
          返回首页
        </router-link>
        <!-- Mobile logo -->
        <router-link to="/" class="flex items-center gap-2 lg:hidden">
          <div class="flex h-8 w-8 items-center justify-center rounded-lg bg-primary">
            <Film class="h-4 w-4 text-primary-foreground" />
          </div>
          <span class="text-base font-bold text-foreground">MangaAI</span>
        </router-link>
      </div>

      <!-- Form Area -->
      <div class="flex flex-1 items-center justify-center px-6 pb-12">
        <div class="w-full max-w-sm">
          <div class="flex flex-col gap-2 mb-8">
            <div class="grid w-full grid-cols-2 bg-muted p-1 rounded-lg">
              <button
                v-for="t in ['login', 'register']"
                :key="t"
                @click="tab = t"
                :class="[
                  'inline-flex items-center justify-center whitespace-nowrap rounded-md px-3 py-1.5 text-sm font-medium ring-offset-background transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50',
                  tab === t ? 'bg-background text-foreground shadow-sm' : 'hover:bg-background/50 hover:text-foreground text-muted-foreground'
                ]"
              >
                {{ t === 'login' ? '登录' : '注册' }}
              </button>
            </div>
          </div>

          <div v-if="tab === 'login'">
            <LoginForm @switch-to-register="tab = 'register'" />
          </div>

          <div v-if="tab === 'register'">
            <RegisterForm @switch-to-login="tab = 'login'" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Film, ArrowLeft } from 'lucide-vue-next'
import LoginForm from '@/components/auth/LoginForm.vue'
import RegisterForm from '@/components/auth/RegisterForm.vue'

const tab = ref('login')

const stats = [
  { value: "50,000+", label: "创作者" },
  { value: "120,000+", label: "已生成作品" },
  { value: "98%", label: "好评率" }
]
</script>

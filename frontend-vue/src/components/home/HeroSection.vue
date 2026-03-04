<template>
  <section class="relative min-h-[90vh] flex items-center justify-center overflow-hidden">
    <div class="absolute inset-0">
      <img
        src="/images/hero-bg.jpg"
        alt="AI漫剧平台背景"
        class="h-full w-full object-cover opacity-20"
      />
      <div class="absolute inset-0 bg-gradient-to-b from-background/80 via-background/60 to-background" />
      <div class="absolute inset-0 bg-gradient-to-r from-primary/10 via-transparent to-accent/5" />
    </div>

    <div class="relative z-10 mx-auto max-w-4xl px-6 text-center">
      <div class="mb-6 inline-flex items-center gap-2 rounded-full border border-primary/30 bg-primary/10 px-4 py-1.5">
        <Sparkles class="h-3.5 w-3.5 text-primary" />
        <span class="text-xs font-medium text-primary">AI 驱动的漫剧创作平台</span>
      </div>

      <h1 class="mb-6 text-balance text-4xl font-bold leading-tight tracking-tight text-foreground md:text-6xl lg:text-7xl">
        用AI释放你的
        <span class="bg-gradient-to-r from-primary to-accent bg-clip-text text-transparent">
          漫剧创意
        </span>
      </h1>

      <p class="mx-auto mb-10 max-w-2xl text-pretty text-base leading-relaxed text-muted-foreground md:text-lg">
        从灵感到成片，AI全程协助。智能扩写故事、自动生成角色、一键创建分镜画面与动态视频，让每个人都能成为漫剧创作者。
      </p>

      <div class="flex flex-col items-center justify-center gap-4 sm:flex-row">
        <router-link to="/create">
          <Button size="lg" class="gap-2 bg-primary px-8 text-black hover:bg-primary/90">
            <Sparkles class="h-4 w-4" />
            <span class="font-semibold">开始创作</span>
            <ArrowRight class="h-4 w-4" />
          </Button>
        </router-link>
        <router-link to="/#showcase">
          <Button size="lg" variant="outline" class="gap-2 border-border/60 text-foreground hover:bg-secondary">
            <Play class="h-4 w-4" />
            <span class="font-semibold">观看示例</span>
          </Button>
        </router-link>
      </div>

      <div class="mt-16 flex items-center justify-center gap-8 text-sm text-muted-foreground">
        <div class="flex flex-col items-center gap-1">
          <span class="relative text-2xl font-bold text-foreground" :class="{ 'flip-up': statsAnimating.works }">
            {{ animatedStats.works }}
            <span v-if="statsAnimating.works" class="absolute inset-0 text-2xl font-bold text-primary/30 blur-[1px]">
              {{ animatedStats.works }}
            </span>
          </span>
          <span>作品生成</span>
        </div>
        <div class="h-8 w-px bg-border/60" />
        <div class="flex flex-col items-center gap-1">
          <span class="relative text-2xl font-bold text-foreground" :class="{ 'flip-up': statsAnimating.creators }">
            {{ animatedStats.creators }}
            <span v-if="statsAnimating.creators" class="absolute inset-0 text-2xl font-bold text-primary/30 blur-[1px]">
              {{ animatedStats.creators }}
            </span>
          </span>
          <span>创作者</span>
        </div>
        <div class="h-8 w-px bg-border/60" />
        <div class="flex flex-col items-center gap-1">
          <span class="relative text-2xl font-bold text-foreground" :class="{ 'flip-up': statsAnimating.styles }">
            {{ animatedStats.styles }}
            <span v-if="statsAnimating.styles" class="absolute inset-0 text-2xl font-bold text-primary/30 blur-[1px]">
              {{ animatedStats.styles }}
            </span>
          </span>
          <span>风格模板</span>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ArrowRight, Sparkles, Play } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'

const animatedStats = reactive({
  works: '0+',
  creators: '0+',
  styles: '0+'
})
const statsAnimating = reactive({
  works: false,
  creators: false,
  styles: false
})

const animateStat = (key, target, duration = 600) => {
  const start = performance.now()
  statsAnimating[key] = true
  const tick = (now) => {
    const progress = Math.min((now - start) / duration, 1)
    const value = Math.floor(progress * target)
    animatedStats[key] = `${value}${key === 'styles' ? '+' : 'K+'}`
    if (progress < 1) {
      requestAnimationFrame(tick)
    } else {
      statsAnimating[key] = false
    }
  }
  requestAnimationFrame(tick)
}

onMounted(() => {
  animateStat('works', 10)
  animateStat('creators', 5)
  animateStat('styles', 50)
})
</script>

<style scoped>
.flip-up {
  display: inline-block;
  animation: flipUp 0.3s ease-out;
}

@keyframes flipUp {
  0% {
    transform: translateY(6px);
  }
  100% {
    transform: translateY(0);
  }
}
</style>

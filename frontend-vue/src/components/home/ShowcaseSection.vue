<template>
  <section id="showcase" class="py-24 bg-background">
    <div class="mx-auto max-w-7xl px-6">
      <div class="mb-12 text-center">
        <h2 class="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
          精选作品展示
        </h2>
        <p class="mx-auto max-w-lg text-pretty text-muted-foreground">
          探索由AI驱动生成的精彩漫剧作品，每一部都是创意与科技的完美结合
        </p>
      </div>

      <div class="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        <div
          v-for="item in showcaseItems"
          :key="item.id"
          class="group relative cursor-pointer overflow-hidden rounded-xl border border-border/40 bg-card transition-all duration-300 hover:border-primary/40 hover:shadow-lg hover:shadow-primary/5"
          @mouseenter="hoveredId = item.id"
          @mouseleave="hoveredId = null"
        >
          <div class="relative aspect-[16/10] overflow-hidden">
            <!-- Using div with bg image as simple replacement for next/image -->
            <div 
              class="h-full w-full bg-cover bg-center transition-transform duration-500 group-hover:scale-105"
              :style="{ backgroundImage: `url(${item.image})` }"
            ></div>
            <div class="absolute inset-0 bg-gradient-to-t from-card/90 via-transparent to-transparent" />

            <div v-if="hoveredId === item.id" class="absolute inset-0 flex items-center justify-center bg-background/40 backdrop-blur-sm transition-all">
              <div class="flex h-14 w-14 items-center justify-center rounded-full bg-primary/90 text-primary-foreground shadow-lg">
                <Play class="h-6 w-6 translate-x-0.5" fill="currentColor" />
              </div>
            </div>

            <div class="absolute bottom-0 left-0 right-0 p-5">
              <div class="mb-2 flex items-center gap-2">
                <span class="rounded-full bg-primary/20 px-2 py-0.5 text-xs font-medium text-primary backdrop-blur-md">
                  {{ item.genre }}
                </span>
                <span class="text-xs text-muted-foreground/80">
                  {{ item.episodes }} 集
                </span>
              </div>
              <h3 class="text-lg font-bold text-foreground group-hover:text-primary transition-colors">
                {{ item.title }}
              </h3>
              
              <div class="mt-3 flex items-center justify-between border-t border-border/10 pt-3">
                <div class="flex items-center gap-1.5 text-xs text-muted-foreground">
                  <Eye class="h-3.5 w-3.5" />
                  <span>{{ item.views }}</span>
                </div>
                <div class="flex items-center gap-1.5 text-xs text-muted-foreground">
                  <Heart class="h-3.5 w-3.5" />
                  <span>{{ item.likes }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { Play, Eye, Heart } from 'lucide-vue-next'

const hoveredId = ref(null)

const showcaseItems = [
  {
    id: 1,
    title: "悬崖之上的勇者",
    genre: "奇幻冒险",
    image: "/images/showcase-1.jpg",
    views: "12.3K",
    likes: "2.1K",
    episodes: 8,
  },
  {
    id: 2,
    title: "霓虹暗影",
    genre: "赛博朋克",
    image: "/images/showcase-2.jpg",
    views: "8.7K",
    likes: "1.5K",
    episodes: 12,
  },
  {
    id: 3,
    title: "银发少女的奇遇",
    genre: "魔法幻想",
    image: "/images/showcase-3.jpg",
    views: "15.2K",
    likes: "3.2K",
    episodes: 6,
  },
  {
    id: 4,
    title: "星际战场",
    genre: "科幻战争",
    image: "/images/showcase-4.jpg",
    views: "9.8K",
    likes: "1.8K",
    episodes: 10,
  },
  {
    id: 5,
    title: "雪山剑侠",
    genre: "武侠传奇",
    image: "/images/showcase-5.jpg",
    views: "18.5K",
    likes: "4.1K",
    episodes: 15,
  },
  {
    id: 6,
    title: "蒸汽侦探",
    genre: "蒸汽朋克",
    image: "/images/showcase-6.jpg",
    views: "6.4K",
    likes: "1.2K",
    episodes: 7,
  },
]
</script>

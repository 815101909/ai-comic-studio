"use client"

import Link from "next/link"
import Image from "next/image"
import { ArrowRight, Sparkles, Play } from "lucide-react"
import { Button } from "@/components/ui/button"

export function HeroSection() {
  return (
    <section className="relative min-h-[90vh] flex items-center justify-center overflow-hidden">
      <div className="absolute inset-0">
        <Image
          src="/images/hero-bg.jpg"
          alt="AI漫剧平台背景"
          fill
          className="object-cover opacity-30"
          priority
        />
        <div className="absolute inset-0 bg-gradient-to-b from-background/60 via-background/80 to-background" />
        <div className="absolute inset-0 bg-gradient-to-r from-primary/5 via-transparent to-accent/5" />
      </div>

      <div className="relative z-10 mx-auto max-w-4xl px-6 text-center">
        <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-primary/30 bg-primary/10 px-4 py-1.5">
          <Sparkles className="h-3.5 w-3.5 text-primary" />
          <span className="text-xs font-medium text-primary">AI 驱动的漫剧创作平台</span>
        </div>

        <h1 className="mb-6 text-balance text-4xl font-bold leading-tight tracking-tight text-foreground md:text-6xl lg:text-7xl">
          用AI释放你的
          <span className="bg-gradient-to-r from-primary to-accent bg-clip-text text-transparent">
            漫剧创意
          </span>
        </h1>

        <p className="mx-auto mb-10 max-w-2xl text-pretty text-base leading-relaxed text-muted-foreground md:text-lg">
          从灵感到成片，AI全程协助。智能扩写故事、自动生成角色、一键创建分镜画面与动态视频，让每个人都能成为漫剧创作者。
        </p>

        <div className="flex flex-col items-center justify-center gap-4 sm:flex-row">
          <Link href="/create">
            <Button size="lg" className="gap-2 bg-primary px-8 text-primary-foreground hover:bg-primary/90">
              <Sparkles className="h-4 w-4" />
              开始创作
              <ArrowRight className="h-4 w-4" />
            </Button>
          </Link>
          <Link href="#showcase">
            <Button size="lg" variant="outline" className="gap-2 border-border/60 text-foreground hover:bg-secondary">
              <Play className="h-4 w-4" />
              观看示例
            </Button>
          </Link>
        </div>

        <div className="mt-16 flex items-center justify-center gap-8 text-sm text-muted-foreground">
          <div className="flex flex-col items-center gap-1">
            <span className="text-2xl font-bold text-foreground">10K+</span>
            <span>作品生成</span>
          </div>
          <div className="h-8 w-px bg-border/60" />
          <div className="flex flex-col items-center gap-1">
            <span className="text-2xl font-bold text-foreground">5K+</span>
            <span>创作者</span>
          </div>
          <div className="h-8 w-px bg-border/60" />
          <div className="flex flex-col items-center gap-1">
            <span className="text-2xl font-bold text-foreground">50+</span>
            <span>风格模板</span>
          </div>
        </div>
      </div>
    </section>
  )
}

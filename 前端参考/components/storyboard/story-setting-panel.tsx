"use client"

import Image from "next/image"
import { BookOpen, Tag, FileText } from "lucide-react"

type StorySettingPanelProps = {
  title: string
  genre: string
  story: string
  coverUrl: string
}

export function StorySettingPanel({
  title,
  genre,
  story,
  coverUrl,
}: StorySettingPanelProps) {
  return (
    <main className="mx-auto max-w-5xl px-4 py-8 lg:px-8">
      <h2 className="mb-6 text-xl font-bold text-foreground">故事设定</h2>

      <div className="grid gap-6 lg:grid-cols-[300px_1fr]">
        {/* Cover Image */}
        <div className="overflow-hidden rounded-xl border border-border bg-card">
          <div className="relative aspect-[3/4] bg-secondary">
            {coverUrl ? (
              <Image
                src={coverUrl}
                alt={title}
                fill
                className="object-cover"
              />
            ) : (
              <div className="flex h-full flex-col items-center justify-center">
                <BookOpen className="mb-2 h-10 w-10 text-muted-foreground/30" />
                <p className="text-xs text-muted-foreground">暂无封面</p>
              </div>
            )}
          </div>
        </div>

        {/* Story Details */}
        <div className="flex flex-col gap-5">
          <div className="rounded-xl border border-border bg-card p-5">
            <div className="mb-1 flex items-center gap-2 text-xs font-medium text-muted-foreground">
              <BookOpen className="h-3.5 w-3.5" />
              作品标题
            </div>
            <p className="text-lg font-semibold text-foreground">{title}</p>
          </div>

          <div className="rounded-xl border border-border bg-card p-5">
            <div className="mb-1 flex items-center gap-2 text-xs font-medium text-muted-foreground">
              <Tag className="h-3.5 w-3.5" />
              故事类型
            </div>
            <p className="text-foreground">{genre || "未设置"}</p>
          </div>

          <div className="rounded-xl border border-border bg-card p-5">
            <div className="mb-2 flex items-center gap-2 text-xs font-medium text-muted-foreground">
              <FileText className="h-3.5 w-3.5" />
              完整故事
            </div>
            <p className="whitespace-pre-wrap text-sm leading-relaxed text-foreground/90">
              {story || "暂无故事内容"}
            </p>
          </div>
        </div>
      </div>
    </main>
  )
}

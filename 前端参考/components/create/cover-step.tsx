"use client"

import { useState } from "react"
import Image from "next/image"
import type { ProjectData } from "@/app/create/page"
import { Button } from "@/components/ui/button"
import { ArrowLeft, ArrowRight, Loader2, ImagePlus, RefreshCw } from "lucide-react"

const coverStyles = ["动漫风格", "水墨风格", "赛博朋克", "油画风格", "像素风格", "写实风格"]

type CoverStepProps = {
  projectData: ProjectData
  updateProject: (updates: Partial<ProjectData>) => void
  onNext: () => void
  onBack: () => void
}

export function CoverStep({ projectData, updateProject, onNext, onBack }: CoverStepProps) {
  const [isGenerating, setIsGenerating] = useState(false)
  const [selectedStyle, setSelectedStyle] = useState("动漫风格")

  const handleGenerate = async () => {
    setIsGenerating(true)
    try {
      const res = await fetch("/api/image/generate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          type: "cover",
          title: projectData.title,
          story: projectData.expandedStory.slice(0, 500),
          genre: projectData.genre,
          style: selectedStyle,
        }),
      })
      const data = await res.json()
      if (data.image) {
        updateProject({ coverImage: data.image })
      }
    } catch (error) {
      console.error("Cover generation failed:", error)
    } finally {
      setIsGenerating(false)
    }
  }

  return (
    <div className="flex flex-col gap-8">
      <div>
        <h2 className="mb-2 text-2xl font-bold text-foreground">生成封面</h2>
        <p className="text-muted-foreground">
          为「{projectData.title || "你的作品"}」选择风格并生成精美封面
        </p>
      </div>

      <div className="grid gap-8 lg:grid-cols-2">
        {/* Left: Controls */}
        <div className="flex flex-col gap-6">
          <div>
            <label className="mb-3 block text-sm font-medium text-foreground">选择封面风格</label>
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
              {coverStyles.map((style) => (
                <button
                  key={style}
                  onClick={() => setSelectedStyle(style)}
                  className={`rounded-xl border px-4 py-3 text-sm font-medium transition-all ${
                    selectedStyle === style
                      ? "border-primary bg-primary/10 text-primary"
                      : "border-border/60 text-muted-foreground hover:border-primary/30 hover:text-foreground"
                  }`}
                >
                  {style}
                </button>
              ))}
            </div>
          </div>

          <div className="rounded-xl border border-border/40 bg-card p-4">
            <h3 className="mb-2 text-sm font-medium text-card-foreground">故事摘要</h3>
            <p className="text-sm leading-relaxed text-muted-foreground line-clamp-6">
              {projectData.expandedStory || projectData.originalStory || "暂无故事内容"}
            </p>
          </div>

          <div className="flex gap-3">
            <Button
              onClick={handleGenerate}
              disabled={isGenerating}
              className="flex-1 gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
            >
              {isGenerating ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" />
                  正在生成封面...
                </>
              ) : projectData.coverImage ? (
                <>
                  <RefreshCw className="h-4 w-4" />
                  重新生成
                </>
              ) : (
                <>
                  <ImagePlus className="h-4 w-4" />
                  生成封面
                </>
              )}
            </Button>
          </div>
        </div>

        {/* Right: Preview */}
        <div className="flex flex-col">
          <label className="mb-2 text-sm font-medium text-foreground">封面预览</label>
          <div className="flex-1 overflow-hidden rounded-xl border border-border/40 bg-card">
            {projectData.coverImage ? (
              <div className="relative aspect-[3/4]">
                <Image
                  src={projectData.coverImage}
                  alt="封面预览"
                  fill
                  className="object-cover"
                />
                <div className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-background/80 to-transparent p-6">
                  <span className="mb-2 inline-block rounded-md bg-primary/90 px-2.5 py-1 text-xs font-medium text-primary-foreground">
                    {projectData.genre}
                  </span>
                  <h3 className="text-xl font-bold text-foreground">
                    {projectData.title}
                  </h3>
                </div>
              </div>
            ) : (
              <div className="flex aspect-[3/4] flex-col items-center justify-center text-center">
                <ImagePlus className="mb-3 h-12 w-12 text-muted-foreground/30" />
                <p className="text-sm text-muted-foreground">选择风格后点击生成</p>
                <p className="mt-1 text-xs text-muted-foreground/60">
                  AI将根据故事内容生成封面
                </p>
              </div>
            )}
          </div>
        </div>
      </div>

      <div className="flex justify-between">
        <Button variant="outline" onClick={onBack} className="gap-2 border-border/60 text-foreground">
          <ArrowLeft className="h-4 w-4" />
          上一步
        </Button>
        <Button
          onClick={onNext}
          className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
        >
          下一步：角色设计
          <ArrowRight className="h-4 w-4" />
        </Button>
      </div>
    </div>
  )
}

"use client"

import { useState, useCallback, Suspense } from "react"
import { useSearchParams } from "next/navigation"
import Link from "next/link"
import { StoryboardPanelCard } from "@/components/storyboard/storyboard-panel-card"
import { StorySettingPanel } from "@/components/storyboard/story-setting-panel"
import { Button } from "@/components/ui/button"
import { Loader2, Sparkles, ArrowLeft } from "lucide-react"
import { cn } from "@/lib/utils"

export type SceneData = {
  id: string
  sceneNumber: number
  description: string
  imagePrompt: string
  videoPrompt: string
  imageUrl: string | null
  videoUrl: string | null
  generatingImage: boolean
  generatingVideo: boolean
  characters: string[]
}

function StoryboardContent() {
  const searchParams = useSearchParams()
  const title = searchParams.get("title") || "未命名项目"
  const genre = searchParams.get("genre") || ""
  const story = searchParams.get("story") || ""
  const aspectRatio = searchParams.get("ratio") || "16:9"
  const coverUrl = searchParams.get("cover") || ""

  const [scenes, setScenes] = useState<SceneData[]>([])
  const [isGeneratingScenes, setIsGeneratingScenes] = useState(false)
  const [activeTab, setActiveTab] = useState<"setting" | "storyboard">("storyboard")
  const [isBatchGenerating, setIsBatchGenerating] = useState(false)

  const generateScenes = async () => {
    setIsGeneratingScenes(true)
    try {
      const res = await fetch("/api/storyboard/generate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ story, genre, title }),
      })
      const data = await res.json()
      if (data.scenes) {
        const newScenes: SceneData[] = data.scenes.map(
          (
            s: {
              description: string
              imagePrompt: string
              videoPrompt: string
              characters: string[]
            },
            i: number
          ) => ({
            id: `scene-${Date.now()}-${i}`,
            sceneNumber: i + 1,
            description: s.description,
            imagePrompt: s.imagePrompt,
            videoPrompt: s.videoPrompt,
            imageUrl: null,
            videoUrl: null,
            generatingImage: false,
            generatingVideo: false,
            characters: s.characters || [],
          })
        )
        setScenes(newScenes)
      }
    } catch (error) {
      console.error("Scene generation failed:", error)
    } finally {
      setIsGeneratingScenes(false)
    }
  }

  const updateScene = useCallback(
    (id: string, updates: Partial<SceneData>) => {
      setScenes((prev) =>
        prev.map((s) => (s.id === id ? { ...s, ...updates } : s))
      )
    },
    []
  )

  const generateSceneImage = async (scene: SceneData) => {
    updateScene(scene.id, { generatingImage: true })
    try {
      const res = await fetch("/api/image/generate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          type: "scene",
          prompt: scene.imagePrompt,
          genre,
          style: "anime style",
        }),
      })
      const data = await res.json()
      if (data.image) {
        updateScene(scene.id, {
          imageUrl: data.image,
          generatingImage: false,
        })
      } else {
        updateScene(scene.id, { generatingImage: false })
      }
    } catch {
      updateScene(scene.id, { generatingImage: false })
    }
  }

  const generateSceneVideo = async (scene: SceneData) => {
    if (!scene.imageUrl) return
    updateScene(scene.id, { generatingVideo: true })
    try {
      const res = await fetch("/api/video/generate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          imageUrl: scene.imageUrl,
          prompt: scene.videoPrompt,
        }),
      })
      const data = await res.json()
      if (data.videoUrl) {
        updateScene(scene.id, {
          videoUrl: data.videoUrl,
          generatingVideo: false,
        })
      } else {
        updateScene(scene.id, { generatingVideo: false })
      }
    } catch {
      updateScene(scene.id, { generatingVideo: false })
    }
  }

  const batchGenerateAll = async () => {
    setIsBatchGenerating(true)
    for (const scene of scenes) {
      if (!scene.imageUrl && !scene.generatingImage) {
        await generateSceneImage(scene)
      }
    }
    setIsBatchGenerating(false)
  }

  return (
    <div className="min-h-screen bg-muted/30">
      {/* Top Navigation Bar */}
      <header className="sticky top-0 z-50 border-b border-border bg-background">
        <div className="mx-auto flex h-14 items-center justify-between px-4 lg:px-8">
          <div className="flex items-center gap-4">
            <Link
              href="/create"
              className="flex items-center gap-1.5 text-sm text-muted-foreground transition-colors hover:text-foreground"
            >
              <ArrowLeft className="h-4 w-4" />
              <span>返回项目</span>
            </Link>
            <div className="h-5 w-px bg-border" />
            <h1 className="text-base font-semibold text-foreground">
              {title}
            </h1>
            <span className="rounded-md border border-border bg-secondary px-2 py-0.5 text-xs font-medium text-secondary-foreground">
              {aspectRatio}
            </span>
          </div>

          {/* Tabs */}
          <nav className="flex items-center gap-1 rounded-lg bg-secondary p-1">
            <button
              onClick={() => setActiveTab("setting")}
              className={cn(
                "rounded-md px-4 py-1.5 text-sm font-medium transition-colors",
                activeTab === "setting"
                  ? "bg-background text-foreground shadow-sm"
                  : "text-muted-foreground hover:text-foreground"
              )}
            >
              故事设定
            </button>
            <button
              onClick={() => setActiveTab("storyboard")}
              className={cn(
                "rounded-md px-4 py-1.5 text-sm font-medium transition-colors",
                activeTab === "storyboard"
                  ? "bg-background text-foreground shadow-sm"
                  : "text-muted-foreground hover:text-foreground"
              )}
            >
              分镜
            </button>
          </nav>

          <div className="w-40" />
        </div>
      </header>

      {/* Content */}
      {activeTab === "setting" ? (
        <StorySettingPanel
          title={title}
          genre={genre}
          story={story}
          coverUrl={coverUrl}
        />
      ) : (
        <main className="mx-auto max-w-7xl px-4 py-6 lg:px-8">
          {/* Storyboard header */}
          <div className="mb-6 flex items-center justify-between">
            <h2 className="text-xl font-bold text-foreground">分镜</h2>
            {scenes.length > 0 ? (
              <Button
                onClick={batchGenerateAll}
                disabled={isBatchGenerating}
                className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
              >
                {isBatchGenerating ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    批量生成中...
                  </>
                ) : (
                  <>
                    <Sparkles className="h-4 w-4" />
                    批量生成所有分镜
                  </>
                )}
              </Button>
            ) : (
              <Button
                onClick={generateScenes}
                disabled={isGeneratingScenes}
                className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
              >
                {isGeneratingScenes ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    AI分析故事中...
                  </>
                ) : (
                  <>
                    <Sparkles className="h-4 w-4" />
                    AI生成分镜
                  </>
                )}
              </Button>
            )}
          </div>

          {/* Empty State */}
          {scenes.length === 0 && !isGeneratingScenes && (
            <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-border bg-card py-24">
              <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-primary/10">
                <Sparkles className="h-8 w-8 text-primary" />
              </div>
              <h3 className="mb-2 text-lg font-semibold text-foreground">
                准备生成分镜
              </h3>
              <p className="mb-6 max-w-md text-center text-sm text-muted-foreground">
                AI 将根据你的故事自动拆分为 8-12
                个关键分镜，并为每个分镜生成画面描述、图片提示词和视频提示词
              </p>
              <Button
                onClick={generateScenes}
                disabled={isGeneratingScenes}
                size="lg"
                className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
              >
                <Sparkles className="h-4 w-4" />
                开始生成
              </Button>
            </div>
          )}

          {/* Loading State */}
          {isGeneratingScenes && scenes.length === 0 && (
            <div className="flex flex-col items-center justify-center rounded-xl border border-border bg-card py-24">
              <Loader2 className="mb-4 h-10 w-10 animate-spin text-primary" />
              <h3 className="mb-1 text-lg font-semibold text-foreground">
                正在分析故事...
              </h3>
              <p className="text-sm text-muted-foreground">
                AI 正在将故事拆解为分镜画面，请稍候
              </p>
            </div>
          )}

          {/* Panel Cards List */}
          <div className="flex flex-col gap-4">
            {scenes.map((scene) => (
              <StoryboardPanelCard
                key={scene.id}
                scene={scene}
                onUpdateScene={updateScene}
                onGenerateImage={generateSceneImage}
                onGenerateVideo={generateSceneVideo}
              />
            ))}
          </div>
        </main>
      )}
    </div>
  )
}

export default function StoryboardPage() {
  return (
    <Suspense
      fallback={
        <div className="flex min-h-screen items-center justify-center bg-background">
          <Loader2 className="h-8 w-8 animate-spin text-primary" />
        </div>
      }
    >
      <StoryboardContent />
    </Suspense>
  )
}

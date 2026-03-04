"use client"

import Image from "next/image"
import type { SceneData } from "@/app/storyboard/page"
import { Button } from "@/components/ui/button"
import { Textarea } from "@/components/ui/textarea"
import {
  Loader2,
  ImageIcon,
  Video,
  RefreshCw,
  Sparkles,
  Users,
  ChevronDown,
  ChevronUp,
} from "lucide-react"
import { useState } from "react"

type StoryboardPanelCardProps = {
  scene: SceneData
  onUpdateScene: (id: string, updates: Partial<SceneData>) => void
  onGenerateImage: (scene: SceneData) => void
  onGenerateVideo: (scene: SceneData) => void
}

export function StoryboardPanelCard({
  scene,
  onUpdateScene,
  onGenerateImage,
  onGenerateVideo,
}: StoryboardPanelCardProps) {
  const [showPrompts, setShowPrompts] = useState(false)

  return (
    <div className="overflow-hidden rounded-xl border border-border bg-card">
      {/* 3-column grid */}
      <div className="grid grid-cols-1 lg:grid-cols-[minmax(260px,1fr)_minmax(300px,1.5fr)_minmax(300px,1.5fr)]">
        {/* Column 1: Panel Description */}
        <div className="flex flex-col border-b border-border p-5 lg:border-b-0 lg:border-r">
          {/* Scene Number + Title */}
          <div className="mb-4 flex items-center gap-3">
            <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-primary text-sm font-bold text-primary-foreground">
              {scene.sceneNumber}
            </div>
            <h3 className="text-sm font-medium text-muted-foreground">
              Panel Description
            </h3>
          </div>

          {/* Description */}
          <p className="mb-6 flex-1 text-sm leading-relaxed text-foreground">
            {scene.description}
          </p>

          {/* Characters */}
          {scene.characters.length > 0 && (
            <div>
              <div className="mb-2 flex items-center gap-1.5 text-xs font-medium text-muted-foreground">
                <Users className="h-3.5 w-3.5" />
                <span>Characters</span>
              </div>
              <div className="flex flex-wrap gap-1.5">
                {scene.characters.map((char, i) => (
                  <span
                    key={i}
                    className="inline-flex items-center gap-1.5 rounded-full border border-border bg-secondary px-3 py-1 text-xs font-medium text-secondary-foreground"
                  >
                    <span className="flex h-5 w-5 items-center justify-center rounded-full bg-primary/20 text-[10px] font-bold text-primary">
                      {char.charAt(0)}
                    </span>
                    {char}
                  </span>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Column 2: Storyboard Image */}
        <div className="flex flex-col border-b border-border lg:border-b-0 lg:border-r">
          {/* Header */}
          <div className="flex items-center justify-between border-b border-border px-5 py-3">
            <div className="flex items-center gap-1.5 text-sm font-medium text-muted-foreground">
              <ImageIcon className="h-4 w-4" />
              <span>Storyboard Image</span>
            </div>
            <Button
              variant="outline"
              size="sm"
              onClick={() => onGenerateImage(scene)}
              disabled={scene.generatingImage || !scene.imagePrompt}
              className="gap-1.5 text-xs"
            >
              {scene.generatingImage ? (
                <>
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                  生成中...
                </>
              ) : scene.imageUrl ? (
                <>
                  <RefreshCw className="h-3.5 w-3.5" />
                  Regenerate
                </>
              ) : (
                <>
                  <Sparkles className="h-3.5 w-3.5" />
                  Generate Image
                </>
              )}
            </Button>
          </div>

          {/* Image Area */}
          <div className="p-4">
            <div className="relative aspect-video overflow-hidden rounded-lg bg-secondary">
              {scene.imageUrl ? (
                <Image
                  src={scene.imageUrl}
                  alt={`Panel ${scene.sceneNumber}`}
                  fill
                  className="object-cover"
                />
              ) : scene.generatingImage ? (
                <div className="flex h-full flex-col items-center justify-center gap-2">
                  <Loader2 className="h-8 w-8 animate-spin text-primary" />
                  <p className="text-xs text-muted-foreground">
                    Generating image...
                  </p>
                </div>
              ) : (
                <button
                  onClick={() => onGenerateImage(scene)}
                  disabled={!scene.imagePrompt}
                  className="flex h-full w-full flex-col items-center justify-center gap-2 transition-colors hover:bg-secondary/80 disabled:cursor-not-allowed"
                >
                  <ImageIcon className="h-10 w-10 text-muted-foreground/40" />
                  <p className="text-xs text-muted-foreground">
                    Click to generate image
                  </p>
                </button>
              )}
            </div>
          </div>
        </div>

        {/* Column 3: Storyboard Video */}
        <div className="flex flex-col">
          {/* Header */}
          <div className="flex items-center justify-between border-b border-border px-5 py-3">
            <div className="flex items-center gap-1.5 text-sm font-medium text-muted-foreground">
              <Video className="h-4 w-4" />
              <span>Storyboard Video</span>
            </div>
            <Button
              variant="outline"
              size="sm"
              onClick={() => onGenerateVideo(scene)}
              disabled={
                !scene.imageUrl ||
                scene.generatingVideo ||
                !scene.videoPrompt
              }
              className="gap-1.5 text-xs"
            >
              {scene.generatingVideo ? (
                <>
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                  生成中...
                </>
              ) : scene.videoUrl ? (
                <>
                  <RefreshCw className="h-3.5 w-3.5" />
                  Regenerate
                </>
              ) : (
                <>
                  <Sparkles className="h-3.5 w-3.5" />
                  Generate Video
                </>
              )}
            </Button>
          </div>

          {/* Video Area */}
          <div className="p-4">
            <div className="relative aspect-video overflow-hidden rounded-lg bg-secondary">
              {scene.videoUrl ? (
                <video
                  src={scene.videoUrl}
                  className="h-full w-full object-cover"
                  controls
                  autoPlay
                  loop
                  muted
                />
              ) : scene.generatingVideo ? (
                <div className="flex h-full flex-col items-center justify-center gap-2">
                  <Loader2 className="h-8 w-8 animate-spin text-primary" />
                  <p className="text-xs text-muted-foreground">
                    Generating video...
                  </p>
                </div>
              ) : (
                <button
                  onClick={() => onGenerateVideo(scene)}
                  disabled={!scene.imageUrl || !scene.videoPrompt}
                  className="flex h-full w-full flex-col items-center justify-center gap-2 transition-colors hover:bg-secondary/80 disabled:cursor-not-allowed"
                >
                  <Video className="h-10 w-10 text-muted-foreground/40" />
                  <p className="text-xs text-muted-foreground">
                    {scene.imageUrl
                      ? "Click to generate video"
                      : "Generate image first"}
                  </p>
                </button>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Expandable Prompts Section */}
      <div className="border-t border-border">
        <button
          onClick={() => setShowPrompts(!showPrompts)}
          className="flex w-full items-center justify-center gap-1.5 py-2 text-xs text-muted-foreground transition-colors hover:text-foreground"
        >
          {showPrompts ? (
            <>
              <ChevronUp className="h-3.5 w-3.5" />
              隐藏提示词
            </>
          ) : (
            <>
              <ChevronDown className="h-3.5 w-3.5" />
              编辑提示词
            </>
          )}
        </button>
        {showPrompts && (
          <div className="grid grid-cols-1 gap-4 border-t border-border p-4 lg:grid-cols-2">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-muted-foreground">
                图片生成提示词 (Image Prompt)
              </label>
              <Textarea
                value={scene.imagePrompt}
                onChange={(e) =>
                  onUpdateScene(scene.id, {
                    imagePrompt: e.target.value,
                  })
                }
                className="min-h-[80px] bg-input/50 text-xs"
                placeholder="English prompt for image generation..."
              />
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-muted-foreground">
                视频生成提示词 (Video Prompt)
              </label>
              <Textarea
                value={scene.videoPrompt}
                onChange={(e) =>
                  onUpdateScene(scene.id, {
                    videoPrompt: e.target.value,
                  })
                }
                className="min-h-[80px] bg-input/50 text-xs"
                placeholder="English prompt for video generation..."
              />
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

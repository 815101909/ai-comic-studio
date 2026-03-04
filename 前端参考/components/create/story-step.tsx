"use client"

import { useState } from "react"
import type { ProjectData } from "@/app/create/page"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { Wand2, ArrowRight, Loader2, Sparkles, BookOpen } from "lucide-react"

const genres = ["奇幻冒险", "赛博朋克", "武侠传奇", "科幻战争", "都市爱情", "悬疑推理", "魔法幻想", "蒸汽朋克"]

type StoryStepProps = {
  projectData: ProjectData
  updateProject: (updates: Partial<ProjectData>) => void
  onNext: () => void
}

export function StoryStep({ projectData, updateProject, onNext }: StoryStepProps) {
  const [isExpanding, setIsExpanding] = useState(false)

  const handleExpand = async () => {
    if (!projectData.originalStory.trim()) return
    setIsExpanding(true)
    try {
      const res = await fetch("/api/story/expand", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          story: projectData.originalStory,
          genre: projectData.genre,
          title: projectData.title,
        }),
      })
      const data = await res.json()
      if (data.expandedStory) {
        updateProject({ expandedStory: data.expandedStory })
        if (data.title && !projectData.title) {
          updateProject({ title: data.title })
        }
      }
    } catch (error) {
      console.error("Story expansion failed:", error)
    } finally {
      setIsExpanding(false)
    }
  }

  const canProceed = projectData.title.trim() && projectData.expandedStory.trim()

  return (
    <div className="flex flex-col gap-8">
      <div>
        <h2 className="mb-2 text-2xl font-bold text-foreground">创作你的故事</h2>
        <p className="text-muted-foreground">
          输入你的故事灵感，AI将帮你扩展为完整的漫剧剧本
        </p>
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        {/* Left: Input */}
        <div className="flex flex-col gap-5">
          <div>
            <label className="mb-2 block text-sm font-medium text-foreground">作品标题</label>
            <Input
              placeholder="给你的漫剧起个名字..."
              value={projectData.title}
              onChange={(e) => updateProject({ title: e.target.value })}
              className="bg-input/50"
            />
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-foreground">故事类型</label>
            <div className="flex flex-wrap gap-2">
              {genres.map((genre) => (
                <button
                  key={genre}
                  onClick={() => updateProject({ genre })}
                  className={`rounded-lg border px-3 py-1.5 text-sm font-medium transition-all ${
                    projectData.genre === genre
                      ? "border-primary bg-primary/10 text-primary"
                      : "border-border/60 text-muted-foreground hover:border-primary/30 hover:text-foreground"
                  }`}
                >
                  {genre}
                </button>
              ))}
            </div>
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-foreground">故事灵感</label>
            <Textarea
              placeholder="写下你的故事灵感，可以是一段简短的描述、一个场景、或者只是一个想法...&#10;&#10;例如：在一个科技高度发达的未来世界，一位年轻的黑客发现了一个被隐藏的真相——所有人类的记忆都被一个神秘组织控制着..."
              value={projectData.originalStory}
              onChange={(e) => updateProject({ originalStory: e.target.value })}
              className="min-h-[200px] bg-input/50"
            />
          </div>

          <Button
            onClick={handleExpand}
            disabled={!projectData.originalStory.trim() || isExpanding}
            className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
          >
            {isExpanding ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" />
                AI正在扩写故事...
              </>
            ) : (
              <>
                <Wand2 className="h-4 w-4" />
                AI智能扩写
              </>
            )}
          </Button>
        </div>

        {/* Right: Expanded story */}
        <div className="flex flex-col">
          <div className="mb-2 flex items-center gap-2">
            <Sparkles className="h-4 w-4 text-primary" />
            <label className="text-sm font-medium text-foreground">AI扩写结果</label>
          </div>

          {projectData.expandedStory ? (
            <div className="flex-1 rounded-xl border border-border/40 bg-card p-5">
              <Textarea
                value={projectData.expandedStory}
                onChange={(e) => updateProject({ expandedStory: e.target.value })}
                className="min-h-[350px] border-none bg-transparent p-0 shadow-none focus-visible:ring-0"
              />
            </div>
          ) : (
            <div className="flex flex-1 flex-col items-center justify-center rounded-xl border border-dashed border-border/60 bg-card/50 p-8 text-center">
              <BookOpen className="mb-3 h-10 w-10 text-muted-foreground/40" />
              <p className="text-sm text-muted-foreground">
                在左侧输入故事灵感后，点击"AI智能扩写"
              </p>
              <p className="mt-1 text-xs text-muted-foreground/60">
                AI将帮你生成完整的故事脚本
              </p>
            </div>
          )}
        </div>
      </div>

      <div className="flex justify-end">
        <Button
          onClick={onNext}
          disabled={!canProceed}
          className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
        >
          下一步：生成封面
          <ArrowRight className="h-4 w-4" />
        </Button>
      </div>
    </div>
  )
}

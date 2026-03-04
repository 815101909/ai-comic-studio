"use client"

import { useState } from "react"
import Image from "next/image"
import Link from "next/link"
import type { ProjectData, CharacterData } from "@/app/create/page"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { ArrowLeft, ArrowRight, Plus, Loader2, Users, Wand2, Trash2, ImagePlus } from "lucide-react"

type CharacterStepProps = {
  projectData: ProjectData
  updateProject: (updates: Partial<ProjectData>) => void
  onBack: () => void
}

export function CharacterStep({ projectData, updateProject, onBack }: CharacterStepProps) {
  const [isAutoGenerating, setIsAutoGenerating] = useState(false)

  const addCharacter = () => {
    const newChar: CharacterData = {
      id: Date.now().toString(),
      name: "",
      description: "",
      imageUrl: null,
      generating: false,
    }
    updateProject({ characters: [...projectData.characters, newChar] })
  }

  const updateCharacter = (id: string, updates: Partial<CharacterData>) => {
    updateProject({
      characters: projectData.characters.map((c) =>
        c.id === id ? { ...c, ...updates } : c
      ),
    })
  }

  const removeCharacter = (id: string) => {
    updateProject({
      characters: projectData.characters.filter((c) => c.id !== id),
    })
  }

  const generateCharacterImage = async (character: CharacterData) => {
    updateCharacter(character.id, { generating: true })
    try {
      const res = await fetch("/api/image/generate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          type: "character",
          name: character.name,
          description: character.description,
          genre: projectData.genre,
          style: "动漫风格",
        }),
      })
      const data = await res.json()
      if (data.image) {
        updateCharacter(character.id, { imageUrl: data.image, generating: false })
      } else {
        updateCharacter(character.id, { generating: false })
      }
    } catch {
      updateCharacter(character.id, { generating: false })
    }
  }

  const autoGenerateCharacters = async () => {
    setIsAutoGenerating(true)
    try {
      const res = await fetch("/api/story/characters", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          story: projectData.expandedStory,
          genre: projectData.genre,
        }),
      })
      const data = await res.json()
      if (data.characters) {
        const newChars: CharacterData[] = data.characters.map((c: { name: string; description: string }) => ({
          id: Date.now().toString() + Math.random(),
          name: c.name,
          description: c.description,
          imageUrl: null,
          generating: false,
        }))
        updateProject({ characters: [...projectData.characters, ...newChars] })
      }
    } catch (error) {
      console.error("Character generation failed:", error)
    } finally {
      setIsAutoGenerating(false)
    }
  }

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="mb-2 text-2xl font-bold text-foreground">角色设计</h2>
          <p className="text-muted-foreground">
            创建你的漫剧角色，AI会为每个角色生成形象图
          </p>
        </div>
        <div className="flex gap-3">
          <Button
            variant="outline"
            onClick={autoGenerateCharacters}
            disabled={isAutoGenerating}
            className="gap-2 border-border/60 text-foreground"
          >
            {isAutoGenerating ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" />
                分析中...
              </>
            ) : (
              <>
                <Wand2 className="h-4 w-4" />
                AI提取角色
              </>
            )}
          </Button>
          <Button onClick={addCharacter} className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" />
            添加角色
          </Button>
        </div>
      </div>

      {projectData.characters.length === 0 ? (
        <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-border/60 bg-card/50 py-16 text-center">
          <Users className="mb-3 h-12 w-12 text-muted-foreground/30" />
          <p className="text-sm text-muted-foreground">还没有角色</p>
          <p className="mt-1 text-xs text-muted-foreground/60">
            点击"AI提取角色"从故事中自动识别，或手动添加
          </p>
        </div>
      ) : (
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {projectData.characters.map((character) => (
            <div
              key={character.id}
              className="overflow-hidden rounded-xl border border-border/40 bg-card transition-all hover:border-primary/30"
            >
              {/* Character image area */}
              <div className="relative aspect-square bg-secondary/50">
                {character.imageUrl ? (
                  <Image
                    src={character.imageUrl}
                    alt={character.name || "角色形象"}
                    fill
                    className="object-cover"
                  />
                ) : (
                  <div className="flex h-full flex-col items-center justify-center">
                    {character.generating ? (
                      <>
                        <Loader2 className="mb-2 h-8 w-8 animate-spin text-primary" />
                        <p className="text-xs text-muted-foreground">生成中...</p>
                      </>
                    ) : (
                      <>
                        <ImagePlus className="mb-2 h-8 w-8 text-muted-foreground/30" />
                        <p className="text-xs text-muted-foreground">待生成形象</p>
                      </>
                    )}
                  </div>
                )}
              </div>

              {/* Character info */}
              <div className="flex flex-col gap-3 p-4">
                <Input
                  placeholder="角色名称"
                  value={character.name}
                  onChange={(e) => updateCharacter(character.id, { name: e.target.value })}
                  className="bg-input/50"
                />
                <Textarea
                  placeholder="角色描述（外貌、性格、背景...）"
                  value={character.description}
                  onChange={(e) => updateCharacter(character.id, { description: e.target.value })}
                  className="min-h-[80px] bg-input/50"
                />
                <div className="flex gap-2">
                  <Button
                    size="sm"
                    onClick={() => generateCharacterImage(character)}
                    disabled={!character.name || character.generating}
                    className="flex-1 gap-1.5 bg-primary text-primary-foreground hover:bg-primary/90"
                  >
                    {character.generating ? (
                      <Loader2 className="h-3.5 w-3.5 animate-spin" />
                    ) : (
                      <ImagePlus className="h-3.5 w-3.5" />
                    )}
                    生成形象
                  </Button>
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => removeCharacter(character.id)}
                    className="border-border/60 text-muted-foreground hover:text-destructive"
                  >
                    <Trash2 className="h-3.5 w-3.5" />
                  </Button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      <div className="flex justify-between">
        <Button variant="outline" onClick={onBack} className="gap-2 border-border/60 text-foreground">
          <ArrowLeft className="h-4 w-4" />
          上一步
        </Button>
        <Link href={`/storyboard?title=${encodeURIComponent(projectData.title)}&genre=${encodeURIComponent(projectData.genre)}&story=${encodeURIComponent(projectData.expandedStory.slice(0, 2000))}`}>
          <Button
            disabled={projectData.characters.length === 0}
            className="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
          >
            进入分镜编辑
            <ArrowRight className="h-4 w-4" />
          </Button>
        </Link>
      </div>
    </div>
  )
}

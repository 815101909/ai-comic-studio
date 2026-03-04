"use client"

import { useState, useCallback } from "react"
import { SiteHeader } from "@/components/site-header"
import { StoryStep } from "@/components/create/story-step"
import { CoverStep } from "@/components/create/cover-step"
import { CharacterStep } from "@/components/create/character-step"
import { Progress } from "@/components/ui/progress"
import { BookOpen, ImagePlus, Users, ArrowRight } from "lucide-react"
import { cn } from "@/lib/utils"

export type ProjectData = {
  title: string
  genre: string
  originalStory: string
  expandedStory: string
  coverImage: string | null
  characters: CharacterData[]
}

export type CharacterData = {
  id: string
  name: string
  description: string
  imageUrl: string | null
  generating: boolean
}

const steps = [
  { id: "story", label: "故事创作", icon: BookOpen },
  { id: "cover", label: "封面生成", icon: ImagePlus },
  { id: "characters", label: "角色设计", icon: Users },
]

export default function CreatePage() {
  const [currentStep, setCurrentStep] = useState(0)
  const [projectData, setProjectData] = useState<ProjectData>({
    title: "",
    genre: "奇幻冒险",
    originalStory: "",
    expandedStory: "",
    coverImage: null,
    characters: [],
  })

  const updateProject = useCallback((updates: Partial<ProjectData>) => {
    setProjectData((prev) => ({ ...prev, ...updates }))
  }, [])

  const goNext = useCallback(() => {
    setCurrentStep((prev) => Math.min(prev + 1, steps.length - 1))
  }, [])

  const goBack = useCallback(() => {
    setCurrentStep((prev) => Math.max(prev - 1, 0))
  }, [])

  const progressValue = ((currentStep + 1) / steps.length) * 100

  return (
    <div className="min-h-screen bg-background">
      <SiteHeader />
      <main className="pt-16">
        {/* Step indicator */}
        <div className="border-b border-border/40 bg-card/50">
          <div className="mx-auto max-w-5xl px-6 py-6">
            <div className="mb-4 flex items-center justify-between">
              {steps.map((step, index) => (
                <button
                  key={step.id}
                  onClick={() => index <= currentStep && setCurrentStep(index)}
                  className={cn(
                    "flex items-center gap-2 text-sm font-medium transition-colors",
                    index === currentStep
                      ? "text-primary"
                      : index < currentStep
                        ? "cursor-pointer text-foreground hover:text-primary"
                        : "text-muted-foreground"
                  )}
                >
                  <div
                    className={cn(
                      "flex h-8 w-8 items-center justify-center rounded-lg text-xs font-bold transition-colors",
                      index === currentStep
                        ? "bg-primary text-primary-foreground"
                        : index < currentStep
                          ? "bg-primary/20 text-primary"
                          : "bg-secondary text-muted-foreground"
                    )}
                  >
                    {index < currentStep ? (
                      <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
                        <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
                      </svg>
                    ) : (
                      <step.icon className="h-4 w-4" />
                    )}
                  </div>
                  <span className="hidden sm:inline">{step.label}</span>
                  {index < steps.length - 1 && (
                    <ArrowRight className="ml-4 h-4 w-4 text-muted-foreground/40 hidden sm:block" />
                  )}
                </button>
              ))}
            </div>
            <Progress value={progressValue} className="h-1" />
          </div>
        </div>

        {/* Step content */}
        <div className="mx-auto max-w-5xl px-6 py-8">
          {currentStep === 0 && (
            <StoryStep
              projectData={projectData}
              updateProject={updateProject}
              onNext={goNext}
            />
          )}
          {currentStep === 1 && (
            <CoverStep
              projectData={projectData}
              updateProject={updateProject}
              onNext={goNext}
              onBack={goBack}
            />
          )}
          {currentStep === 2 && (
            <CharacterStep
              projectData={projectData}
              updateProject={updateProject}
              onBack={goBack}
            />
          )}
        </div>
      </main>
    </div>
  )
}

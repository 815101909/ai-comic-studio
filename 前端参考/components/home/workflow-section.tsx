import { ArrowDown } from "lucide-react"

const steps = [
  {
    step: "01",
    title: "输入故事灵感",
    description: "写下你的创意想法，哪怕只是一句话的灵感也可以。",
  },
  {
    step: "02",
    title: "AI扩写完善",
    description: "DeepSeek大模型帮你将灵感扩展为完整的故事脚本。",
  },
  {
    step: "03",
    title: "生成封面与角色",
    description: "AI自动生成精美封面图和角色形象设计。",
  },
  {
    step: "04",
    title: "分镜画面生成",
    description: "根据故事自动拆解分镜，逐帧生成高质量画面。",
  },
  {
    step: "05",
    title: "视频化输出",
    description: "将画面转换为动态视频，添加镜头运动效果，完成漫剧制作。",
  },
]

export function WorkflowSection() {
  return (
    <section className="py-24">
      <div className="mx-auto max-w-3xl px-6">
        <div className="mb-12 text-center">
          <h2 className="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
            简单五步，完成创作
          </h2>
          <p className="mx-auto max-w-lg text-pretty text-muted-foreground">
            清晰的创作流程，让复杂的漫剧制作变得简单直观
          </p>
        </div>

        <div className="flex flex-col gap-4">
          {steps.map((item, index) => (
            <div key={item.step}>
              <div className="flex items-start gap-5 rounded-xl border border-border/40 bg-card p-5 transition-all duration-300 hover:border-primary/30">
                <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary/10 text-sm font-bold text-primary">
                  {item.step}
                </div>
                <div>
                  <h3 className="mb-1 text-base font-semibold text-card-foreground">{item.title}</h3>
                  <p className="text-sm leading-relaxed text-muted-foreground">{item.description}</p>
                </div>
              </div>
              {index < steps.length - 1 && (
                <div className="flex justify-center py-1">
                  <ArrowDown className="h-4 w-4 text-muted-foreground/40" />
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}

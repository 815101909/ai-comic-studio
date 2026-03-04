import { BookOpen, Wand2, Users, Clapperboard, ImagePlus, Video } from "lucide-react"

const features = [
  {
    icon: BookOpen,
    title: "智能故事扩写",
    description: "输入简短的故事灵感，AI将自动扩展为完整的漫剧剧本，包含场景、对话和情节转折。",
  },
  {
    icon: Wand2,
    title: "AI封面生成",
    description: "一键生成精美的漫剧封面图，多种风格可选，让你的作品脱颖而出。",
  },
  {
    icon: Users,
    title: "角色形象创建",
    description: "根据故事自动生成角色形象图，保持角色一致性，支持自定义调整。",
  },
  {
    icon: Clapperboard,
    title: "智能分镜脚本",
    description: "AI自动将故事拆解为分镜画面，生成每一帧的画面描述和构图建议。",
  },
  {
    icon: ImagePlus,
    title: "画面批量生成",
    description: "根据分镜提示词批量生成高质量画面，支持多种艺术风格切换。",
  },
  {
    icon: Video,
    title: "动态视频化",
    description: "将静态画面转换为动态视频效果，添加镜头运动和过渡动画，让漫剧更生动。",
  },
]

export function FeaturesSection() {
  return (
    <section className="border-t border-border/40 bg-secondary/30 py-24">
      <div className="mx-auto max-w-7xl px-6">
        <div className="mb-12 text-center">
          <h2 className="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
            完整的AI创作工作流
          </h2>
          <p className="mx-auto max-w-lg text-pretty text-muted-foreground">
            从灵感到成片，六大核心能力覆盖漫剧创作全流程
          </p>
        </div>

        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {features.map((feature) => (
            <div
              key={feature.title}
              className="group rounded-xl border border-border/40 bg-card p-6 transition-all duration-300 hover:border-primary/30 hover:shadow-lg hover:shadow-primary/5"
            >
              <div className="mb-4 flex h-11 w-11 items-center justify-center rounded-lg bg-primary/10 text-primary transition-colors group-hover:bg-primary/20">
                <feature.icon className="h-5 w-5" />
              </div>
              <h3 className="mb-2 text-base font-semibold text-card-foreground">{feature.title}</h3>
              <p className="text-sm leading-relaxed text-muted-foreground">{feature.description}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}

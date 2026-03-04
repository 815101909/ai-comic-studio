import { generateText, Output } from "ai"
import { z } from "zod"

export async function POST(req: Request) {
  const { story, genre, title, characters } = await req.json()

  const characterContext = characters?.length
    ? `\n\n已确认的角色列表：\n${characters.map((c: { name: string; description: string }) => `- ${c.name}：${c.description}`).join("\n")}`
    : ""

  const { output } = await generateText({
    model: "openai/gpt-5-mini",
    output: Output.object({
      schema: z.object({
        scenes: z
          .array(
            z.object({
              description: z
                .string()
                .describe(
                  "分镜的中文场景描述，包含景别（远景/中景/近景/特写）、场景中发生了什么、角色在做什么、情绪氛围"
                ),
              imagePrompt: z
                .string()
                .describe(
                  "用于AI图片生成的英文提示词，详细描述画面构图、角色动作、场景环境、光影氛围、风格为anime/manga style"
                ),
              videoPrompt: z
                .string()
                .describe(
                  "用于AI视频生成的英文提示词，描述镜头运动方式如camera pan/zoom/tilt、角色动作、氛围变化"
                ),
              characters: z
                .array(z.string())
                .describe("此分镜中出场的角色名称列表"),
            })
          )
          .describe("按剧情发展排列的分镜列表，8-12个分镜"),
      }),
    }),
    system: `你是一位专业的漫剧分镜师，擅长将故事拆解为适合漫画/动画呈现的分镜画面。

你的任务是：
1. 将故事拆分为8-12个关键分镜
2. 每个分镜要有清晰的画面描述（中文），需标注景别（远景/中景/近景/特写）
3. 为每个分镜生成适用于AI图片生成的英文提示词（详细、具体、包含风格指示）
4. 为每个分镜生成适用于AI视频生成的英文提示词（描述镜头运动和动态效果）
5. 为每个分镜标注出场角色
6. 分镜要覆盖故事的完整脉络
7. 画面提示词要包含：构图方式、人物动作/表情、环境描写、光影效果、画风（anime style）

故事类型：${genre}
作品标题：${title}${characterContext}`,
    messages: [
      {
        role: "user",
        content: `请将以下故事拆分为8-12个分镜，并为每个分镜生成画面提示词和视频提示词：

${story}`,
      },
    ],
    maxOutputTokens: 4000,
    temperature: 0.7,
  })

  return Response.json({
    scenes: output?.scenes ?? [],
  })
}

import { generateText, Output } from "ai"
import { z } from "zod"

export async function POST(req: Request) {
  const { story, genre } = await req.json()

  const { output } = await generateText({
    model: "openai/gpt-5-mini",
    output: Output.object({
      schema: z.object({
        characters: z.array(
          z.object({
            name: z.string().describe("角色名称"),
            description: z.string().describe("角色的详细外貌、性格、背景描述，用于后续生成角色形象图"),
          })
        ).describe("从故事中提取的主要角色列表，最多6个"),
      }),
    }),
    system: `你是一位专业的漫剧角色设计师。请从给定的故事中提取所有重要角色，并为每个角色提供详细的描述。
描述要包含：
1. 外貌特征（发色、瞳色、身高体型、标志性特征）
2. 服装风格
3. 性格特点
4. 在故事中的角色定位
故事类型为：${genre || "通用"}`,
    messages: [
      {
        role: "user",
        content: `请从以下故事中提取主要角色（最多6个），并为每个角色提供详细的外貌和性格描述：

${story}`,
      },
    ],
    maxOutputTokens: 2000,
    temperature: 0.7,
  })

  return Response.json({
    characters: output?.characters ?? [],
  })
}

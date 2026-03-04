import { generateText, Output } from "ai"
import { z } from "zod"

export async function POST(req: Request) {
  const { story, genre, title } = await req.json()

  const { output } = await generateText({
    model: "openai/gpt-5-mini",
    output: Output.object({
      schema: z.object({
        title: z.string().describe("故事标题，如果用户已提供则保留原标题"),
        expandedStory: z
          .string()
          .describe(
            "扩展后的完整故事剧本，至少800字，包含场景描写、人物对话、情节发展"
          ),
      }),
    }),
    system: `你是一位专业的漫剧编剧，擅长将简短的故事灵感扩展为完整的漫剧剧本。
你需要：
1. 保留用户的核心创意和故事走向
2. 丰富场景描写、人物对话、情绪氛围
3. 构建清晰的故事结构（开端、发展、高潮、结局）
4. 每个场景要有画面感，适合漫画呈现
5. 对话要自然生动，符合角色性格
6. 故事类型为：${genre || "通用"}`,
    messages: [
      {
        role: "user",
        content: `请将以下故事灵感扩展为完整的漫剧剧本：

${title ? `标题：${title}\n` : ""}故事灵感：
${story}

请生成至少800字的完整故事脚本，包含详细的场景描写和角色对话。`,
      },
    ],
    maxOutputTokens: 4000,
    temperature: 0.8,
  })

  return Response.json({
    expandedStory: output?.expandedStory ?? "",
    title: output?.title ?? title ?? "",
  })
}

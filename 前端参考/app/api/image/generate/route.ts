import { generateText } from "ai"

export async function POST(req: Request) {
  const { type, prompt, title, story, genre, style, name, description } = await req.json()

  let imagePrompt = ""

  if (type === "cover") {
    imagePrompt = `创建一张${style || "动漫风格"}的漫剧封面图。
故事标题：${title}
故事类型：${genre}
故事概要：${story?.slice(0, 300)}
要求：
- 画面精美，构图具有冲击力
- 体现故事的核心氛围和类型
- 色彩丰富，适合作为漫剧封面
- 竖版构图，3:4比例
- 不要包含任何文字`
  } else if (type === "character") {
    imagePrompt = `创建一张${style || "动漫风格"}的角色全身立绘。
角色名称：${name}
角色描述：${description}
故事类型：${genre}
要求：
- 角色站立姿势，全身可见
- 面部清晰，表情自然
- 服装细节丰富
- 简洁的纯色背景
- 动漫/漫画风格
- 不要包含任何文字`
  } else if (type === "scene") {
    imagePrompt = prompt || "一张精美的动漫场景图"
  }

  // Use Nano Banana 2 (google/gemini-3.1-flash-image-preview) for image generation
  const result = await generateText({
    model: "google/gemini-3.1-flash-image-preview",
    prompt: imagePrompt,
  })

  let image: string | null = null
  if (result.files) {
    for (const file of result.files) {
      if (file.mediaType?.startsWith("image/")) {
        image = `data:${file.mediaType};base64,${file.base64}`
        break
      }
    }
  }

  return Response.json({ image })
}

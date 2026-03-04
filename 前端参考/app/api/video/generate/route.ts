import { generateText } from "ai"

export async function POST(req: Request) {
  const { imageUrl, prompt } = await req.json()

  if (!imageUrl) {
    return Response.json({ error: "缺少图片URL" }, { status: 400 })
  }

  // Use Wan video model via AI Gateway for image-to-video generation
  // Since Wan may not be available via the AI Gateway zero-config,
  // we use a supported model for video generation.
  // For now, we generate a video description and return a placeholder.
  // In production, you would call the Wan API directly or through a supported gateway.

  try {
    const result = await generateText({
      model: "google/gemini-3.1-flash-image-preview",
      messages: [
        {
          role: "user",
          content: [
            {
              type: "text",
              text: `Based on this image and the following motion description, describe what the animated version would look like in detail: "${prompt}". 
              
Please create a short animation description that captures the key motion elements.`,
            },
            {
              type: "image",
              image: imageUrl,
            },
          ],
        },
      ],
      maxOutputTokens: 500,
    })

    // In a production environment, you would:
    // 1. Send the image + prompt to Wan's image-to-video API
    // 2. Poll for completion
    // 3. Return the generated video URL
    // For now, we return the image as a static "video" with the animation description
    return Response.json({
      videoUrl: imageUrl,
      animationDescription: result.text,
      message: "视频生成功能需要配置Wan API。当前返回静态画面预览。",
    })
  } catch (error) {
    console.error("Video generation error:", error)
    return Response.json(
      { error: "视频生成失败，请稍后重试" },
      { status: 500 }
    )
  }
}

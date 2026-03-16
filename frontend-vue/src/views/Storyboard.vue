<template>
  <div class="min-h-screen bg-muted/30 pt-16">
    <header class="sticky top-16 z-40 border-b border-border bg-background">
      <div class="mx-auto flex h-14 items-center justify-between px-4 lg:px-8">
        <div class="flex items-center gap-4">
          <router-link
            :to="backHref"
            class="flex items-center gap-1.5 text-sm text-muted-foreground transition-colors hover:text-foreground"
          >
            <ArrowLeft class="h-4 w-4" />
            <span>{{ backLabel }}</span>
          </router-link>
          <div class="h-5 w-px bg-border" />
          <h1 class="text-base font-semibold text-foreground">
            {{ title }}
          </h1>
          <span class="rounded-md border border-border bg-secondary px-2 py-0.5 text-xs font-medium text-secondary-foreground">
            {{ aspectRatio }}
          </span>
        </div>
        <nav class="flex items-center gap-1 rounded-lg bg-secondary p-1">
          <button
            :class="cn(
              'rounded-md px-4 py-1.5 text-sm font-medium transition-colors',
              activeTab === 'setting'
                ? 'bg-background text-foreground shadow-sm'
                : 'text-muted-foreground hover:text-foreground'
            )"
            @click="activeTab = 'setting'"
          >
            故事设定
          </button>
          <button
            :class="cn(
              'rounded-md px-4 py-1.5 text-sm font-medium transition-colors',
              activeTab === 'storyboard'
                ? 'bg-background text-foreground shadow-sm'
                : 'text-muted-foreground hover:text-foreground'
            )"
            @click="activeTab = 'storyboard'"
          >
            分镜
          </button>
        </nav>
        <div class="w-40" />
      </div>
    </header>

    <StorySettingPanel
      v-if="activeTab === 'setting'"
      :title="title"
      :genre="genre"
      :story="story"
      :coverUrl="coverUrl"
      :characters="characters"
    />
    <main v-else class="mx-auto max-w-7xl px-4 py-6 lg:px-8">
      <div class="mb-6 flex items-center justify-between">
        <h2 class="text-xl font-bold text-foreground">分镜</h2>
        <div v-if="scenes.length > 0" class="flex items-center gap-2">
          <Button
            :disabled="isBatchGenerating"
            class="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
            @click="batchGenerateAll"
          >
            <template v-if="isBatchGenerating">
              <Loader2 class="h-4 w-4 animate-spin" />
              批量生成中...
            </template>
            <template v-else>
              <Sparkles class="h-4 w-4" />
              批量生成所有分镜内容
            </template>
          </Button>
          <Button
            variant="outline"
            :disabled="isGeneratingScenes"
            class="gap-2 text-foreground border-foreground/60 hover:text-foreground"
            @click="generateScenes"
          >
            <template v-if="isGeneratingScenes">
              <Loader2 class="h-4 w-4 animate-spin" />
              重新生成中...
            </template>
            <template v-else>
              <Sparkles class="h-4 w-4" />
              重新生成分镜
            </template>
          </Button>
        </div>
        <Button
          v-else
          :disabled="isGeneratingScenes"
          class="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
          @click="generateScenes"
        >
          <template v-if="isGeneratingScenes">
            <Loader2 class="h-4 w-4 animate-spin" />
            AI分析故事中...
          </template>
          <template v-else>
            <Sparkles class="h-4 w-4" />
            AI生成分镜
          </template>
        </Button>
      </div>

      <div v-if="scenes.length === 0 && !isGeneratingScenes" class="flex flex-col items-center justify-center rounded-xl border border-dashed border-border bg-card py-24">
        <div class="mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-primary/10">
          <Sparkles class="h-8 w-8 text-primary" />
        </div>
        <h3 class="mb-2 text-lg font-semibold text-foreground">
          准备生成分镜
        </h3>
        <p class="mb-6 max-w-md text-center text-sm text-muted-foreground">
          AI 将根据你的故事自动拆分为 8-12 个关键分镜，并为每个分镜生成画面描述、图片提示词和视频提示词
        </p>
        <Button
          size="lg"
          class="gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
          :disabled="isGeneratingScenes"
          @click="generateScenes"
        >
          <Sparkles class="h-4 w-4" />
          开始生成
        </Button>
      </div>

      <div v-if="isGeneratingScenes && scenes.length === 0" class="flex flex-col items-center justify-center rounded-xl border border-border bg-card py-24">
        <Loader2 class="mb-4 h-10 w-10 animate-spin text-primary" />
        <h3 class="mb-1 text-lg font-semibold text-foreground">
          正在分析故事...
        </h3>
        <p class="text-sm text-muted-foreground">
          AI 正在将故事拆解为分镜画面，请稍候
        </p>
      </div>

      <div class="flex flex-col gap-4">
        <StoryboardPanelCard
          v-for="scene in scenes"
          :key="scene.id"
          :scene="scene"
          :onUpdateScene="updateScene"
          :onGenerateImage="generateSceneImage"
          :onGenerateVideo="generateSceneVideo"
        />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Loader2, Sparkles, ArrowLeft } from 'lucide-vue-next'
import { cn } from '@/lib/utils'
import Button from '@/components/ui/Button.vue'
import StorySettingPanel from '@/components/storyboard/StorySettingPanel.vue'
import StoryboardPanelCard from '@/components/storyboard/StoryboardPanelCard.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref('storyboard')
const scenes = ref([])
const isGeneratingScenes = ref(false)
const isBatchGenerating = ref(false)

const metaTitle = ref('')
const metaGenre = ref('')
const metaStory = ref('')
const metaCover = ref('')
const metaCharacters = ref([])
const title = computed(() => (metaTitle.value || route.query.title || '未命名项目').toString())
const genre = computed(() => (metaGenre.value || route.query.genre || '').toString())
const story = computed(() => (metaStory.value || route.query.story || '').toString())
const aspectRatio = computed(() => (route.query.ratio || '16:9').toString())
const coverUrl = computed(() => (metaCover.value || route.query.cover || '').toString())
const projectId = computed(() => (route.query.projectId || '').toString())
const localProjectId = ref(projectId.value || '')
const backLabel = computed(() => route.query.from === 'studio' ? '返回创作中心' : '返回项目')
const backHref = computed(() => route.query.from === 'studio' ? '/studio' : '/create')
const characters = computed(() => {
  if (metaCharacters.value && metaCharacters.value.length) return metaCharacters.value
  let raw = route.query.characters
  if (!raw) return []
  if (Array.isArray(raw)) raw = raw[0]
  try {
    const parsed = JSON.parse(String(raw))
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})
const characterImageMap = computed(() => {
  const map = new Map()
  for (const c of characters.value) {
    if (c && c.name && c.imageUrl) {
      map.set(c.name, c.imageUrl)
    }
  }
  return map
})
const characterInfoMap = computed(() => {
  const map = new Map()
  for (const c of characters.value) {
    if (c && c.name) {
      map.set(c.name, c.description || '')
    }
  }
  return map
})

const ensureProjectId = async () => {
  if (localProjectId.value) return localProjectId.value
  try {
    const resp = await fetch('/api/projects', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({
        title: title.value || '未命名项目',
        description: story.value || ''
      })
    })
    if (!resp.ok) return ''
    const data = await resp.json()
    if (data.id) {
      localProjectId.value = String(data.id)
      router.replace({
        path: '/storyboard',
        query: {
          ...route.query,
          projectId: String(data.id)
        }
      })
      return localProjectId.value
    }
  } catch (error) {
  }
  return ''
}

const loadScenesFromProject = async () => {
  const pid = await ensureProjectId()
  if (!pid) return
  try {
    // load meta
    const metaRes = await fetch(`/api/projects/${pid}/detail`, {
      credentials: 'include'
    })
    if (metaRes.ok) {
      const meta = await metaRes.json()
      metaTitle.value = meta.title || ''
      metaGenre.value = meta.genre || ''
      metaStory.value = meta.story || ''
      metaCover.value = meta.coverUrl || ''
      metaCharacters.value = Array.isArray(meta.characters) ? meta.characters : []
    }
    // load scenes
    const res = await fetch(`/api/projects/${pid}/scenes`, {
      credentials: 'include'
    })
    if (!res.ok) return
    const data = await res.json()
    if (Array.isArray(data.scenes)) {
      scenes.value = data.scenes.map((s, index) => ({
        id: `scene-${Date.now()}-${index}`,
        sceneNumber: s.sceneNumber || index + 1,
        description: s.description || '',
        imagePrompt: s.imagePrompt || '',
        videoPrompt: s.videoPrompt || '',
        imageUrl: s.imageUrl || null,
        imageError: null,
        videoUrl: s.videoUrl || null,
        generatingImage: false,
        generatingVideo: false,
        characters: s.characters || []
      }))
    }
  } catch (e) {
  }
}

onMounted(async () => {
  if (localProjectId.value) {
    await loadScenesFromProject()
  }
})

const generateScenes = async () => {
  isGeneratingScenes.value = true
  try {
    const res = await fetch('/api/storyboard/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        story: story.value,
        genre: genre.value,
        title: title.value
      })
    })
    const data = await res.json()
    if (Array.isArray(data.scenes)) {
      const newScenes = data.scenes.map((scene, index) => ({
        id: `scene-${Date.now()}-${index}`,
        sceneNumber: index + 1,
        description: scene.description || '',
        imagePrompt: scene.imagePrompt || '',
        videoPrompt: scene.videoPrompt || '',
        imageUrl: null,
        imageError: null,
        videoUrl: null,
        generatingImage: false,
        generatingVideo: false,
        characters: scene.characters || []
      }))
      scenes.value = newScenes
      const pid = await ensureProjectId()
      if (pid) {
        await fetch(`/api/projects/${pid}/scenes/replace`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          credentials: 'include',
          body: JSON.stringify({
            scenes: newScenes.map((scene) => ({
              sceneNumber: scene.sceneNumber,
              description: scene.description,
              imagePrompt: scene.imagePrompt,
              videoPrompt: scene.videoPrompt
            }))
          })
        })
      }
    }
  } catch (error) {
    console.error('Scene generation failed:', error)
  } finally {
    isGeneratingScenes.value = false
  }
}

const sceneSaveTimers = new Map()
const updateScene = (id, updates) => {
  scenes.value = scenes.value.map((scene) => (
    scene.id === id ? { ...scene, ...updates } : scene
  ))
  const target = scenes.value.find((scene) => scene.id === id)
  if (target) {
    scheduleSceneSave(target)
  }
}

const scheduleSceneSave = (scene) => {
  if (!localProjectId.value) return
  const key = scene.id
  if (sceneSaveTimers.has(key)) {
    clearTimeout(sceneSaveTimers.get(key))
  }
  const timer = setTimeout(async () => {
    const pid = await ensureProjectId()
    if (!pid) return
    const payload = {
      scenes: [
        {
          sceneNumber: scene.sceneNumber,
          description: scene.description || '',
          imagePrompt: scene.imagePrompt || '',
          videoPrompt: scene.videoPrompt || ''
        }
      ]
    }
    try {
      await fetch(`/api/projects/${pid}/scenes/content`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(payload)
      })
    } catch (error) {
    }
  }, 600)
  sceneSaveTimers.set(key, timer)
}

const generateSceneImage = async (scene) => {
  updateScene(scene.id, { generatingImage: true })
  try {
    const referenceImages = []
    const referenceNames = []
    const missingNames = []
    const isPublicUrl = (u) => {
      if (!u || typeof u !== 'string') return false
      try {
        const parsed = new URL(u)
        const host = (parsed.hostname || '').toLowerCase()
        return !(host === 'localhost' || host === '127.0.0.1' || host === '::1')
      } catch {
        return false
      }
    }
    const summarize = (text, maxLen = 160) => {
      const t = (text || '').replace(/\s+/g, ' ').trim()
      if (t.length <= maxLen) return t
      return t.slice(0, maxLen) + '...'
    }
    if (Array.isArray(scene.characters)) {
      for (const name of scene.characters) {
        const url = characterImageMap.value.get(name)
        if (url && isPublicUrl(url)) {
          referenceImages.push(url)
          referenceNames.push(name)
        } else {
          missingNames.push(name)
        }
      }
    }
    let promptText = scene.imagePrompt
    if (referenceImages.length > 0) {
      const lines = referenceNames.map((name, index) => {
        const desc = characterInfoMap.value.get(name) || ''
        return `images[${index + 1}] -> ${name}${desc ? ` - ${desc}` : ''}`
      })
      const consistency = [
        '一致性要求：',
        '1) 仅绘制上述角色，不新增或替换角色；',
        '2) 每位角色的发色、发型、服饰、配饰、面部特征须严格与对应参考图一致；',
        '3) 若文本与参考图冲突，以参考图为准；',
        '4) 禁止风格漂移，保持与参考图风格一致；'
      ].join('\n')
      promptText = `${scene.imagePrompt}\n\n严格对应关系（按顺序）：\n${lines.join('\n')}\n\n${consistency}`
    }
    const idx = scenes.value.findIndex((s) => s.id === scene.id)
    let prevSummary = ''
    if (idx > 0) {
      const prev = scenes.value[idx - 1]
      if (prev && prev.imageUrl && isPublicUrl(prev.imageUrl)) {
        referenceImages.push(prev.imageUrl)
        promptText = `${promptText}\n\nimages[最后一张] -> 上一镜头参考图（用于保持风格与角色一致性，不改变角色设定）。`
      } else {
        promptText = `${promptText}\n\n上一镜头为本地图片，无法作为远程参考图传入，请根据上一镜头风格在本次图像中保持一致。`
      }
      prevSummary = summarize(prev?.description || '')
    }
    const continuity = [
      '连贯性指令：',
      prevSummary ? `上一镜头概要：${prevSummary}` : '本镜头为首镜或无上一镜头图片参考。',
      '请保持：',
      '- 整体色彩与光照基调连续（除非剧本要求变化）',
      '- 角色服装/道具/贴纸/磨损程度不突变',
      '- 场景中关键物件位置与材质保持一致',
      '- 镜头轴线与方向延续（避免突然反轴），构图风格统一',
      '- 除非描述指出变化，不要突然改变时间、天气与环境风格'
    ].join('\n')
    promptText = `${promptText}\n\n${continuity}`
    if (missingNames.length > 0) {
      promptText = `${promptText}\n\n以下角色暂无参考图，请根据描述保持一致性：${missingNames.join('、')}`
      try { console.warn('缺少角色参考图', missingNames) } catch {}
    }
    const res = await fetch('/api/image/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        type: 'scene',
        prompt: promptText,
        genre: genre.value,
        style: 'anime style',
        images: referenceImages
      })
    })
    const data = await res.json()
    if (res.ok && data.image) {
      updateScene(scene.id, { imageUrl: data.image, generatingImage: false })
      await saveSceneMedia(scene.sceneNumber, data.image, null)
    } else {
      const msg = data && data.error ? String(data.error) : '生成失败'
      updateScene(scene.id, { generatingImage: false, imageError: msg })
    }
  } catch (error) {
    updateScene(scene.id, { generatingImage: false, imageError: '生成失败' })
  }
}

const generateSceneVideo = async (scene) => {
  if (!scene.imageUrl) {
    await generateSceneImage(scene)
    const latest = scenes.value.find((s) => s.id === scene.id)
    if (!latest || !latest.imageUrl) {
      updateScene(scene.id, { generatingVideo: false, videoError: '图片生成失败，无法生成视频' })
      return
    }
    scene = latest
  }
  updateScene(scene.id, { generatingVideo: true, videoError: null })
  try {
    const idx = scenes.value.findIndex((s) => s.id === scene.id)
    const summarize = (text, maxLen = 160) => {
      const t = (text || '').replace(/\s+/g, ' ').trim()
      if (t.length <= maxLen) return t
      return t.slice(0, maxLen) + '...'
    }
    let videoPromptText = scene.videoPrompt || ''
    if (idx > 0) {
      const prev = scenes.value[idx - 1]
      const prevSummary = summarize(prev?.description || '')
      const continuity = [
        '连贯性指令：',
        prevSummary ? `上一镜头概要：${prevSummary}` : '本镜头为首镜或无上一镜头参考。',
        '请保持镜头语法连贯：',
        '- 镜头轴线与方向延续（避免 180 度反轴）',
        '- 角色出入场与站位衔接，不突然跳位/变形/换装',
        '- 运动轨迹与速度顺接，不突变',
        '- 除非描述指出变化，不要突然改变时间、光线、天气'
      ].join('\n')
      videoPromptText = `${videoPromptText}\n\n${continuity}`
    }
    const res = await fetch('/api/video/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        imageUrl: scene.imageUrl || '',
        prompt: videoPromptText
      })
    })
    const data = await res.json()
    if (data.videoUrl) {
      updateScene(scene.id, { videoUrl: data.videoUrl, generatingVideo: false })
      await saveSceneMedia(scene.sceneNumber, null, data.videoUrl)
    } else {
      const taskId = data.taskId
      if (taskId) {
        const result = await pollVideoTask(taskId)
        if (result.videoUrl) {
          updateScene(scene.id, { videoUrl: result.videoUrl, generatingVideo: false })
          await saveSceneMedia(scene.sceneNumber, null, result.videoUrl)
        } else {
          console.error('Video generation timeout or failed', { taskId })
          const message = result && result.message
            ? String(result.message)
            : (result.status && result.status !== 'TIMEOUT'
              ? `生成失败 (${result.status})`
              : '生成超时，请稍后重试')
          updateScene(scene.id, { generatingVideo: false, videoError: message })
        }
      } else {
        const errMsg = (data && data.error) ? String(data.error) : '未获取到任务ID'
        console.error('Video generation task id missing', data)
        updateScene(scene.id, { generatingVideo: false, videoError: errMsg })
      }
    }
  } catch (error) {
    console.error('Video generation failed', error)
    updateScene(scene.id, { generatingVideo: false, videoError: '生成失败，请稍后重试' })
  }
}

const saveSceneMedia = async (sceneNumber, imageUrl, videoUrl) => {
  const pid = await ensureProjectId()
  if (!pid) return
  const payload = {
    scenes: [
      {
        sceneNumber,
        imageUrl: imageUrl || '',
        videoUrl: videoUrl || ''
      }
    ]
  }
  try {
    await fetch(`/api/projects/${pid}/scenes/media`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify(payload)
    })
  } catch (error) {
  }
}

const pollVideoTask = async (taskId) => {
  let lastStatus = ''
  for (let i = 0; i < 900; i++) {
    await new Promise((resolve) => setTimeout(resolve, 2000))
    try {
      const res = await fetch(`/api/video/tasks/${taskId}`)
      if (!res.ok) continue
      const data = await res.json()
      if (data.videoUrl) {
        return { videoUrl: data.videoUrl }
      }
      const status = (data.status || '').toUpperCase()
      const message = data.message || data.error || ''
      if (status) {
        lastStatus = status
      }
      if (status && status !== 'PENDING' && status !== 'RUNNING') {
        console.warn('Video task status', { taskId, status, data })
        return { videoUrl: null, status, message }
      }
      if (status === 'FAILED' || status === 'CANCELED') {
        return { videoUrl: null, status, message }
      }
    } catch (error) {
      console.error('Video task poll failed', { taskId, error })
    }
  }
  return { videoUrl: null, status: lastStatus || 'TIMEOUT' }
}

const batchGenerateAll = async () => {
  isBatchGenerating.value = true
  for (const scene of scenes.value) {
    if (!scene.imageUrl && !scene.generatingImage) {
      await generateSceneImage(scene)
    }
  }
  isBatchGenerating.value = false
}
</script>

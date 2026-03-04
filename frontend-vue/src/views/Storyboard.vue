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
    const resp = await fetch('http://localhost:8081/api/projects', {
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
    const metaRes = await fetch(`http://localhost:8081/api/projects/${pid}/detail`, {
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
    const res = await fetch(`http://localhost:8081/api/projects/${pid}/scenes`, {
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
    const res = await fetch('http://localhost:8081/api/storyboard/generate', {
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
        videoUrl: null,
        generatingImage: false,
        generatingVideo: false,
        characters: scene.characters || []
      }))
      scenes.value = newScenes
      const pid = await ensureProjectId()
      if (pid) {
        await fetch(`http://localhost:8081/api/projects/${pid}/scenes/replace`, {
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
      await fetch(`http://localhost:8081/api/projects/${pid}/scenes/content`, {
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
    if (Array.isArray(scene.characters)) {
      for (const name of scene.characters) {
        const url = characterImageMap.value.get(name)
        if (url) {
          referenceImages.push(url)
        }
      }
    }
    let promptText = scene.imagePrompt
    if (Array.isArray(scene.characters) && scene.characters.length > 0 && referenceImages.length > 0) {
      const lines = scene.characters.map((name, index) => {
        const desc = characterInfoMap.value.get(name) || ''
        return `${index + 1}. ${name}${desc ? ` - ${desc}` : ''}`
      })
      promptText = `${scene.imagePrompt}\n\n参考角色顺序（与 images 数组一致）：\n${lines.join('\n')}`
    }
    const res = await fetch('http://localhost:8081/api/image/generate', {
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
    if (data.image) {
      updateScene(scene.id, { imageUrl: data.image, generatingImage: false })
      await saveSceneMedia(scene.sceneNumber, data.image, null)
    } else {
      updateScene(scene.id, { generatingImage: false })
    }
  } catch (error) {
    updateScene(scene.id, { generatingImage: false })
  }
}

const generateSceneVideo = async (scene) => {
  if (!scene.imageUrl) return
  updateScene(scene.id, { generatingVideo: true, videoError: null })
  try {
    const res = await fetch('http://localhost:8081/api/video/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        imageUrl: scene.imageUrl,
        prompt: scene.videoPrompt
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
          const message = result.status && result.status !== 'TIMEOUT'
            ? `生成失败 (${result.status})`
            : '生成超时，请稍后重试'
          updateScene(scene.id, { generatingVideo: false, videoError: message })
        }
      } else {
        console.error('Video generation task id missing', data)
        updateScene(scene.id, { generatingVideo: false, videoError: '未获取到任务ID' })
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
    await fetch(`http://localhost:8081/api/projects/${pid}/scenes/media`, {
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
      const res = await fetch(`http://localhost:8081/api/video/tasks/${taskId}`)
      if (!res.ok) continue
      const data = await res.json()
      if (data.videoUrl) {
        return { videoUrl: data.videoUrl }
      }
      const status = (data.status || '').toUpperCase()
      if (status) {
        lastStatus = status
      }
      if (status && status !== 'PENDING' && status !== 'RUNNING') {
        console.warn('Video task status', { taskId, status, data })
      }
      if (status === 'FAILED' || status === 'CANCELED') {
        return { videoUrl: null, status }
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

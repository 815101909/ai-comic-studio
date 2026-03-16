<template>
  <div class="flex flex-col gap-8">
    <div class="flex items-center justify-between">
      <div>
        <h2 class="mb-2 text-2xl font-bold text-foreground">角色设计</h2>
        <p class="text-muted-foreground">
          定义主要角色并生成形象，保持角色一致性
        </p>
      </div>
      <div class="flex gap-3">
        <Button variant="outline" @click="autoGenerateCharacters" :disabled="isAutoGenerating" class="gap-2">
          <Wand2 class="h-4 w-4" />
          {{ isAutoGenerating ? '正在分析剧本...' : 'AI 分析角色' }}
        </Button>
        <Button @click="addCharacter" class="gap-2">
          <Plus class="h-4 w-4" />
          添加角色
        </Button>
      </div>
    </div>

    <div v-if="projectData.characters.length === 0" class="flex flex-col items-center justify-center rounded-xl border border-dashed border-border/60 bg-secondary/10 py-16 text-center">
      <div class="mb-4 rounded-full bg-secondary p-4">
        <Users class="h-8 w-8 text-muted-foreground" />
      </div>
      <h3 class="mb-2 text-lg font-medium text-foreground">暂无角色</h3>
      <p class="mb-6 max-w-sm text-sm text-muted-foreground">
        你可以点击上方按钮手动添加角色，或者让AI分析剧本自动提取角色设定
      </p>
      <Button @click="autoGenerateCharacters" :disabled="isAutoGenerating" class="gap-2">
        <Wand2 class="h-4 w-4" />
        一键生成角色列表
      </Button>
    </div>

    <div v-else class="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
      <div 
        v-for="char in projectData.characters" 
        :key="char.id" 
        class="group relative overflow-hidden rounded-xl border border-border/40 bg-card transition-all hover:border-primary/30 hover:shadow-lg"
      >
        <div class="aspect-square relative bg-secondary/30">
          <img 
            v-if="char.imageUrl" 
            :src="char.imageUrl" 
            :alt="char.name" 
            class="h-full w-full object-contain"
          />
          <div v-else class="flex h-full items-center justify-center text-muted-foreground">
            <Users class="h-12 w-12 opacity-20" />
          </div>
          
          <div v-if="char.generating" class="absolute inset-0 flex items-center justify-center bg-background/60 backdrop-blur-sm">
            <Loader2 class="h-8 w-8 animate-spin text-primary" />
          </div>

          <div class="absolute right-2 top-2 opacity-0 transition-opacity group-hover:opacity-100">
            <Button variant="destructive" size="icon" class="h-8 w-8" @click="removeCharacter(char.id)">
              <Trash2 class="h-4 w-4" />
            </Button>
          </div>
        </div>

        <div class="p-4 space-y-3">
          <Input 
            :modelValue="char.name" 
            @update:modelValue="(val) => updateCharacter(char.id, { name: val })"
            placeholder="角色名称"
            class="font-semibold"
          />
          <Textarea 
            :modelValue="char.description"
            @update:modelValue="(val) => updateCharacter(char.id, { description: val })"
            placeholder="外貌特征描述..."
            class="min-h-[80px] text-xs resize-none"
          />
          <Button 
            variant="secondary" 
            size="sm" 
            class="w-full gap-2"
            @click="generateCharacterImage(char)"
            :disabled="char.generating || !char.description"
          >
            <ImagePlus class="h-3.5 w-3.5" />
            生成形象
          </Button>
        </div>
      </div>
    </div>

    <div class="flex justify-between pt-4 border-t border-border/40 mt-auto">
      <Button variant="outline" @click="onBack" class="gap-2 px-6">
        <ArrowLeft class="h-4 w-4" />
        返回上一步
      </Button>
      <Button 
        @click="handleNext" 
        :disabled="projectData.characters.length === 0"
        size="lg" 
        class="gap-2 px-8"
      >
        下一步：分镜生成
        <ArrowRight class="h-4 w-4" />
      </Button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ArrowLeft, ArrowRight, Plus, Loader2, Users, Wand2, Trash2, ImagePlus } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'
import Input from '@/components/ui/Input.vue'
import Textarea from '@/components/ui/Textarea.vue'

const props = defineProps({
  projectData: {
    type: Object,
    required: true
  },
  updateProject: {
    type: Function,
    required: true
  },
  onNext: {
    type: Function,
    required: true
  },
  onBack: {
    type: Function,
    required: true
  }
})

const isAutoGenerating = ref(false)

const addCharacter = () => {
  const newChar = {
    id: Date.now().toString(),
    name: "",
    description: "",
    imageUrl: null,
    generating: false,
  }
  props.updateProject({ characters: [...props.projectData.characters, newChar] })
}

const updateCharacter = (id, updates) => {
  props.updateProject({
    characters: props.projectData.characters.map((c) =>
      c.id === id ? { ...c, ...updates } : c
    ),
  })
}

const removeCharacter = (id) => {
  props.updateProject({
    characters: props.projectData.characters.filter((c) => c.id !== id),
  })
}

const persistCharacters = async (list) => {
  if (!props.projectData.projectId) return
  try {
    await fetch(`/api/projects/${props.projectData.projectId}/characters/replace`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({
        characters: list.map((c) => ({
          name: c.name || '',
          description: c.description || '',
          prompt: c.prompt || '',
          imageUrl: c.imageUrl || ''
        }))
      })
    })
  } catch (error) {
  }
}

const generateCharacterImage = async (character) => {
  updateCharacter(character.id, { generating: true })
  try {
    const resp = await fetch('/api/image/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        type: 'character',
        name: character.name || '角色',
        description: character.description || '',
        genre: props.projectData.genre || '通用',
        style: '动漫风格'
      })
    })
    const data = await resp.json()
    updateCharacter(character.id, { 
      imageUrl: data.image,
      generating: false
    })
    // 将角色与形象图持久化到后端
    await persistCharacters(props.projectData.characters.map((c) => c.id === character.id ? { ...c, imageUrl: data.image } : c))
  } catch (error) {
    console.error("Character image generation failed:", error)
    updateCharacter(character.id, { generating: false })
  }
}

const autoGenerateCharacters = async () => {
  isAutoGenerating.value = true
  try {
    let story = props.projectData.expandedStory || ''
    if (!story && props.projectData.originalStory) {
      const expandResp = await fetch('/api/story/expand', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          title: props.projectData.title,
          genre: props.projectData.genre,
          story: props.projectData.originalStory
        })
      })
      const expandData = await expandResp.json()
      story = expandData.expandedStory || props.projectData.originalStory || ''
      props.updateProject({
        expandedStory: expandData.expandedStory || '',
        title: expandData.title || props.projectData.title || '未命名漫剧项目'
      })
    }
    if (!story) {
      return
    }
    const resp = await fetch('/api/story/characters', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: props.projectData.title || '未命名漫剧项目',
        genre: props.projectData.genre || '通用',
        story,
        expandedStory: story
      })
    })
    const data = await resp.json()
    const list = Array.isArray(data.characters) ? data.characters : []
    const base = Date.now()
    const newChars = list.map((c, idx) => ({
      id: (base + idx).toString(),
      name: c.name || '',
      description: c.description || '',
      imageUrl: null,
      generating: false
    }))
    const merged = [...props.projectData.characters, ...newChars]
    props.updateProject({ characters: merged })
    await persistCharacters(merged)
  } catch (error) {
    console.error("Character generation failed:", error)
  } finally {
    isAutoGenerating.value = false
  }
}

const handleNext = async () => {
  if (props.projectData.characters.length === 0) return
  await persistCharacters(props.projectData.characters)
  props.onNext()
}
</script>

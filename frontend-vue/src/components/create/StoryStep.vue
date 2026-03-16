<template>
  <div class="flex flex-col gap-8">
    <div>
      <h2 class="mb-2 text-2xl font-bold text-foreground">创作你的故事</h2>
      <p class="text-muted-foreground">
        输入你的故事灵感，AI将帮你扩展为完整的漫剧剧本
      </p>
    </div>

    <div class="grid gap-6 lg:grid-cols-2">
      <!-- Left: Input -->
      <div class="flex flex-col gap-5">
        <div>
          <label class="mb-2 block text-sm font-medium text-foreground">作品标题</label>
          <Input
            placeholder="给你的漫剧起个名字..."
            :modelValue="projectData.title"
            @update:modelValue="(val) => updateProject({ title: val })"
            class="bg-input/50"
          />
        </div>

        <div>
          <label class="mb-2 block text-sm font-medium text-foreground">故事类型</label>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="genre in genres"
              :key="genre"
              @click="updateProject({ genre })"
              :class="[
                'rounded-lg border px-3 py-1.5 text-sm font-medium transition-all',
                projectData.genre === genre
                  ? 'border-primary bg-primary/10 text-primary'
                  : 'border-border/60 text-muted-foreground hover:border-primary/30 hover:text-foreground'
              ]"
            >
              {{ genre }}
            </button>
          </div>
        </div>

        <div>
          <label class="mb-2 block text-sm font-medium text-foreground">故事灵感</label>
          <Textarea
            placeholder="写下你的故事灵感，可以是一段简短的描述、一个场景、或者只是一个想法...&#10;&#10;例如：在一个科技高度发达的未来世界，一位年轻的黑客发现了一个被隐藏的真相——所有人类的记忆都被一个神秘组织控制着..."
            :modelValue="projectData.originalStory"
            @update:modelValue="(val) => updateProject({ originalStory: val })"
            class="min-h-[200px] bg-input/50"
          />
        </div>

        <Button 
          @click="handleExpand" 
          :disabled="isExpanding || !projectData.originalStory.trim()"
          class="w-full gap-2"
        >
          <Loader2 v-if="isExpanding" class="h-4 w-4 animate-spin" />
          <Wand2 v-else class="h-4 w-4" />
          {{ isExpanding ? 'AI 正在构思故事...' : 'AI 扩展完整故事' }}
        </Button>
      </div>

      <!-- Right: Output -->
      <div class="rounded-xl border border-border/60 bg-card p-6 shadow-sm">
        <div class="mb-4 flex items-center justify-between">
          <div class="flex items-center gap-2 text-foreground">
            <BookOpen class="h-5 w-5 text-primary" />
            <h3 class="font-semibold">完整故事剧本</h3>
          </div>
          <div v-if="projectData.expandedStory" class="flex items-center gap-1 text-xs text-muted-foreground">
            <Sparkles class="h-3 w-3 text-primary" />
            <span>AI 生成完毕</span>
          </div>
        </div>

        <div v-if="projectData.expandedStory">
          <div class="mb-2 flex justify-end">
            <button
              class="text-xs text-muted-foreground hover:text-foreground"
              @click="showAll = !showAll"
            >
              {{ showAll ? '收起' : '展开全部' }}
            </button>
          </div>
          <div :class="['prose prose-sm dark:prose-invert', showAll ? '' : 'max-h-[600px] overflow-y-auto pr-2']">
            <div class="whitespace-pre-wrap text-foreground/90 leading-relaxed">
              {{ projectData.expandedStory }}
            </div>
          </div>
        </div>
        
        <div v-else class="flex h-[400px] flex-col items-center justify-center gap-4 rounded-lg border border-dashed border-border/60 bg-secondary/20 text-center p-8">
          <div class="rounded-full bg-secondary p-4">
            <Wand2 class="h-8 w-8 text-muted-foreground" />
          </div>
          <div class="max-w-xs space-y-2">
            <h4 class="font-medium text-foreground">等待生成</h4>
            <p class="text-sm text-muted-foreground">
              在左侧输入你的灵感，点击生成按钮，AI将为你创作完整的故事情节
            </p>
          </div>
        </div>
      </div>
    </div>

    <div class="flex justify-end pt-4 border-t border-border/40">
      <Button 
        @click="onNext" 
        :disabled="!canProceed"
        size="lg" 
        class="gap-2 px-8"
      >
        下一步：生成封面
        <ArrowRight class="h-4 w-4" />
      </Button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Wand2, ArrowRight, Loader2, Sparkles, BookOpen } from 'lucide-vue-next'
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
  }
})

const showAll = ref(false)
const isExpanding = ref(false)
const genres = ["奇幻冒险", "赛博朋克", "武侠传奇", "科幻战争", "都市爱情", "悬疑推理", "魔法幻想", "蒸汽朋克"]

const canProceed = computed(() => {
  return props.projectData.title?.trim() && props.projectData.expandedStory?.trim()
})

const handleExpand = async () => {
  if (!props.projectData.originalStory.trim()) return
  
  isExpanding.value = true
  try {
    const resp = await fetch('/api/story/expand', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        title: props.projectData.title,
        genre: props.projectData.genre,
        story: props.projectData.originalStory
      })
    })
    const data = await resp.json()
    props.updateProject({
      expandedStory: data.expandedStory || '',
      coverPrompt: data.coverPrompt || '',
      title: data.title || props.projectData.title || '未命名漫剧项目'
    })
    let pid = props.projectData.projectId
    if (!pid) {
      try {
        const createResp = await fetch('/api/projects', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          credentials: 'include',
          body: JSON.stringify({
            title: data.title || props.projectData.title || '未命名项目',
            description: props.projectData.originalStory || ''
          })
        })
        if (createResp.ok) {
          const createData = await createResp.json()
          if (createData.id) {
            pid = createData.id
            props.updateProject({ projectId: pid })
          }
        }
      } catch (e) {}
    }
    if (pid) {
      await fetch(`/api/projects/${props.projectData.projectId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({
          title: data.title || props.projectData.title || '未命名漫剧项目',
          description: props.projectData.originalStory || ''
        })
      })
      await fetch(`/api/projects/${pid}/stories`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({
          userPrompt: props.projectData.originalStory || '',
          expandedStory: data.expandedStory || '',
          model: 'DeepSeek',
          status: 'DONE'
        })
      })
    }
    
  } catch (error) {
    console.error("Story expansion failed:", error)
  } finally {
    isExpanding.value = false
  }
}
</script>

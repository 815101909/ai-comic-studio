<template>
  <div class="flex flex-col gap-8">
    <div>
      <h2 class="mb-2 text-2xl font-bold text-foreground">生成封面</h2>
      <p class="text-muted-foreground">
        为「{{ projectData.title || "你的作品" }}」选择风格并生成精美封面
      </p>
    </div>

    <div class="grid gap-8 lg:grid-cols-2">
      <!-- Left: Controls -->
      <div class="flex flex-col gap-6">
        <div>
          <label class="mb-3 block text-sm font-medium text-foreground">选择封面风格</label>
          <div class="grid grid-cols-2 gap-3 sm:grid-cols-3">
            <button
              v-for="style in coverStyles"
              :key="style"
              @click="selectedStyle = style"
              :class="[
                'rounded-xl border px-4 py-3 text-sm font-medium transition-all',
                selectedStyle === style
                  ? 'border-primary bg-primary/10 text-primary'
                  : 'border-border/60 text-muted-foreground hover:border-primary/30 hover:text-foreground'
              ]"
            >
              {{ style }}
            </button>
          </div>
        </div>

        <div class="rounded-xl border border-border/40 bg-card p-4">
          <h3 class="mb-2 text-sm font-medium text-card-foreground">故事摘要</h3>
          <p class="text-sm leading-relaxed text-muted-foreground line-clamp-6">
            {{ projectData.expandedStory || projectData.originalStory || "暂无故事内容" }}
          </p>
        </div>

        <div class="rounded-xl border border-border/40 bg-card p-4">
          <div class="mb-2 flex items-center justify-between">
            <h3 class="text-sm font-medium text-card-foreground">封面提示词</h3>
            <span v-if="projectData.coverPrompt" class="text-xs text-muted-foreground">已自动生成，可直接使用</span>
          </div>
          <textarea
            rows="3"
            :value="projectData.coverPrompt"
            @input="(e) => updateProject({ coverPrompt: e.target.value })"
            class="w-full resize-none rounded-md border border-border bg-input/50 px-3 py-2 text-sm text-foreground placeholder:text-muted-foreground focus:outline-none"
            placeholder="根据故事生成的封面提示词将显示在这里，你也可以手动修改"
          />
        </div>

        <div class="flex gap-3">
          <Button
            @click="handleGenerate"
            :disabled="isGenerating"
            class="flex-1 gap-2 bg-primary text-primary-foreground hover:bg-primary/90"
          >
            <Loader2 v-if="isGenerating" class="h-4 w-4 animate-spin" />
            <RefreshCw v-else-if="projectData.coverImage" class="h-4 w-4" />
            <ImagePlus v-else class="h-4 w-4" />
            {{ isGenerating ? '正在生成封面...' : (projectData.coverImage ? '重新生成' : '生成封面') }}
          </Button>
        </div>
      </div>

      <!-- Right: Preview -->
      <div class="flex flex-col items-center justify-center rounded-xl border border-border/60 bg-card p-2 shadow-sm aspect-[3/4]">
        <div v-if="projectData.coverImage" class="relative h-full w-full overflow-hidden rounded-lg">
          <img
            :src="projectData.coverImage"
            :alt="projectData.title"
            class="h-full w-full object-cover"
            @load="coverLoaded = true"
            @error="onCoverError"
          />
          <div v-if="coverLoaded" class="absolute bottom-0 left-0 right-0 bg-gradient-to-t from-black/70 to-transparent p-6 text-white">
            <h3 class="text-2xl font-bold">{{ projectData.title }}</h3>
            <p class="mt-1 text-sm opacity-90">{{ projectData.genre }} • {{ selectedStyle }}</p>
          </div>
          <div v-else class="absolute inset-0 flex items-center justify-center bg-secondary/30 text-sm text-muted-foreground">
            图片加载中或已失效
          </div>
        </div>
        
        <div v-else class="flex h-full w-full flex-col items-center justify-center gap-4 rounded-lg border border-dashed border-border/60 bg-secondary/20 p-8 text-center">
          <div class="rounded-full bg-secondary p-4">
            <ImagePlus class="h-10 w-10 text-muted-foreground" />
          </div>
          <div class="max-w-xs space-y-2">
            <h4 class="font-medium text-foreground">封面预览区域</h4>
            <p class="text-sm text-muted-foreground">
              选择一种风格并点击生成，AI将为你绘制专属封面
            </p>
          </div>
        </div>
      </div>
    </div>

    <div class="flex justify-between pt-4 border-t border-border/40">
      <Button variant="outline" @click="onBack" class="gap-2 px-6">
        <ArrowLeft class="h-4 w-4" />
        返回上一步
      </Button>
      <Button 
        @click="onNext" 
        :disabled="!projectData.coverImage"
        size="lg" 
        class="gap-2 px-8"
      >
        下一步：角色设计
        <ArrowRight class="h-4 w-4" />
      </Button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ArrowLeft, ArrowRight, Loader2, ImagePlus, RefreshCw } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'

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

const isGenerating = ref(false)
const coverLoaded = ref(false)
const onCoverError = () => {
  coverLoaded.value = false
}
const selectedStyle = ref("动漫风格")
const coverStyles = ["动漫风格", "水墨风格", "赛博朋克", "油画风格", "像素风格", "写实风格"]

const handleGenerate = async () => {
  isGenerating.value = true
  try {
    const prompt = props.projectData.coverPrompt
      ? `${props.projectData.coverPrompt}；风格：${selectedStyle.value}`
      : [
          props.projectData.title ? `标题：“${props.projectData.title}”` : '',
          props.projectData.genre ? `类型：${props.projectData.genre}` : '',
          `风格：${selectedStyle.value}`,
          (props.projectData.expandedStory || props.projectData.originalStory || '').slice(0, 300)
        ].filter(Boolean).join("；")

    const resp = await fetch('http://localhost:8081/api/image/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        type: 'cover',
        prompt,
        width: 768,
        height: 1024,
        scale: 2.5
      })
    })
    const data = await resp.json()
    coverLoaded.value = false
    props.updateProject({ coverImage: data.image })
    if (props.projectData.projectId && data.image) {
      try {
        await fetch(`http://localhost:8081/api/projects/${props.projectData.projectId}/cover`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          credentials: 'include',
          body: JSON.stringify({ imageUrl: data.image })
        })
      } catch (e) {}
    }
  } catch (error) {
    console.error("Cover generation failed:", error)
  } finally {
    isGenerating.value = false
  }
}
</script>

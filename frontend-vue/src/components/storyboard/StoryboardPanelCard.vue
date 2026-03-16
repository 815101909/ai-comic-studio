<template>
  <div class="overflow-hidden rounded-xl border border-border bg-card">
    <div class="grid grid-cols-1 lg:grid-cols-[minmax(260px,1fr)_minmax(300px,1.5fr)_minmax(300px,1.5fr)]">
      <div class="flex flex-col border-b border-border p-5 lg:border-b-0 lg:border-r">
        <div class="mb-4 flex items-center gap-3">
          <div class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-primary text-sm font-bold text-primary-foreground">
            {{ scene.sceneNumber }}
          </div>
          <h3 class="text-sm font-medium text-muted-foreground">
            Panel Description
          </h3>
        </div>
        <p class="mb-6 flex-1 text-sm leading-relaxed text-foreground">
          {{ scene.description }}
        </p>
        <div v-if="scene.characters && scene.characters.length > 0">
          <div class="mb-2 flex items-center gap-1.5 text-xs font-medium text-muted-foreground">
            <Users class="h-3.5 w-3.5" />
            <span>Characters</span>
          </div>
          <div class="flex flex-wrap gap-1.5">
            <span
              v-for="(char, index) in scene.characters"
              :key="`${scene.id}-${index}`"
              class="inline-flex items-center gap-1.5 rounded-full border border-border bg-secondary px-3 py-1 text-xs font-medium text-secondary-foreground"
            >
              <span class="flex h-5 w-5 items-center justify-center rounded-full bg-primary/20 text-[10px] font-bold text-primary">
                {{ char.charAt(0) }}
              </span>
              {{ char }}
            </span>
          </div>
        </div>
      </div>

      <div class="flex flex-col border-b border-border lg:border-b-0 lg:border-r">
        <div class="flex items-center justify-between border-b border-border px-5 py-3">
          <div class="flex items-center gap-1.5 text-sm font-medium text-muted-foreground">
            <ImagePlus class="h-4 w-4" />
            <span>Storyboard Image</span>
          </div>
          <Button
            variant="outline"
            size="sm"
            :disabled="scene.generatingImage || !scene.imagePrompt"
            class="gap-1.5 text-xs"
            @click="onGenerateImage(scene)"
          >
            <template v-if="scene.generatingImage">
              <Loader2 class="h-3.5 w-3.5 animate-spin" />
              生成中...
            </template>
            <template v-else-if="scene.imageUrl">
              <RefreshCw class="h-3.5 w-3.5" />
              Regenerate
            </template>
            <template v-else>
              <Sparkles class="h-3.5 w-3.5" />
              Generate Image
            </template>
          </Button>
        </div>
        <div class="p-4">
          <div class="relative aspect-video overflow-hidden rounded-lg bg-secondary">
            <img
              v-if="scene.imageUrl"
              :src="scene.imageUrl"
              :alt="`Panel ${scene.sceneNumber}`"
              class="h-full w-full object-contain"
            />
            <div v-else-if="scene.generatingImage" class="flex h-full flex-col items-center justify-center gap-2">
              <Loader2 class="h-8 w-8 animate-spin text-primary" />
              <p class="text-xs text-muted-foreground">
                Generating image...
              </p>
            </div>
            <div v-else-if="scene.imageError" class="flex h-full flex-col items-center justify-center gap-2">
              <p class="text-xs text-muted-foreground">
                {{ scene.imageError }}
              </p>
              <Button
                variant="outline"
                size="sm"
                :disabled="!scene.imagePrompt"
                class="gap-1.5 text-xs"
                @click="onGenerateImage(scene)"
              >
                <RefreshCw class="h-3.5 w-3.5" />
                重试生成
              </Button>
            </div>
            <button
              v-else
              :disabled="!scene.imagePrompt"
              class="flex h-full w-full flex-col items-center justify-center gap-2 transition-colors hover:bg-secondary/80 disabled:cursor-not-allowed"
              @click="onGenerateImage(scene)"
            >
              <ImagePlus class="h-10 w-10 text-muted-foreground/40" />
              <p class="text-xs text-muted-foreground">
                Click to generate image
              </p>
            </button>
          </div>
        </div>
      </div>

      <div class="flex flex-col">
        <div class="flex items-center justify-between border-b border-border px-5 py-3">
          <div class="flex items-center gap-1.5 text-sm font-medium text-muted-foreground">
            <Video class="h-4 w-4" />
            <span>Storyboard Video</span>
          </div>
          <Button
            variant="outline"
            size="sm"
            :disabled="scene.generatingVideo || !scene.videoPrompt"
            class="gap-1.5 text-xs"
            @click="onGenerateVideo(scene)"
          >
            <template v-if="scene.generatingVideo">
              <Loader2 class="h-3.5 w-3.5 animate-spin" />
              生成中...
            </template>
            <template v-else-if="scene.videoUrl">
              <RefreshCw class="h-3.5 w-3.5" />
              Regenerate
            </template>
            <template v-else>
              <Sparkles class="h-3.5 w-3.5" />
              Generate Video
            </template>
          </Button>
        </div>
        <div class="p-4">
          <div class="relative aspect-video overflow-hidden rounded-lg bg-secondary">
            <video
              v-if="scene.videoUrl"
              :src="scene.videoUrl"
              class="h-full w-full object-cover"
              controls
              autoplay
              loop
              muted
              @error="handleVideoError"
              @loadeddata="handleVideoLoaded"
            />
            <div v-else-if="scene.generatingVideo" class="flex h-full flex-col items-center justify-center gap-2">
              <Loader2 class="h-8 w-8 animate-spin text-primary" />
              <p class="text-xs text-muted-foreground">
                Generating video...
              </p>
            </div>
            <div v-else-if="scene.videoError" class="flex h-full flex-col items-center justify-center gap-2">
              <p class="text-xs text-muted-foreground">
                {{ scene.videoError }}
              </p>
            </div>
            <button
              v-else
              :disabled="!scene.videoPrompt"
              class="flex h-full w-full flex-col items-center justify-center gap-2 transition-colors hover:bg-secondary/80 disabled:cursor-not-allowed"
              @click="onGenerateVideo(scene)"
            >
              <Video class="h-10 w-10 text-muted-foreground/40" />
              <p class="text-xs text-muted-foreground">
                Click to generate video
              </p>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="border-t border-border">
      <button
        class="flex w-full items-center justify-center gap-1.5 py-2 text-xs text-muted-foreground transition-colors hover:text-foreground"
        @click="showPrompts = !showPrompts"
      >
        <template v-if="showPrompts">
          <ChevronUp class="h-3.5 w-3.5" />
          隐藏提示词
        </template>
        <template v-else>
          <ChevronDown class="h-3.5 w-3.5" />
          编辑提示词
        </template>
      </button>
      <div v-if="showPrompts" class="grid grid-cols-1 gap-4 border-t border-border p-4 lg:grid-cols-2">
        <div>
          <label class="mb-1.5 block text-xs font-medium text-muted-foreground">
            图片生成提示词 (Image Prompt)
          </label>
          <Textarea
            :modelValue="scene.imagePrompt"
            class="min-h-[80px] bg-input/50 text-xs"
            placeholder="English prompt for image generation..."
            @update:modelValue="updateImagePrompt"
          />
        </div>
        <div>
          <label class="mb-1.5 block text-xs font-medium text-muted-foreground">
            视频生成提示词 (Video Prompt)
          </label>
          <Textarea
            :modelValue="scene.videoPrompt"
            class="min-h-[80px] bg-input/50 text-xs"
            placeholder="English prompt for video generation..."
            @update:modelValue="updateVideoPrompt"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Loader2, ImagePlus, Video, RefreshCw, Sparkles, Users, ChevronDown, ChevronUp } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'
import Textarea from '@/components/ui/Textarea.vue'

const props = defineProps({
  scene: {
    type: Object,
    required: true
  },
  onUpdateScene: {
    type: Function,
    required: true
  },
  onGenerateImage: {
    type: Function,
    required: true
  },
  onGenerateVideo: {
    type: Function,
    required: true
  }
})

const showPrompts = ref(false)

const updateImagePrompt = (value) => {
  props.onUpdateScene(props.scene.id, { imagePrompt: value })
}

const updateVideoPrompt = (value) => {
  props.onUpdateScene(props.scene.id, { videoPrompt: value })
}

const handleVideoError = () => {
  props.onUpdateScene(props.scene.id, { videoError: '视频加载失败或已过期', generatingVideo: false, videoUrl: null })
}

const handleVideoLoaded = () => {
  if (props.scene.videoError) {
    props.onUpdateScene(props.scene.id, { videoError: null })
  }
}
</script>

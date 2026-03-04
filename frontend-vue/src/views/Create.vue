<template>
  <div class="min-h-screen bg-background">
    <SiteHeader />
    <main class="pt-16">
      <!-- Step indicator -->
      <div class="border-b border-border/40 bg-card/50">
        <div class="mx-auto max-w-5xl px-6 py-6">
          <div class="mb-4 flex items-center justify-between">
            <button
              v-for="(step, index) in steps"
              :key="step.id"
              @click="index <= currentStep && (currentStep = index)"
              :class="cn(
                'flex items-center gap-2 text-sm font-medium transition-colors',
                index === currentStep
                  ? 'text-primary'
                  : index < currentStep
                    ? 'cursor-pointer text-foreground hover:text-primary'
                    : 'text-muted-foreground'
              )"
            >
              <div
                :class="cn(
                  'flex h-8 w-8 items-center justify-center rounded-lg text-xs font-bold transition-colors',
                  index === currentStep
                    ? 'bg-primary text-primary-foreground'
                    : index < currentStep
                      ? 'bg-primary/20 text-primary'
                      : 'bg-secondary text-muted-foreground'
                )"
              >
                <div v-if="index < currentStep">
                  <Check class="h-4 w-4" />
                </div>
                <component v-else :is="step.icon" class="h-4 w-4" />
              </div>
              <span class="hidden sm:inline">{{ step.label }}</span>
              <div v-if="index < steps.length - 1" class="hidden h-px w-8 bg-border md:block" />
            </button>
          </div>
          
          <div class="h-1 w-full overflow-hidden rounded-full bg-secondary">
            <div 
              class="h-full bg-primary transition-all duration-500 ease-in-out" 
              :style="{ width: `${progressValue}%` }"
            />
          </div>
        </div>
      </div>

      <!-- Step Content -->
      <div class="mx-auto max-w-5xl px-6 py-8 pb-20">
        <transition name="fade" mode="out-in">
          <component 
            :is="currentStepComponent" 
            :projectData="projectData" 
            :updateProject="updateProject"
            :onNext="goNext"
            :onBack="goBack"
          />
        </transition>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { BookOpen, ImagePlus, Users, Check } from 'lucide-vue-next'
import SiteHeader from '@/components/SiteHeader.vue'
import StoryStep from '@/components/create/StoryStep.vue'
import CoverStep from '@/components/create/CoverStep.vue'
import CharacterStep from '@/components/create/CharacterStep.vue'
import { cn } from '@/lib/utils'

const steps = [
  { id: "story", label: "故事创作", icon: BookOpen },
  { id: "cover", label: "封面生成", icon: ImagePlus },
  { id: "characters", label: "角色设计", icon: Users },
]

const router = useRouter()
const currentStep = ref(0)
const projectData = reactive({
  projectId: null,
  title: "",
  genre: "奇幻冒险",
  originalStory: "",
  expandedStory: "",
  coverPrompt: "",
  coverImage: null,
  characters: [],
})

const currentStepComponent = computed(() => {
  switch (currentStep.value) {
    case 0: return StoryStep
    case 1: return CoverStep
    case 2: return CharacterStep
    default: return StoryStep
  }
})

const updateProject = (updates) => {
  Object.assign(projectData, updates)
}

const ensureProject = async () => {
  if (projectData.projectId) return
  try {
    const resp = await fetch('http://localhost:8081/api/projects', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({
        title: projectData.title || '未命名项目',
        description: projectData.originalStory || ''
      })
    })
    if (!resp.ok) return
    const data = await resp.json()
    if (data.id) {
      projectData.projectId = data.id
    }
  } catch (error) {
  }
}

const goNext = async () => {
  if (currentStep.value === steps.length - 1) {
    await ensureProject()
    router.push({
      path: '/storyboard',
      query: {
        projectId: projectData.projectId || '',
        title: projectData.title || '未命名项目',
        genre: projectData.genre || '',
        story: projectData.expandedStory || projectData.originalStory || '',
        ratio: '16:9',
        cover: projectData.coverImage || '',
        characters: JSON.stringify(projectData.characters || [])
      }
    })
    return
  }
  if (currentStep.value === 0) {
    await ensureProject()
  }
  currentStep.value = Math.min(currentStep.value + 1, steps.length - 1)
}

const goBack = () => {
  currentStep.value = Math.max(currentStep.value - 1, 0)
}

const progressValue = computed(() => {
  return ((currentStep.value + 1) / steps.length) * 100
})

onMounted(() => {})
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

<template>
  <form @submit.prevent="handleSubmit" class="flex flex-col gap-5">
    <div>
      <h1 class="text-2xl font-bold text-foreground">创建账号</h1>
      <p class="mt-1.5 text-sm text-muted-foreground">
        注册后即可开始你的AI漫剧创作
      </p>
    </div>

    <!-- Social Register -->
    <div class="flex gap-3">
      <Button
        type="button"
        variant="outline"
        class="h-11 flex-1 gap-2 border-border bg-secondary text-secondary-foreground hover:bg-secondary/80"
      >
        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none">
          <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 0 1-2.2 3.32v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.1z" fill="#4285F4"/>
          <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"/>
          <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" fill="#FBBC05"/>
          <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" fill="#EA4335"/>
        </svg>
        Google
      </Button>
      <Button
        type="button"
        variant="outline"
        class="h-11 flex-1 gap-2 border-border bg-secondary text-secondary-foreground hover:bg-secondary/80"
      >
        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="currentColor">
          <path d="M12 2C6.477 2 2 6.477 2 12c0 4.42 2.865 8.17 6.839 9.49.5.092.682-.217.682-.482 0-.237-.009-.866-.013-1.7-2.782.604-3.369-1.34-3.369-1.34-.454-1.156-1.11-1.464-1.11-1.464-.908-.62.069-.608.069-.608 1.003.07 1.531 1.03 1.531 1.03.892 1.529 2.341 1.087 2.91.831.092-.646.35-1.086.636-1.336-2.22-.253-4.555-1.11-4.555-4.943 0-1.091.39-1.984 1.029-2.683-.103-.253-.446-1.27.098-2.647 0 0 .84-.269 2.75 1.025A9.578 9.578 0 0 1 12 6.836c.85.004 1.705.115 2.504.337 1.909-1.294 2.747-1.025 2.747-1.025.546 1.377.203 2.394.1 2.647.64.699 1.028 1.592 1.028 2.683 0 3.842-2.339 4.687-4.566 4.935.359.309.678.919.678 1.852 0 1.336-.012 2.415-.012 2.743 0 .267.18.578.688.48C19.138 20.167 22 16.418 22 12c0-5.523-4.477-10-10-10z"/>
        </svg>
        GitHub
      </Button>
    </div>

    <!-- Divider -->
    <div class="relative">
      <div class="absolute inset-0 flex items-center">
        <div class="w-full border-t border-border" />
      </div>
      <div class="relative flex justify-center text-xs">
        <span class="bg-background px-3 text-muted-foreground">
          或使用邮箱注册
        </span>
      </div>
    </div>

    <!-- Nickname -->
    <div class="flex flex-col gap-2">
      <Label for="register-nickname">昵称</Label>
      <Input
        id="register-nickname"
        type="text"
        placeholder="你的创作笔名"
        required
        v-model="nickname"
        class="h-11 bg-secondary border-border"
      />
    </div>

    <!-- Email -->
    <div class="flex flex-col gap-2">
      <Label for="register-email">邮箱地址</Label>
      <Input
        id="register-email"
        type="email"
        placeholder="your@email.com"
        required
        v-model="email"
        class="h-11 bg-secondary border-border"
      />
    </div>

    <!-- Password -->
    <div class="flex flex-col gap-2">
      <Label for="register-password">密码</Label>
      <div class="relative">
        <Input
          id="register-password"
          :type="showPassword ? 'text' : 'password'"
          placeholder="至少8位，包含字母和数字"
          required
          minlength="8"
          v-model="password"
          class="h-11 bg-secondary border-border pr-10"
        />
        <button
          type="button"
          class="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground transition-colors"
          @click="showPassword = !showPassword"
          :aria-label="showPassword ? '隐藏密码' : '显示密码'"
        >
          <EyeOff v-if="showPassword" class="h-4 w-4" />
          <Eye v-else class="h-4 w-4" />
        </button>
      </div>
      <!-- Password strength indicator -->
      <PasswordStrength v-if="password.length > 0" :password="password" />
    </div>

    <!-- Confirm Password -->
    <div class="flex flex-col gap-2">
      <Label for="register-confirm">确认密码</Label>
      <Input
        id="register-confirm"
        type="password"
        placeholder="再次输入密码"
        required
        v-model="confirmPassword"
        :class="[
          'h-11 bg-secondary border-border',
          !passwordMatch ? 'border-destructive' : ''
        ]"
      />
      <p v-if="!passwordMatch" class="text-xs text-destructive">两次输入的密码不一致</p>
    </div>

    <!-- Agreement -->
    <label class="flex items-start gap-2.5 cursor-pointer">
      <input
        type="checkbox"
        v-model="agreed"
        class="mt-0.5 h-4 w-4 rounded border-border accent-primary"
      />
      <span class="text-xs leading-relaxed text-muted-foreground">
        我已阅读并同意
        <span class="text-primary hover:text-primary/80 cursor-pointer">
          服务条款
        </span>
        和
        <span class="text-primary hover:text-primary/80 cursor-pointer">
          隐私政策
        </span>
      </span>
    </label>

    <!-- Submit -->
    <Button
      type="submit"
      :disabled="isLoading || !agreed || !passwordMatch"
      class="h-11 w-full bg-primary text-primary-foreground hover:bg-primary/90"
    >
      <template v-if="isLoading">
        <Loader2 class="mr-2 h-4 w-4 animate-spin" />
        注册中...
      </template>
      <template v-else>
        注册
      </template>
    </Button>

    <p class="text-center text-sm text-muted-foreground">
      已有账号?
      <button
        type="button"
        @click="$emit('switch-to-login')"
        class="font-medium text-primary hover:text-primary/80 transition-colors"
      >
        立即登录
      </button>
    </p>
  </form>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Eye, EyeOff, Loader2 } from 'lucide-vue-next'
import Button from '@/components/ui/Button.vue'
import Input from '@/components/ui/Input.vue'
import Label from '@/components/ui/Label.vue'
import PasswordStrength from './PasswordStrength.vue'
import { fetchMe } from '@/lib/auth'

const emit = defineEmits(['switch-to-login'])
const router = useRouter()

const nickname = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const agreed = ref(false)
const showPassword = ref(false)
const isLoading = ref(false)

const passwordMatch = computed(() => {
  return confirmPassword.value === '' || password.value === confirmPassword.value
})

const handleSubmit = async () => {
  if (!passwordMatch.value || !agreed.value) return
  isLoading.value = true
  try {
    const res = await fetch('http://localhost:8081/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({ nickname: nickname.value, email: email.value, password: password.value }),
    })
    if (!res.ok) {
      throw new Error('注册失败')
    }
    const data = await res.json()
    await fetchMe()
    router.push('/')
  } catch (e) {
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen pt-24 pb-12 bg-background">
    <div class="mx-auto max-w-4xl px-6">
      <div class="flex flex-col gap-8">
        <!-- Header -->
        <div class="flex items-center gap-4">
          <div class="h-20 w-20 rounded-full bg-primary text-black flex items-center justify-center text-3xl font-bold">
            {{ initials }}
          </div>
          <div>
            <h1 class="text-3xl font-bold tracking-tight text-foreground">{{ displayName }}</h1>
            <p class="text-muted-foreground">{{ authState.user?.email }}</p>
          </div>
        </div>

        <!-- Content -->
        <div class="grid gap-6 md:grid-cols-[240px_1fr]">
          <!-- Sidebar -->
          <nav class="flex flex-col gap-1 text-sm text-muted-foreground">
            <button
              v-for="item in navItems"
              :key="item.value"
              :class="[
                'justify-start text-left px-3 py-2 rounded-md transition-colors',
                activeTab === item.value
                  ? 'bg-secondary text-foreground font-medium'
                  : 'hover:bg-secondary/50 hover:text-foreground'
              ]"
              @click="activeTab = item.value"
            >
              {{ item.label }}
            </button>
          </nav>

          <!-- Main Panel -->
          <div class="flex flex-col gap-6">
            <!-- Profile Settings -->
            <div v-if="activeTab === 'profile'" class="rounded-lg border border-border bg-card p-6 shadow-sm">
              <h2 class="text-lg font-semibold text-foreground mb-4">基本信息</h2>
              <form class="flex flex-col gap-4 max-w-md">
                <div class="flex flex-col gap-2">
                  <Label>昵称</Label>
                  <Input :model-value="authState.user?.nickname" readonly disabled class="bg-muted" />
                  <p class="text-xs text-muted-foreground">昵称目前不可修改</p>
                </div>
                <div class="flex flex-col gap-2">
                  <Label>邮箱</Label>
                  <Input :model-value="authState.user?.email" readonly disabled class="bg-muted" />
                </div>
                <div class="flex flex-col gap-2">
                  <Label>积分</Label>
                  <div class="flex items-center gap-2">
                    <span class="inline-flex items-center rounded-md border border-transparent bg-primary/10 px-2.5 py-0.5 text-sm font-semibold text-primary">
                      {{ authState.user?.points ?? 0 }} 分
                    </span>
                  </div>
                </div>
                <div class="flex flex-col gap-2">
                  <Label>角色</Label>
                  <div class="flex items-center gap-2">
                    <span class="inline-flex items-center rounded-md border border-transparent bg-primary/10 px-2.5 py-0.5 text-xs font-semibold text-primary transition-colors hover:bg-primary/20 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2">
                      {{ authState.user?.role || 'USER' }}
                    </span>
                  </div>
                </div>
              </form>
            </div>

            <!-- Usage/Plan -->
            <div v-if="activeTab === 'plan'" class="rounded-lg border border-border bg-card p-6 shadow-sm">
              <h2 class="text-lg font-semibold text-foreground mb-4">订阅与用量</h2>
              <div class="flex flex-col gap-6">
                <div class="rounded-md bg-muted p-4">
                  <div class="flex items-center justify-between mb-2">
                    <span class="text-sm font-medium">当前套餐</span>
                    <span class="text-sm font-bold text-primary">免费版</span>
                  </div>
                  <div class="h-2 w-full rounded-full bg-background overflow-hidden">
                    <div class="h-full bg-primary w-[30%]"></div>
                  </div>
                  <div class="flex justify-between mt-2 text-xs text-muted-foreground">
                    <span>已用额度: 30%</span>
                    <span>重置日期: 2026-04-01</span>
                  </div>
                </div>
                <Button variant="outline" class="w-fit">升级套餐</Button>
              </div>
            </div>

            <!-- Security -->
            <div v-if="activeTab === 'security'" class="rounded-lg border border-border bg-card p-6 shadow-sm">
              <h2 class="text-lg font-semibold text-foreground mb-4">安全设置</h2>
              <div class="flex flex-col gap-4">
                <div class="flex items-center justify-between py-2 border-b border-border/50">
                  <div>
                    <div class="font-medium">登录密码</div>
                    <div class="text-sm text-muted-foreground">上次修改于 30 天前</div>
                  </div>
                  <Button variant="outline" size="sm">修改密码</Button>
                </div>
                <div class="flex items-center justify-between py-2">
                  <div>
                    <div class="font-medium">注销账号</div>
                    <div class="text-sm text-muted-foreground">永久删除账号及所有数据</div>
                  </div>
                  <Button variant="destructive" size="sm">注销</Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { authState, fetchMe } from '@/lib/auth'
import Button from '@/components/ui/Button.vue'
import Input from '@/components/ui/Input.vue'
import Label from '@/components/ui/Label.vue'

const router = useRouter()
const activeTab = ref('profile')

const navItems = [
  { label: '个人资料', value: 'profile' },
  { label: '订阅计划', value: 'plan' },
  { label: '账号安全', value: 'security' }
]

onMounted(async () => {
  await fetchMe()
  if (!authState.user) {
    router.push('/login')
  }
})

const displayName = computed(() => {
  if (!authState.user) return ''
  return authState.user.nickname || authState.user.email
})

const initials = computed(() => {
  const name = displayName.value
  if (!name) return ''
  return name.slice(0, 1).toUpperCase()
})
</script>

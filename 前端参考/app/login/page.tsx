"use client"

import { useState } from "react"
import Link from "next/link"
import Image from "next/image"
import { Film, Eye, EyeOff, ArrowLeft, Loader2 } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Tabs, TabsList, TabsTrigger, TabsContent } from "@/components/ui/tabs"

export default function LoginPage() {
  const [tab, setTab] = useState("login")

  return (
    <div className="flex min-h-svh">
      {/* Left - Decorative Panel */}
      <div className="relative hidden w-1/2 lg:block">
        <Image
          src="/images/auth-bg.jpg"
          alt="AI漫剧创作"
          fill
          className="object-cover"
          priority
        />
        <div className="absolute inset-0 bg-gradient-to-r from-background/20 to-background" />
        <div className="absolute inset-0 bg-gradient-to-t from-background via-transparent to-background/60" />

        {/* Brand Overlay */}
        <div className="relative z-10 flex h-full flex-col justify-between p-10">
          <Link href="/" className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary">
              <Film className="h-5 w-5 text-primary-foreground" />
            </div>
            <span className="text-lg font-bold tracking-tight text-foreground">
              MangaAI
            </span>
          </Link>

          <div className="max-w-md">
            <h2 className="text-3xl font-bold leading-tight text-foreground text-balance">
              用AI释放你的创作力
            </h2>
            <p className="mt-3 text-base leading-relaxed text-muted-foreground">
              从故事构思到分镜视频，一站式AI漫剧创作平台，让每个人都能成为漫剧大师。
            </p>
            <div className="mt-8 flex gap-8">
              <Stat value="50,000+" label="创作者" />
              <Stat value="120,000+" label="已生成作品" />
              <Stat value="98%" label="好评率" />
            </div>
          </div>
        </div>
      </div>

      {/* Right - Auth Forms */}
      <div className="flex w-full flex-col lg:w-1/2">
        {/* Top Bar */}
        <div className="flex items-center justify-between p-6">
          <Link
            href="/"
            className="flex items-center gap-2 text-sm text-muted-foreground transition-colors hover:text-foreground"
          >
            <ArrowLeft className="h-4 w-4" />
            返回首页
          </Link>
          {/* Mobile logo */}
          <Link href="/" className="flex items-center gap-2 lg:hidden">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary">
              <Film className="h-4 w-4 text-primary-foreground" />
            </div>
            <span className="text-base font-bold text-foreground">MangaAI</span>
          </Link>
        </div>

        {/* Form Area */}
        <div className="flex flex-1 items-center justify-center px-6 pb-12">
          <div className="w-full max-w-sm">
            <Tabs value={tab} onValueChange={setTab}>
              <TabsList className="mb-8 grid w-full grid-cols-2 bg-secondary">
                <TabsTrigger value="login">登录</TabsTrigger>
                <TabsTrigger value="register">注册</TabsTrigger>
              </TabsList>

              <TabsContent value="login">
                <LoginForm onSwitchToRegister={() => setTab("register")} />
              </TabsContent>

              <TabsContent value="register">
                <RegisterForm onSwitchToLogin={() => setTab("login")} />
              </TabsContent>
            </Tabs>
          </div>
        </div>
      </div>
    </div>
  )
}

function Stat({ value, label }: { value: string; label: string }) {
  return (
    <div>
      <div className="text-xl font-bold text-primary">{value}</div>
      <div className="mt-0.5 text-xs text-muted-foreground">{label}</div>
    </div>
  )
}

/* ===================== Login Form ===================== */
function LoginForm({ onSwitchToRegister }: { onSwitchToRegister: () => void }) {
  const [showPassword, setShowPassword] = useState(false)
  const [isLoading, setIsLoading] = useState(false)
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setIsLoading(true)
    // Simulate login
    await new Promise((r) => setTimeout(r, 1500))
    setIsLoading(false)
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-5">
      <div>
        <h1 className="text-2xl font-bold text-foreground">欢迎回来</h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          登录你的账号，继续创作之旅
        </p>
      </div>

      {/* Social Login */}
      <div className="flex flex-col gap-3">
        <Button
          type="button"
          variant="outline"
          className="h-11 w-full gap-2 border-border bg-secondary text-secondary-foreground hover:bg-secondary/80"
        >
          <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none">
            <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 0 1-2.2 3.32v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.1z" fill="#4285F4"/>
            <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"/>
            <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" fill="#FBBC05"/>
            <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" fill="#EA4335"/>
          </svg>
          使用 Google 登录
        </Button>
        <Button
          type="button"
          variant="outline"
          className="h-11 w-full gap-2 border-border bg-secondary text-secondary-foreground hover:bg-secondary/80"
        >
          <svg className="h-4 w-4" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.477 2 2 6.477 2 12c0 4.42 2.865 8.17 6.839 9.49.5.092.682-.217.682-.482 0-.237-.009-.866-.013-1.7-2.782.604-3.369-1.34-3.369-1.34-.454-1.156-1.11-1.464-1.11-1.464-.908-.62.069-.608.069-.608 1.003.07 1.531 1.03 1.531 1.03.892 1.529 2.341 1.087 2.91.831.092-.646.35-1.086.636-1.336-2.22-.253-4.555-1.11-4.555-4.943 0-1.091.39-1.984 1.029-2.683-.103-.253-.446-1.27.098-2.647 0 0 .84-.269 2.75 1.025A9.578 9.578 0 0 1 12 6.836c.85.004 1.705.115 2.504.337 1.909-1.294 2.747-1.025 2.747-1.025.546 1.377.203 2.394.1 2.647.64.699 1.028 1.592 1.028 2.683 0 3.842-2.339 4.687-4.566 4.935.359.309.678.919.678 1.852 0 1.336-.012 2.415-.012 2.743 0 .267.18.578.688.48C19.138 20.167 22 16.418 22 12c0-5.523-4.477-10-10-10z"/>
          </svg>
          使用 GitHub 登录
        </Button>
      </div>

      {/* Divider */}
      <div className="relative">
        <div className="absolute inset-0 flex items-center">
          <div className="w-full border-t border-border" />
        </div>
        <div className="relative flex justify-center text-xs">
          <span className="bg-background px-3 text-muted-foreground">
            或使用邮箱登录
          </span>
        </div>
      </div>

      {/* Email */}
      <div className="flex flex-col gap-2">
        <Label htmlFor="login-email">邮箱地址</Label>
        <Input
          id="login-email"
          type="email"
          placeholder="your@email.com"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          className="h-11 bg-secondary border-border"
        />
      </div>

      {/* Password */}
      <div className="flex flex-col gap-2">
        <div className="flex items-center justify-between">
          <Label htmlFor="login-password">密码</Label>
          <button
            type="button"
            className="text-xs text-primary hover:text-primary/80 transition-colors"
          >
            忘记密码?
          </button>
        </div>
        <div className="relative">
          <Input
            id="login-password"
            type={showPassword ? "text" : "password"}
            placeholder="输入你的密码"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className="h-11 bg-secondary border-border pr-10"
          />
          <button
            type="button"
            className="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground transition-colors"
            onClick={() => setShowPassword(!showPassword)}
            aria-label={showPassword ? "隐藏密码" : "显示密码"}
          >
            {showPassword ? (
              <EyeOff className="h-4 w-4" />
            ) : (
              <Eye className="h-4 w-4" />
            )}
          </button>
        </div>
      </div>

      {/* Submit */}
      <Button
        type="submit"
        disabled={isLoading}
        className="h-11 w-full bg-primary text-primary-foreground hover:bg-primary/90"
      >
        {isLoading ? (
          <>
            <Loader2 className="mr-2 h-4 w-4 animate-spin" />
            登录中...
          </>
        ) : (
          "登录"
        )}
      </Button>

      <p className="text-center text-sm text-muted-foreground">
        还没有账号?{" "}
        <button
          type="button"
          onClick={onSwitchToRegister}
          className="font-medium text-primary hover:text-primary/80 transition-colors"
        >
          立即注册
        </button>
      </p>
    </form>
  )
}

/* ===================== Register Form ===================== */
function RegisterForm({ onSwitchToLogin }: { onSwitchToLogin: () => void }) {
  const [showPassword, setShowPassword] = useState(false)
  const [isLoading, setIsLoading] = useState(false)
  const [nickname, setNickname] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [confirmPassword, setConfirmPassword] = useState("")
  const [agreed, setAgreed] = useState(false)

  const passwordMatch = confirmPassword === "" || password === confirmPassword

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!passwordMatch || !agreed) return
    setIsLoading(true)
    await new Promise((r) => setTimeout(r, 1500))
    setIsLoading(false)
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-5">
      <div>
        <h1 className="text-2xl font-bold text-foreground">创建账号</h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          注册后即可开始你的AI漫剧创作
        </p>
      </div>

      {/* Social Register */}
      <div className="flex gap-3">
        <Button
          type="button"
          variant="outline"
          className="h-11 flex-1 gap-2 border-border bg-secondary text-secondary-foreground hover:bg-secondary/80"
        >
          <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none">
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
          className="h-11 flex-1 gap-2 border-border bg-secondary text-secondary-foreground hover:bg-secondary/80"
        >
          <svg className="h-4 w-4" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.477 2 2 6.477 2 12c0 4.42 2.865 8.17 6.839 9.49.5.092.682-.217.682-.482 0-.237-.009-.866-.013-1.7-2.782.604-3.369-1.34-3.369-1.34-.454-1.156-1.11-1.464-1.11-1.464-.908-.62.069-.608.069-.608 1.003.07 1.531 1.03 1.531 1.03.892 1.529 2.341 1.087 2.91.831.092-.646.35-1.086.636-1.336-2.22-.253-4.555-1.11-4.555-4.943 0-1.091.39-1.984 1.029-2.683-.103-.253-.446-1.27.098-2.647 0 0 .84-.269 2.75 1.025A9.578 9.578 0 0 1 12 6.836c.85.004 1.705.115 2.504.337 1.909-1.294 2.747-1.025 2.747-1.025.546 1.377.203 2.394.1 2.647.64.699 1.028 1.592 1.028 2.683 0 3.842-2.339 4.687-4.566 4.935.359.309.678.919.678 1.852 0 1.336-.012 2.415-.012 2.743 0 .267.18.578.688.48C19.138 20.167 22 16.418 22 12c0-5.523-4.477-10-10-10z"/>
          </svg>
          GitHub
        </Button>
      </div>

      {/* Divider */}
      <div className="relative">
        <div className="absolute inset-0 flex items-center">
          <div className="w-full border-t border-border" />
        </div>
        <div className="relative flex justify-center text-xs">
          <span className="bg-background px-3 text-muted-foreground">
            或使用邮箱注册
          </span>
        </div>
      </div>

      {/* Nickname */}
      <div className="flex flex-col gap-2">
        <Label htmlFor="register-nickname">昵称</Label>
        <Input
          id="register-nickname"
          type="text"
          placeholder="你的创作笔名"
          required
          value={nickname}
          onChange={(e) => setNickname(e.target.value)}
          className="h-11 bg-secondary border-border"
        />
      </div>

      {/* Email */}
      <div className="flex flex-col gap-2">
        <Label htmlFor="register-email">邮箱地址</Label>
        <Input
          id="register-email"
          type="email"
          placeholder="your@email.com"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          className="h-11 bg-secondary border-border"
        />
      </div>

      {/* Password */}
      <div className="flex flex-col gap-2">
        <Label htmlFor="register-password">密码</Label>
        <div className="relative">
          <Input
            id="register-password"
            type={showPassword ? "text" : "password"}
            placeholder="至少8位，包含字母和数字"
            required
            minLength={8}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className="h-11 bg-secondary border-border pr-10"
          />
          <button
            type="button"
            className="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground transition-colors"
            onClick={() => setShowPassword(!showPassword)}
            aria-label={showPassword ? "隐藏密码" : "显示密码"}
          >
            {showPassword ? (
              <EyeOff className="h-4 w-4" />
            ) : (
              <Eye className="h-4 w-4" />
            )}
          </button>
        </div>
        {/* Password strength indicator */}
        {password.length > 0 && (
          <PasswordStrength password={password} />
        )}
      </div>

      {/* Confirm Password */}
      <div className="flex flex-col gap-2">
        <Label htmlFor="register-confirm">确认密码</Label>
        <Input
          id="register-confirm"
          type="password"
          placeholder="再次输入密码"
          required
          value={confirmPassword}
          onChange={(e) => setConfirmPassword(e.target.value)}
          className={`h-11 bg-secondary border-border ${
            !passwordMatch ? "border-destructive" : ""
          }`}
        />
        {!passwordMatch && (
          <p className="text-xs text-destructive">两次输入的密码不一致</p>
        )}
      </div>

      {/* Agreement */}
      <label className="flex items-start gap-2.5 cursor-pointer">
        <input
          type="checkbox"
          checked={agreed}
          onChange={(e) => setAgreed(e.target.checked)}
          className="mt-0.5 h-4 w-4 rounded border-border accent-primary"
        />
        <span className="text-xs leading-relaxed text-muted-foreground">
          我已阅读并同意{" "}
          <span className="text-primary hover:text-primary/80 cursor-pointer">
            服务条款
          </span>{" "}
          和{" "}
          <span className="text-primary hover:text-primary/80 cursor-pointer">
            隐私政策
          </span>
        </span>
      </label>

      {/* Submit */}
      <Button
        type="submit"
        disabled={isLoading || !agreed || !passwordMatch}
        className="h-11 w-full bg-primary text-primary-foreground hover:bg-primary/90"
      >
        {isLoading ? (
          <>
            <Loader2 className="mr-2 h-4 w-4 animate-spin" />
            注册中...
          </>
        ) : (
          "注册"
        )}
      </Button>

      <p className="text-center text-sm text-muted-foreground">
        已有账号?{" "}
        <button
          type="button"
          onClick={onSwitchToLogin}
          className="font-medium text-primary hover:text-primary/80 transition-colors"
        >
          立即登录
        </button>
      </p>
    </form>
  )
}

/* ===================== Password Strength ===================== */
function PasswordStrength({ password }: { password: string }) {
  const checks = [
    { label: "至少8位", pass: password.length >= 8 },
    { label: "包含字母", pass: /[a-zA-Z]/.test(password) },
    { label: "包含数字", pass: /\d/.test(password) },
    { label: "包含特殊字符", pass: /[^a-zA-Z0-9]/.test(password) },
  ]
  const passed = checks.filter((c) => c.pass).length
  const strength = passed <= 1 ? "弱" : passed <= 2 ? "中" : passed <= 3 ? "强" : "极强"
  const colors = ["bg-destructive", "bg-chart-5", "bg-primary", "bg-accent"]
  const barColor = colors[Math.min(passed - 1, 3)] || "bg-muted"

  return (
    <div className="flex flex-col gap-2">
      <div className="flex items-center gap-2">
        <div className="flex flex-1 gap-1">
          {[0, 1, 2, 3].map((i) => (
            <div
              key={i}
              className={`h-1 flex-1 rounded-full transition-colors ${
                i < passed ? barColor : "bg-muted"
              }`}
            />
          ))}
        </div>
        <span
          className={`text-xs font-medium ${
            passed <= 1
              ? "text-destructive"
              : passed <= 2
                ? "text-chart-5"
                : "text-primary"
          }`}
        >
          {strength}
        </span>
      </div>
      <div className="flex flex-wrap gap-x-3 gap-y-1">
        {checks.map((check) => (
          <span
            key={check.label}
            className={`text-xs ${
              check.pass ? "text-primary" : "text-muted-foreground"
            }`}
          >
            {check.pass ? "+" : "-"} {check.label}
          </span>
        ))}
      </div>
    </div>
  )
}

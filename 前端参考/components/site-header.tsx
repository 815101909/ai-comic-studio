"use client"

import Link from "next/link"
import { useState } from "react"
import { Film, Menu, X, Sparkles } from "lucide-react"
import { Button } from "@/components/ui/button"

export function SiteHeader() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false)

  return (
    <header className="fixed top-0 left-0 right-0 z-50 border-b border-border/40 bg-background/80 backdrop-blur-xl">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-6">
        <Link href="/" className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary">
            <Film className="h-5 w-5 text-primary-foreground" />
          </div>
          <span className="text-lg font-bold tracking-tight text-foreground">MangaAI</span>
        </Link>

        <nav className="hidden items-center gap-8 md:flex">
          <Link href="/" className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">
            首页
          </Link>
          <Link href="/create" className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">
            创作中心
          </Link>
          <Link href="#showcase" className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">
            作品展示
          </Link>
        </nav>

        <div className="hidden items-center gap-3 md:flex">
          <Link href="/login">
            <Button variant="ghost" size="sm" className="text-muted-foreground hover:text-foreground">
              登录
            </Button>
          </Link>
          <Link href="/create">
            <Button size="sm" className="gap-1.5 bg-primary text-primary-foreground hover:bg-primary/90">
              <Sparkles className="h-3.5 w-3.5" />
              开始创作
            </Button>
          </Link>
        </div>

        <button
          className="md:hidden text-foreground"
          onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          aria-label="切换菜单"
        >
          {mobileMenuOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
        </button>
      </div>

      {mobileMenuOpen && (
        <div className="border-t border-border/40 bg-background/95 backdrop-blur-xl md:hidden">
          <nav className="flex flex-col gap-1 p-4">
            <Link href="/" className="rounded-lg px-4 py-2.5 text-sm font-medium text-foreground hover:bg-secondary" onClick={() => setMobileMenuOpen(false)}>
              首页
            </Link>
            <Link href="/create" className="rounded-lg px-4 py-2.5 text-sm font-medium text-foreground hover:bg-secondary" onClick={() => setMobileMenuOpen(false)}>
              创作中心
            </Link>
            <Link href="#showcase" className="rounded-lg px-4 py-2.5 text-sm font-medium text-foreground hover:bg-secondary" onClick={() => setMobileMenuOpen(false)}>
              作品展示
            </Link>
            <div className="mt-2 flex flex-col gap-2 border-t border-border/40 pt-3">
              <Link href="/login">
                <Button variant="ghost" size="sm" className="justify-start text-muted-foreground">
                  登录
                </Button>
              </Link>
              <Link href="/create">
                <Button size="sm" className="w-full gap-1.5 bg-primary text-primary-foreground">
                  <Sparkles className="h-3.5 w-3.5" />
                  开始创作
                </Button>
              </Link>
            </div>
          </nav>
        </div>
      )}
    </header>
  )
}

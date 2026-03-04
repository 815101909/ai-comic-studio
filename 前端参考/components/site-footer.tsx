import Link from "next/link"
import { Film } from "lucide-react"

export function SiteFooter() {
  return (
    <footer className="border-t border-border/40 bg-background">
      <div className="mx-auto max-w-7xl px-6 py-12">
        <div className="flex flex-col items-center justify-between gap-6 md:flex-row">
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary">
              <Film className="h-4 w-4 text-primary-foreground" />
            </div>
            <span className="text-base font-bold text-foreground">MangaAI</span>
          </div>

          <nav className="flex flex-wrap items-center justify-center gap-6">
            <Link href="/" className="text-sm text-muted-foreground transition-colors hover:text-foreground">
              首页
            </Link>
            <Link href="/create" className="text-sm text-muted-foreground transition-colors hover:text-foreground">
              创作中心
            </Link>
            <Link href="#" className="text-sm text-muted-foreground transition-colors hover:text-foreground">
              帮助文档
            </Link>
            <Link href="#" className="text-sm text-muted-foreground transition-colors hover:text-foreground">
              隐私政策
            </Link>
          </nav>

          <p className="text-sm text-muted-foreground">
            &copy; 2026 MangaAI. All rights reserved.
          </p>
        </div>
      </div>
    </footer>
  )
}

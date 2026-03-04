import Link from "next/link"
import { Sparkles, ArrowRight } from "lucide-react"
import { Button } from "@/components/ui/button"

export function CTASection() {
  return (
    <section className="border-t border-border/40 bg-secondary/30 py-24">
      <div className="mx-auto max-w-3xl px-6 text-center">
        <h2 className="mb-4 text-balance text-3xl font-bold text-foreground md:text-4xl">
          准备好开始创作了吗？
        </h2>
        <p className="mx-auto mb-8 max-w-lg text-pretty text-muted-foreground">
          无需任何绘画技能，只需要你的创意想法，AI帮你完成一切
        </p>
        <Link href="/create">
          <Button size="lg" className="gap-2 bg-primary px-10 text-primary-foreground hover:bg-primary/90">
            <Sparkles className="h-4 w-4" />
            立即开始创作
            <ArrowRight className="h-4 w-4" />
          </Button>
        </Link>
      </div>
    </section>
  )
}

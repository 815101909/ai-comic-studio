import { SiteHeader } from "@/components/site-header"
import { SiteFooter } from "@/components/site-footer"
import { HeroSection } from "@/components/home/hero-section"
import { ShowcaseSection } from "@/components/home/showcase-section"
import { FeaturesSection } from "@/components/home/features-section"
import { WorkflowSection } from "@/components/home/workflow-section"
import { CTASection } from "@/components/home/cta-section"

export default function HomePage() {
  return (
    <div className="min-h-screen">
      <SiteHeader />
      <main className="pt-16">
        <HeroSection />
        <ShowcaseSection />
        <FeaturesSection />
        <WorkflowSection />
        <CTASection />
      </main>
      <SiteFooter />
    </div>
  )
}

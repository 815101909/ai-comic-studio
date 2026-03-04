<template>
  <div class="min-h-screen">
    <main class="pt-16">
      <HeroSection />
      <ShowcaseSection />
      <FeaturesSection />
      <WorkflowSection />
      <CTASection />
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import SiteFooter from '@/components/SiteFooter.vue'
import HeroSection from '@/components/home/HeroSection.vue'
import FeaturesSection from '@/components/home/FeaturesSection.vue'
import WorkflowSection from '@/components/home/WorkflowSection.vue'
import ShowcaseSection from '@/components/home/ShowcaseSection.vue'
import CTASection from '@/components/home/CTASection.vue'
</script>

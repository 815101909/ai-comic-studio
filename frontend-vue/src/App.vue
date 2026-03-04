<template>
  <div class="min-h-screen bg-background font-sans antialiased">
    <SiteHeader />
    <transition name="page" mode="out-in">
      <router-view />
    </transition>
  </div>
</template>

<script setup>
import SiteHeader from '@/components/SiteHeader.vue'
</script>

<style>
.page-enter-active, .page-leave-active { transition: opacity .25s ease, transform .25s ease; }
.page-enter-from { opacity: 0; transform: translateY(8px) scale(0.98); }
.page-leave-to { opacity: 0; transform: translateY(-8px) scale(0.98); }
</style>

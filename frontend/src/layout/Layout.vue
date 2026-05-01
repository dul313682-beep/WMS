<template>
  <div class="layout-shell">
    <aside class="layout-sidebar">
      <AppSidebar />
    </aside>
    <section class="layout-main">
      <AppHeader />
      <main class="layout-content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<script setup>
import AppHeader from './components/AppHeader.vue'
import AppSidebar from './components/AppSidebar.vue'
</script>

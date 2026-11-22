<template>
  <div class="relative h-screen overflow-hidden bg-[#ece9e1]">
    <AmbientCanvas variant="studio" />
    <DeckPreviewCanvas />
    <GuestLoginNudge />

    <div class="relative flex h-full w-full gap-4 overflow-hidden px-3 py-3 md:px-4 md:py-4">
      <StudioSidebar v-if="showSidebar" />

      <div class="flex min-w-0 flex-1 gap-4 overflow-hidden">
        <ChatPanel class="min-w-0 flex-1" />
        <StudioInspector v-if="showInspector" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, watch } from 'vue';
import { storeToRefs } from 'pinia';

import AmbientCanvas from '@/components/shared/AmbientCanvas.vue';
import ChatPanel from '@/components/studio/ChatPanel.vue';
import DeckPreviewCanvas from '@/components/studio/DeckPreviewCanvas.vue';
import GuestLoginNudge from '@/components/studio/GuestLoginNudge.vue';
import StudioInspector from '@/components/studio/StudioInspector.vue';
import StudioSidebar from '@/components/studio/StudioSidebar.vue';
import { useSessionStore } from '@/stores/session';
import { useStudioStore } from '@/stores/studio';

const session = useSessionStore();
const studio = useStudioStore();
const { isAuthenticated } = storeToRefs(session);
const { hasDeckStructure } = storeToRefs(studio);

const showSidebar = computed(() => true);
const showInspector = computed(() => hasDeckStructure.value);

onMounted(async () => {
  await session.restoreSession();
  await studio.initializeWorkspace();
});

watch(isAuthenticated, (authenticated) => {
  if (authenticated) {
    studio.initializeWorkspace();
  }
});
</script>

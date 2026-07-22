<template>
  <nav class="paginacao" aria-label="Paginação">
    <button
      class="nav-btn"
      :disabled="disabled || page <= 1"
      @click="$emit('change', page - 1)"
    >
      Anterior
    </button>

    <div class="paginas">
      <template v-for="(item, index) in paginasVisiveis" :key="`${item}-${index}`">
        <span v-if="item === '…'" class="ellipsis">…</span>
        <button
          v-else
          class="pagina-btn"
          :class="{ ativa: item === page }"
          :disabled="disabled || item === page"
          :aria-label="`Página ${item}`"
          :aria-current="item === page ? 'page' : undefined"
          @click="$emit('change', item)"
        >
          <span class="roleta">
            <span class="roleta-inner" :key="`${item}-${animKey}`">{{ item }}</span>
          </span>
        </button>
      </template>
    </div>

    <button
      class="nav-btn"
      :disabled="disabled || page >= totalPages"
      @click="$emit('change', page + 1)"
    >
      Próximo
    </button>
  </nav>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  page: { type: Number, required: true },
  totalPages: { type: Number, default: 0 },
  disabled: { type: Boolean, default: false },
})

defineEmits(['change'])

const animKey = ref(0)

watch(
  () => props.page,
  () => {
    animKey.value++
  },
)

function buildPaginasVisiveis(page, totalPages, delta = 1) {
  if (totalPages <= 0) return [1]
  if (totalPages <= 7) {
    return Array.from({ length: totalPages }, (_, i) => i + 1)
  }

  const paginas = new Set([1, totalPages])
  for (let i = page - delta; i <= page + delta; i++) {
    if (i >= 1 && i <= totalPages) paginas.add(i)
  }

  const ordenadas = [...paginas].sort((a, b) => a - b)
  const resultado = []

  for (let i = 0; i < ordenadas.length; i++) {
    if (i > 0 && ordenadas[i] - ordenadas[i - 1] > 1) {
      resultado.push('…')
    }
    resultado.push(ordenadas[i])
  }

  return resultado
}

const paginasVisiveis = computed(() =>
  buildPaginasVisiveis(props.page, props.totalPages || 1),
)
</script>

<style scoped>
.paginacao {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin-top: 1rem;
}

.nav-btn {
  padding: 0.5rem 1rem;
  border: 1px solid var(--color-primary);
  background: #fff;
  color: var(--color-primary);
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background 0.15s, color 0.15s;
}

.nav-btn:not(:disabled):hover {
  background: var(--color-primary);
  color: #fff;
}

.nav-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.paginas {
  display: flex;
  align-items: center;
  gap: 0.375rem;
}

.pagina-btn {
  width: 2.5rem;
  height: 2.5rem;
  padding: 0;
  border: 1px solid var(--color-primary-border);
  background: #fff;
  color: var(--color-primary);
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: background 0.15s, color 0.15s, border-color 0.15s, transform 0.15s;
}

.pagina-btn:not(:disabled):hover {
  border-color: var(--color-primary);
  background: var(--color-primary-muted);
  transform: translateY(-1px);
}

.pagina-btn.ativa {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: #fff;
  cursor: default;
}

.pagina-btn:disabled:not(.ativa) {
  opacity: 0.4;
  cursor: not-allowed;
}

.ellipsis {
  width: 1.5rem;
  text-align: center;
  color: var(--color-text-muted);
  font-size: 0.875rem;
  user-select: none;
}

.roleta {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  overflow: hidden;
  perspective: 200px;
}

.roleta-inner {
  display: block;
  animation: roleta 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

.pagina-btn.ativa .roleta-inner {
  animation: roleta-ativa 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

@keyframes roleta {
  0% {
    transform: translateY(100%) rotateX(90deg);
    opacity: 0;
  }
  100% {
    transform: translateY(0) rotateX(0);
    opacity: 1;
  }
}

@keyframes roleta-ativa {
  0% {
    transform: translateY(-100%) rotateX(-90deg);
    opacity: 0;
  }
  100% {
    transform: translateY(0) rotateX(0);
    opacity: 1;
  }
}
</style>

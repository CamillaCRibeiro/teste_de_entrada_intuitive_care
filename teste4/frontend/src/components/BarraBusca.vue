<template>
  <div class="barra-busca">
    <label for="busca">Buscar por razão social ou CNPJ</label>
    <div class="input-wrap">
      <input
        id="busca"
        type="search"
        :value="modelValue"
        placeholder="Ex.: UNIMED ou 19541931..."
        @input="$emit('update:modelValue', $event.target.value)"
      />
      <span v-if="loading" class="spinner" aria-hidden="true" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  modelValue: { type: String, default: '' },
  loading: { type: Boolean, default: false },
})

defineEmits(['update:modelValue'])
</script>

<style scoped>
.barra-busca {
  margin-bottom: 1rem;
}

.barra-busca label {
  display: block;
  font-size: 0.875rem;
  margin-bottom: 0.25rem;
  color: var(--color-text-muted);
}

.input-wrap {
  position: relative;
  width: 100%;
  max-width: 400px;
}

.barra-busca input {
  width: 100%;
  padding: 0.5rem 2.25rem 0.5rem 0.75rem;
  border: 1px solid var(--color-primary-border);
  border-radius: 6px;
  font-size: 1rem;
}

.barra-busca input:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(183, 148, 246, 0.2);
}

.spinner {
  position: absolute;
  top: 50%;
  right: 0.75rem;
  width: 1rem;
  height: 1rem;
  margin-top: -0.5rem;
  border: 2px solid var(--color-primary-border);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>

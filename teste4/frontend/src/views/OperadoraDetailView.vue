<template>
  <div>
    <router-link to="/" class="back-link">← Voltar para listagem</router-link>

    <p v-if="loading" class="loading">Carregando operadora...</p>
    <p v-else-if="error" class="error-msg">
      {{ error }}
      <br />
      <router-link to="/" class="back-link">Voltar para listagem</router-link>
    </p>
    <template v-else-if="operadora">
      <h1>{{ operadora.razao_social }}</h1>

      <section class="section">
        <h2>Dados cadastrais</h2>
        <dl class="cadastro">
          <dt>CNPJ</dt>
          <dd>{{ operadora.cnpj }}</dd>
          <dt>Registro ANS</dt>
          <dd>{{ operadora.registro_ans }}</dd>
          <dt>Modalidade</dt>
          <dd>{{ operadora.modalidade || '—' }}</dd>
          <dt>UF</dt>
          <dd>{{ operadora.uf }}</dd>
          <dt>Data registro ANS</dt>
          <dd>{{ operadora.data_registro_ans || '—' }}</dd>
        </dl>
      </section>

      <section class="section">
        <h2>Histórico de despesas</h2>
        <p v-if="despesasLoading" class="loading">Carregando despesas...</p>
        <p v-else-if="despesasError" class="error-msg">{{ despesasError }}</p>
        <HistoricoDespesas v-else :despesas="despesas" />
      </section>
    </template>
  </div>
</template>

<script setup>
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import HistoricoDespesas from '../components/HistoricoDespesas.vue'
import { useOperadoras } from '../composables/useOperadoras.js'

const route = useRoute()
const {
  operadora,
  despesas,
  loading,
  error,
  despesasLoading,
  despesasError,
  fetchDetalhe,
  fetchDespesas,
} = useOperadoras()

function loadOperadora(cnpj) {
  fetchDetalhe(cnpj)
  fetchDespesas(cnpj)
}

watch(
  () => route.params.cnpj,
  (cnpj) => {
    if (cnpj) loadOperadora(cnpj)
  },
  { immediate: true },
)
</script>

<style scoped>
.cadastro {
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 0.5rem 1rem;
}

dt {
  font-weight: 600;
  color: var(--color-primary-dark);
  font-size: 0.875rem;
}

dd {
  margin: 0;
}
</style>

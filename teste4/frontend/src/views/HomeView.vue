<template>
  <div>
    <h1>Operadoras de Saúde</h1>

    <section class="section">
      <h2>Distribuição de despesas por UF</h2>
      <p v-if="statsLoading" class="loading">Carregando estatísticas...</p>
      <p v-else-if="statsError" class="error-msg">{{ statsError }}</p>
      <GraficoDespesasUf
        v-else-if="estatisticas?.distribuicao_por_uf?.length"
        :distribuicao="estatisticas.distribuicao_por_uf"
      />
      <p v-else class="info-msg">Nenhum dado de distribuição por UF disponível.</p>
    </section>

    <section class="section listagem-section">
      <h2>Listagem de operadoras</h2>
      <BarraBusca :model-value="busca" :loading="loading" @update:model-value="setBusca" />

      <p v-if="loading && !data.length" class="loading">Carregando operadoras...</p>
      <p v-else-if="error && !data.length" class="error-msg">{{ error }}</p>
      <template v-else>
        <p v-if="error" class="error-msg">{{ error }}</p>
        <p v-if="!loading && !data.length" class="info-msg">
          {{
            busca
              ? `Nenhuma operadora encontrada para "${busca}".`
              : 'Nenhuma operadora cadastrada.'
          }}
        </p>
        <div v-if="data.length" class="listagem-resultados" :class="{ 'is-loading': loading }">
          <TabelaOperadoras :operadoras="data" />
          <Paginacao
            :page="page"
            :total-pages="total_pages"
            :disabled="loading"
            @change="setPage"
          />
        </div>
      </template>
    </section>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import BarraBusca from '../components/BarraBusca.vue'
import TabelaOperadoras from '../components/TabelaOperadoras.vue'
import Paginacao from '../components/Paginacao.vue'
import GraficoDespesasUf from '../components/GraficoDespesasUf.vue'
import { useOperadoras } from '../composables/useOperadoras.js'
import { useEstatisticas } from '../composables/useEstatisticas.js'

const {
  data,
  page,
  total_pages,
  busca,
  loading,
  error,
  fetchListagem,
  setPage,
  setBusca,
} = useOperadoras()

const {
  estatisticas,
  loading: statsLoading,
  error: statsError,
  fetchEstatisticas,
} = useEstatisticas()

onMounted(() => {
  fetchListagem()
  fetchEstatisticas()
})
</script>

<style scoped>
.listagem-resultados {
  transition: opacity 0.15s ease;
}

.listagem-resultados.is-loading {
  opacity: 0.55;
  pointer-events: none;
}
</style>

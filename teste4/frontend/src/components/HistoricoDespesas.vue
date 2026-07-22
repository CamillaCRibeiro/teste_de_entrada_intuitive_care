<template>
  <div class="table-wrap">
    <table v-if="despesas.length">
      <thead>
        <tr>
          <th>Ano</th>
          <th>Trimestre</th>
          <th>Valor (R$)</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(d, i) in despesas" :key="i">
          <td>{{ d.ano }}</td>
          <td>T{{ d.trimestre }}</td>
          <td>{{ formatCurrency(d.valor_despesas) }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else class="empty">Nenhuma despesa registrada para esta operadora.</p>
  </div>
</template>

<script setup>
defineProps({
  despesas: { type: Array, default: () => [] },
})

function formatCurrency(value) {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(value)
}
</script>

<style scoped>
.table-wrap {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 0.75rem;
  text-align: left;
  border-bottom: 1px solid var(--color-primary-border);
}

th {
  background: var(--color-primary-muted);
  font-weight: 600;
  font-size: 0.875rem;
  color: var(--color-primary-dark);
}

.empty {
  color: var(--color-text-muted);
  padding: 1rem 0;
}
</style>

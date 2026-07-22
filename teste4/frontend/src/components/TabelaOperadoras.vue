<template>
  <div class="table-wrap">
    <table>
      <thead>
        <tr>
          <th>CNPJ</th>
          <th>Razão Social</th>
          <th>UF</th>
          <th>Modalidade</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="op in operadoras" :key="op.cnpj">
          <td>
            <router-link :to="`/operadoras/${op.cnpj}`">{{ op.cnpj }}</router-link>
          </td>
          <td>
            <router-link :to="`/operadoras/${op.cnpj}`">{{ op.razao_social }}</router-link>
          </td>
          <td>{{ op.uf }}</td>
          <td>{{ op.modalidade || '—' }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
defineProps({
  operadoras: { type: Array, default: () => [] },
})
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

a {
  color: var(--color-primary);
  text-decoration: none;
}

a:hover {
  text-decoration: underline;
}
</style>

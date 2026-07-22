<template>
  <div class="grafico-container">
    <Bar v-if="chartData" :data="chartData" :options="chartOptions" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Bar } from 'vue-chartjs'
import {
  Chart as ChartJS,
  Title,
  Tooltip,
  Legend,
  BarElement,
  CategoryScale,
  LinearScale,
} from 'chart.js'

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale)

const props = defineProps({
  distribuicao: { type: Array, default: () => [] },
})

function formatCurrency(value) {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
    notation: 'compact',
    maximumFractionDigits: 1,
  }).format(value)
}

const chartData = computed(() => {
  if (!props.distribuicao.length) return null
  return {
    labels: props.distribuicao.map((d) => d.uf),
    datasets: [
      {
        label: 'Total de despesas (R$)',
        data: props.distribuicao.map((d) => d.total),
        backgroundColor: '#b794f6',
      },
    ],
  }
})

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { display: false },
    tooltip: {
      callbacks: {
        label: (ctx) => formatCurrency(ctx.raw),
      },
    },
  },
  scales: {
    y: {
      ticks: {
        callback: (value) => formatCurrency(value),
      },
    },
  },
}
</script>

<style scoped>
.grafico-container {
  height: 360px;
}
</style>

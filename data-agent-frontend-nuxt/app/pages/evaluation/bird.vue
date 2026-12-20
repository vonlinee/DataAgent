<template>
  <v-container class="pa-8" fluid>
    <h1 class="text-h4 mb-6">BIRD 自动评测</h1>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>
    <v-card class="pa-4 mb-6" variant="outlined">
      <div class="d-flex ga-3 align-center">
        <v-text-field v-model="job.name" label="任务名称" density="compact" hide-details />
        <v-text-field v-model.number="job.datasetId" label="数据集 ID" type="number" density="compact" hide-details />
        <v-text-field v-model.number="job.agentId" label="Agent ID" type="number" density="compact" hide-details />
        <v-btn color="primary" @click="createJob">创建任务</v-btn>
      </div>
    </v-card>
    <v-card variant="outlined">
      <v-card-title>评测任务</v-card-title>
      <v-data-table :items="jobs" :headers="headers" item-key="id">
        <template #item.actions="{ item }"><v-btn size="small" @click="start(item.id)">开始</v-btn></template>
      </v-data-table>
    </v-card>
  </v-container>
</template>
<script setup lang="ts">
import axios from 'axios'
const jobs = ref<any[]>([])
const job = reactive({ name: 'BIRD 评测', datasetId: null as number | null, agentId: null as number | null })
const error = ref('')
const headers = [{ title: 'ID', key: 'id' }, { title: '名称', key: 'name' }, { title: '状态', key: 'status' }, { title: '操作', key: 'actions', sortable: false }]
async function load() { jobs.value = (await axios.get('/api/evaluations/bird/jobs')).data }
async function createJob() { try { await axios.post('/api/evaluations/bird/jobs', job); await load() } catch (e: any) { error.value = e.message } }
async function start(id: number) { try { await axios.post(`/api/evaluations/bird/jobs/${id}/start`); await load() } catch (e: any) { error.value = e.message } }
onMounted(load)
</script>

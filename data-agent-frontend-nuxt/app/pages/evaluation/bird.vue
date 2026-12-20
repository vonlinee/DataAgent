<template>
  <v-container class="pa-8" fluid>
    <h1 class="text-h4 mb-6">BIRD 自动评测</h1>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>
    <v-card class="pa-4 mb-6" variant="outlined">
      <div class="d-flex ga-3 align-center">
        <v-text-field v-model="job.name" label="任务名称" density="compact" hide-details />
        <v-select v-model="job.datasetId" :items="datasets" item-title="name" item-value="id" label="评测集" density="compact" hide-details />
        <v-select v-model="job.agentId" :items="agents" item-title="name" item-value="id" label="Agent" density="compact" hide-details />
        <v-text-field v-model.number="job.concurrency" label="并发" type="number" density="compact" hide-details />
        <v-text-field v-model.number="job.timeoutSeconds" label="超时秒数" type="number" density="compact" hide-details />
        <v-btn color="primary" @click="createJob">创建任务</v-btn>
      </div>
    </v-card>
    <v-card variant="outlined">
      <v-card-title>评测任务</v-card-title>
      <v-data-table :items="jobs" :headers="headers" item-key="id">
        <template #item.actions="{ item }"><v-btn size="small" @click="start(item.id)">开始</v-btn><v-btn size="small" class="ml-2" @click="showRuns(item.id)">运行记录</v-btn></template>
      </v-data-table>
    </v-card>
    <v-card v-if="runs.length" class="mt-6" variant="outlined"><v-card-title>运行记录</v-card-title><v-data-table :items="runs" :headers="runHeaders"><template #item.actions="{item}"><v-btn size="small" @click="showCases(item.id)">样本结果</v-btn></template></v-data-table></v-card>
    <v-card v-if="caseRuns.length" class="mt-6" variant="outlined"><v-card-title>样本结果</v-card-title><v-data-table :items="caseRuns" :headers="caseHeaders" /></v-card>
  </v-container>
</template>
<script setup lang="ts">
import axios from 'axios'
const jobs = ref<any[]>([]), datasets=ref<any[]>([]), agents=ref<any[]>([]), runs=ref<any[]>([]), caseRuns=ref<any[]>([])
const job = reactive({ name: 'BIRD 评测', datasetId: null as number | null, agentId: null as number | null, concurrency:1, timeoutSeconds:180 })
const error = ref('')
const headers = [{ title: 'ID', key: 'id' }, { title: '名称', key: 'name' }, { title: '状态', key: 'status' }, { title: '操作', key: 'actions', sortable: false }]
const runHeaders=[{title:'Run ID',key:'id'},{title:'状态',key:'status'},{title:'样本',key:'totalCount'},{title:'已执行',key:'successCount'},{title:'通过',key:'passedCount'},{title:'失败',key:'failedCount'},{title:'操作',key:'actions'}]
const caseHeaders=[{title:'Case ID',key:'caseId'},{title:'状态',key:'status'},{title:'SQL',key:'predictedSql'},{title:'评分',key:'score'},{title:'错误',key:'errorType'},{title:'耗时(ms)',key:'latencyMs'}]
async function load() { const [j,d,a]=await Promise.all([axios.get('/api/evaluations/bird/jobs'),axios.get('/api/evaluations/bird/datasets'),axios.get('/api/agent/list')]);jobs.value=j.data;datasets.value=d.data;agents.value=a.data }
async function createJob() { try { await axios.post('/api/evaluations/bird/jobs', job); await load() } catch (e: any) { error.value = e.message } }
async function start(id: number) { try { await axios.post(`/api/evaluations/bird/jobs/${id}/start`); await load() } catch (e: any) { error.value = e.message } }
async function showRuns(id:number){runs.value=(await axios.get(`/api/evaluations/bird/jobs/${id}/runs`)).data}
async function showCases(id:number){caseRuns.value=(await axios.get(`/api/evaluations/bird/runs/${id}/cases`)).data}
onMounted(load)
</script>

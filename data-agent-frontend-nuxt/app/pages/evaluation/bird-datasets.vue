<template>
  <v-container class="pa-8" fluid>
    <div class="d-flex align-center justify-space-between mb-6"><h1 class="text-h4">BIRD 评测数据集</h1><v-btn color="primary" @click="dialog=true">导入 JSONL</v-btn></div>
    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>
    <v-data-table :items="datasets" :headers="headers" item-key="id">
      <template #item.actions="{ item }"><v-btn size="small" @click="showCases(item.id)">查看样本</v-btn></template>
    </v-data-table>
    <v-dialog v-model="dialog" max-width="520"><v-card class="pa-5"><v-card-title>导入 BIRD JSONL</v-card-title><v-text-field v-model="form.name" label="数据集名称"/><v-text-field v-model="form.version" label="版本"/><v-text-field v-model="form.split" label="Split"/><v-file-input v-model="form.file" label="JSONL 文件" accept=".jsonl,.json"/><v-card-actions><v-spacer/><v-btn @click="dialog=false">取消</v-btn><v-btn color="primary" @click="upload">导入</v-btn></v-card-actions></v-card></v-dialog>
    <v-dialog v-model="casesDialog" max-width="1100"><v-card class="pa-5"><v-card-title>评测样本</v-card-title><v-data-table :items="cases" :headers="caseHeaders"/></v-card></v-dialog>
  </v-container>
</template>
<script setup lang="ts">
import axios from 'axios'
const datasets=ref<any[]>([]), cases=ref<any[]>([]), dialog=ref(false), casesDialog=ref(false), error=ref('')
const form=reactive<any>({name:'BIRD',version:'dev',split:'dev',file:null})
const headers=[{title:'ID',key:'id'},{title:'名称',key:'name'},{title:'版本',key:'version'},{title:'Split',key:'split'},{title:'样本数',key:'caseCount'},{title:'操作',key:'actions'}]
const caseHeaders=[{title:'db_id',key:'dbId'},{title:'问题',key:'question'},{title:'难度',key:'difficulty'},{title:'参考 SQL',key:'goldSql'}]
async function load(){datasets.value=(await axios.get('/api/evaluations/bird/datasets')).data}
async function upload(){try{const data=new FormData();data.append('name',form.name);data.append('version',form.version);data.append('split',form.split);data.append('file',form.file?.[0]||form.file);await axios.post('/api/evaluations/bird/datasets/import',data);dialog.value=false;await load()}catch(e:any){error.value=e.message}}
async function showCases(id:number){cases.value=(await axios.get(`/api/evaluations/bird/datasets/${id}/cases`)).data;casesDialog.value=true}
onMounted(load)
</script>

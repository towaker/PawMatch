<template>
  <div class="page-content">
<div>
        <div class="toolbar">
          <h2>领养审核</h2>
          <el-radio-group v-model="statusFilter" @change="loadList">
            <el-radio-button :value="null">全部</el-radio-button>
            <el-radio-button :value="0">待审核</el-radio-button>
            <el-radio-button :value="1">已通过</el-radio-button>
            <el-radio-button :value="2">已拒绝</el-radio-button>
            <el-radio-button :value="3">已完成</el-radio-button>
          </el-radio-group>
        </div>

        <el-table :data="list" v-loading="loading" style="margin-top:16px">
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="petName" label="宠物" width="120" />
          <el-table-column prop="petType" label="类型" width="80" />
          <el-table-column prop="userName" label="申请人" width="100" />
          <el-table-column prop="reason" label="领养理由" min-width="150" show-overflow-tooltip />
          <el-table-column prop="experience" label="饲养经验" min-width="150" show-overflow-tooltip />
          <el-table-column prop="housingCondition" label="住房条件" width="100" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="applyTime" label="申请时间" width="160" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" type="success" size="small" @click="audit(row.id, 1)">通过</el-button>
              <el-button v-if="row.status === 0" type="danger" size="small" @click="audit(row.id, 2)">拒绝</el-button>
              <el-button v-if="row.status === 1" type="primary" size="small" @click="complete(row.id)">完成领养</el-button>
              <span v-if="row.status === 2 && row.rejectReason" style="color:#999;font-size:12px">原因: {{ row.rejectReason }}</span>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-if="total > 0"
          style="margin-top:16px;justify-content:flex-end"
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="pageNum"
          @current-change="loadList"
        />
      </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adoptionAPI } from '../api'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const statusFilter = ref(null)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(() => loadList())

async function loadList() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (statusFilter.value !== null) params.status = statusFilter.value
    const res = await adoptionAPI.list(params)
    list.value = res?.data?.records || []
    total.value = res?.data?.total || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

async function audit(id, status) {
  const action = status === 1 ? '通过' : '拒绝'
  try {
    if (status === 2) {
      const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝申请', { confirmButtonText: '确认', cancelButtonText: '取消' })
      await adoptionAPI.audit(id, { status, rejectReason: value })
    } else {
      await adoptionAPI.audit(id, { status })
    }
    ElMessage.success(`申请已${action}`)
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

async function complete(id) {
  try {
    await ElMessageBox.confirm('确认标记该领养已完成？', '确认', { confirmButtonText: '确认', cancelButtonText: '取消' })
    await adoptionAPI.complete(id)
    ElMessage.success('领养已完成')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

function statusType(status) {
  return { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }[status]
}

function statusText(status) {
  return { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已完成' }[status]
}

function logout() { sessionStorage.clear(); router.push('/login') }
</script>

<style scoped>
.page-content { padding-top: 60px; }
.toolbar { display:flex; align-items:center; justify-content:space-between; }
.toolbar h2 { margin:0; }
</style>
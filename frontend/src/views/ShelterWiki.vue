<template>
  <div class="page-content">
    <div class="container">
      <div class="topbar">
        <h2>百科审核</h2>
      </div>
      <el-table :data="entries" border stripe style="width:100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column label="摘要" min-width="200">
          <template #default="{ row }">{{ row.summary?.slice(0, 80) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="audit(row.id, true)">通过</el-button>
            <el-button size="small" type="danger" @click="audit(row.id, false)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadEntries"
        style="margin-top:20px; justify-content:center"
      />
      <p v-if="!entries.length" style="text-align:center; color:#999; margin-top:40px">暂无待审核词条</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { wikiAPI } from '../api'

const entries = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(loadEntries)

async function loadEntries() {
  try {
    const res = await wikiAPI.reviewList({ pageNum: pageNum.value, pageSize: pageSize.value })
    const data = res?.data
    entries.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {}
}

function audit(id, approved) {
  const action = approved ? '通过' : '拒绝'
  ElMessageBox.confirm(`确定${action}该词条？`, '确认', { type: 'warning' })
    .then(async () => {
      try {
        await wikiAPI.reviewEntry(id, approved)
        ElMessage.success(`已${action}`)
        loadEntries()
      } catch (e) {
        ElMessage.error(e.message)
      }
    })
    .catch(() => {})
}
</script>

<style scoped>
.page-content { padding-top: 60px; }
.topbar { margin-bottom: 20px; }
</style>
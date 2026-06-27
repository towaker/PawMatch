<template>
  <div class="page-content">
    <div class="container">
      <div class="edit-wrap">
        <el-page-header @back="goBack" :content="isEdit ? '编辑词条' : '创建词条'" style="margin-bottom:20px" />
        <el-form :model="form" label-position="top" size="large">
          <el-form-item label="标题" required>
            <el-input v-model="form.title" placeholder="词条标题" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="分类">
            <el-cascader
              v-model="form.categoryId"
              :options="cascaderOptions"
              :props="{ children: 'children', label: 'name', value: 'id', checkStrictly: true }"
              placeholder="选择分类"
              clearable
              style="width:100%"
            />
          </el-form-item>
          <el-form-item label="摘要">
            <el-input v-model="form.summary" placeholder="简要描述（选填）" maxlength="500" show-word-limit type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="内容" required>
            <el-input v-model="form.content" placeholder="词条详细内容" type="textarea" :rows="12" />
          </el-form-item>
          <el-form-item v-if="isEdit" label="编辑说明">
            <el-input v-model="form.editSummary" placeholder="本次修改说明（选填）" maxlength="200" />
          </el-form-item>
          <el-form-item>
            <el-button @click="goBack">取消</el-button>
            <el-button type="primary" @click="submit" :loading="submitting">
              {{ isEdit ? '保存修改' : '提交词条' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { wikiAPI } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id && route.path.includes('/edit'))
const submitting = ref(false)

const form = ref({
  title: '',
  summary: '',
  content: '',
  categoryId: null,
  editSummary: ''
})
const cascaderOptions = ref([])

onMounted(async () => {
  try {
    const res = await wikiAPI.categories()
    cascaderOptions.value = res?.data || []
  } catch (e) {}

  if (isEdit.value) {
    try {
      const res = await wikiAPI.entryDetail(route.params.id)
      const entry = res?.data
      if (entry) {
        form.value.title = entry.title
        form.value.summary = entry.summary
        form.value.content = entry.content
        form.value.categoryId = entry.categoryId
      }
    } catch (e) {
      ElMessage.error('词条不存在')
      router.push('/wiki')
    }
  }
})

function goBack() {
  if (isEdit.value) {
    router.push('/wiki/' + route.params.id)
  } else {
    router.push('/wiki')
  }
}

async function submit() {
  if (!form.value.title || !form.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  // 从cascader提取最终分类ID
  let catId = null
  if (form.value.categoryId) {
    if (Array.isArray(form.value.categoryId)) {
      catId = form.value.categoryId[form.value.categoryId.length - 1]
    } else {
      catId = form.value.categoryId
    }
  }

  submitting.value = true
  try {
    const data = {
      title: form.value.title,
      summary: form.value.summary,
      content: form.value.content,
      categoryId: catId
    }
    if (isEdit.value) {
      data.editSummary = form.value.editSummary
      await wikiAPI.editEntry(route.params.id, data)
      ElMessage.success('编辑已提交')
      router.push('/wiki/' + route.params.id)
    } else {
      await wikiAPI.createEntry(data)
      ElMessage.success('词条已提交')
      router.push('/wiki')
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page-content { padding-top: 60px; min-height: 100vh; background: #f7f4f0; }
.container { max-width: 800px; margin: 0 auto; padding: 20px; }
.edit-wrap { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 8px rgba(0,0,0,.04); }
</style>
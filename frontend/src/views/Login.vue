<template>
  <div class="login-page">
    <!-- 背景图层 -->
    <div class="bg-layer"></div>
    <div class="bg-overlay"></div>

    <!-- 浮动装饰元素 -->
    <div class="floating-paws">
      <span class="paw paw-1">&#x1f43e;</span>
      <span class="paw paw-2">&#x1f43e;</span>
      <span class="paw paw-3">&#x1f43e;</span>
      <span class="paw paw-4">&#x1f436;</span>
      <span class="paw paw-5">&#x1f431;</span>
      <span class="paw paw-6">&#x1f43e;</span>
    </div>

    <!-- 左侧品牌区 -->
    <div class="brand-panel">
      <div class="brand-content">
        <div class="brand-icon">&#x1f43e;</div>
        <h1 class="brand-title">PawMatch</h1>
        <p class="brand-subtitle">让每一个生命都能找到温暖的家</p>
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-icon">&#x2764;</span>
            <span>爱心领养</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">&#x1f3e0;</span>
            <span>温暖的家</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">&#x1f91d;</span>
            <span>精准匹配</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录区 -->
    <div class="form-panel">
      <div class="form-card">
        <div class="card-header">
          <h2>欢迎回来</h2>
          <p>登录你的 PawMatch 账号</p>
        </div>

        <el-radio-group v-model="userType" class="type-switch">
          <el-radio-button :value="0">普通用户</el-radio-button>
          <el-radio-button :value="1">救助站</el-radio-button>
        </el-radio-group>

        <el-form :model="form" :rules="rules" ref="formRef" label-width="0" class="login-form">
          <el-form-item prop="account">
            <el-input v-model="form.account" placeholder="账号" prefix-icon="User" size="large" class="custom-input" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password size="large" class="custom-input" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="login" :loading="loading" class="login-btn">登 录</el-button>
          </el-form-item>
        </el-form>

        <div class="links">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authAPI } from '../api'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const userType = ref(0)
const form = reactive({ account: '', password: '' })
const rules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  if (route.query.account) {
    form.account = route.query.account
    userType.value = Number(route.query.userType) || 0
  }
})

async function login() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await authAPI.login({ ...form, userType: userType.value })
    sessionStorage.setItem('token', res.data.token)
    sessionStorage.setItem('userInfo', JSON.stringify(res.data))
    ElMessage.success('登录成功')
    router.push('/home')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ===== 整体布局 ===== */
.login-page {
  display: flex;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ===== 背景图层 ===== */
.bg-layer {
  position: absolute;
  inset: 0;
  background:
    url('https://images.unsplash.com/photo-1450778869180-41d0601e046e?w=1920&q=80') center/cover no-repeat,
    linear-gradient(135deg, #f5a623 0%, #e67e22 40%, #d35400 100%);
  background-blend-mode: overlay;
  filter: brightness(0.45) saturate(0.9);
  z-index: 0;
}

.bg-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(245,166,35,0.35) 0%, rgba(211,84,0,0.45) 100%);
  z-index: 1;
}

/* ===== 浮动装饰 ===== */
.floating-paws {
  position: absolute;
  inset: 0;
  z-index: 2;
  pointer-events: none;
  overflow: hidden;
}

.paw {
  position: absolute;
  font-size: 32px;
  opacity: 0.12;
  animation: floatPaw 8s ease-in-out infinite;
}

.paw-1 { top: 10%; left: 5%; animation-delay: 0s; font-size: 28px; }
.paw-2 { top: 75%; left: 12%; animation-delay: 1.5s; font-size: 36px; }
.paw-3 { top: 20%; left: 55%; animation-delay: 3s; font-size: 24px; }
.paw-4 { top: 85%; left: 48%; animation-delay: 4.5s; font-size: 30px; }
.paw-5 { top: 15%; left: 72%; animation-delay: 6s; font-size: 26px; }
.paw-6 { top: 70%; left: 78%; animation-delay: 2s; font-size: 34px; }

@keyframes floatPaw {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(10deg); }
}

/* ===== 左侧品牌区 ===== */
.brand-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3;
  padding: 60px;
}

.brand-content {
  text-align: center;
  color: #fff;
  max-width: 420px;
}

.brand-icon {
  font-size: 72px;
  margin-bottom: 16px;
  filter: drop-shadow(0 4px 12px rgba(0,0,0,0.3));
}

.brand-title {
  font-size: 48px;
  font-weight: 800;
  letter-spacing: 2px;
  margin: 0 0 12px 0;
  text-shadow: 0 2px 10px rgba(0,0,0,0.3);
}

.brand-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin: 0 0 32px 0;
  font-weight: 300;
  letter-spacing: 2px;
}

.brand-features {
  display: flex;
  justify-content: center;
  gap: 28px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  opacity: 0.85;
}

.feature-icon {
  font-size: 24px;
}

/* ===== 右侧表单区 ===== */
.form-panel {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3;
  padding: 40px;
}

.form-card {
  width: 100%;
  max-width: 400px;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 48px 40px 40px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.25), 0 0 0 1px rgba(255,255,255,0.1);
  animation: slideIn 0.6s ease-out;
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(30px); }
  to { opacity: 1; transform: translateX(0); }
}

.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.card-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 8px 0;
}

.card-header p {
  font-size: 14px;
  color: #95a5a6;
  margin: 0;
}

.type-switch {
  display: flex;
  justify-content: center;
  margin-bottom: 28px;
}

.type-switch :deep(.el-radio-button__inner) {
  padding: 10px 32px;
  border-radius: 8px;
  font-weight: 500;
}

.login-form {
  margin-top: 0;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  background: #f8f9fa;
  box-shadow: none;
  transition: all 0.3s;
  padding: 2px 12px;
}

.custom-input :deep(.el-input__wrapper:hover) {
  background: #f0f1f3;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(230,126,34,0.2);
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #f5a623, #e67e22);
  border: none;
  transition: all 0.3s;
  margin-top: 8px;
}

.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(230,126,34,0.35);
  background: linear-gradient(135deg, #f7b733, #e67e22);
}

.links {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #95a5a6;
}

.links a {
  color: #e67e22;
  font-weight: 600;
  text-decoration: none;
  transition: color 0.3s;
}

.links a:hover {
  color: #d35400;
}

/* ===== 响应式 ===== */
@media (max-width: 900px) {
  .brand-panel { display: none; }
  .form-panel { width: 100%; padding: 20px; }
  .form-card { max-width: 380px; padding: 36px 28px 30px; }
}

@media (max-width: 480px) {
  .form-card {
    padding: 28px 20px 24px;
    border-radius: 16px;
    margin: 0 12px;
  }
  .card-header h2 { font-size: 24px; }
  .login-btn { height: 44px; letter-spacing: 2px; }
  .type-switch :deep(.el-radio-button__inner) {
    padding: 8px 20px;
  }
}
</style>
（内容由AI生成，仅供参考）

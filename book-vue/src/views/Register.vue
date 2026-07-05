<template>
  <div>
    <div class="login-container">
      <div class="login-box">
        <div class="login-header">
          <div class="logo-wrapper">
            <div class="logo-icon">📖</div>
          </div>
          <h2 class="login-title">读者注册</h2>
          <p class="login-subtitle">Create Your Account</p>
        </div>
        <el-form :model="data.form" ref="formRef" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <el-input
                prefix-icon="User"
                v-model="data.form.username"
                placeholder="请输入账号"
                size="large"
                class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                prefix-icon="Lock"
                show-password
                v-model="data.form.password"
                placeholder="请输入密码"
                size="large"
                class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input
                prefix-icon="Iphone"
                v-model="data.form.phone"
                placeholder="请输入手机号"
                size="large"
                class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="email">
            <el-input
                prefix-icon="Mail"
                v-model="data.form.email"
                placeholder="请输入邮箱（选填）"
                size="large"
                class="custom-input"
            />
          </el-form-item>
          <el-button type="primary" size="large" style="width: 100%;" @click="register" class="register-btn">
            <span>注 册</span>
          </el-button>
        </el-form>
        <div class="login-link">已有账号? 请 <a href="/login">登录</a></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router";

const data=reactive({
  form: {}
})

const rules = reactive({
  username: [{required: true, message: '请输入账号', trigger: 'blur'}],
  password: [
    {
      required: true,
      pattern: /^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z_]{5,15}$/,
      message: '请输入6-16位数字/字母组合密码',
      trigger: 'blur'
    }
  ],
  phone: [{
    required: true,
    pattern: /^1(3\d|4[5-9]|5[0-35-9]|6[2567]|7[0-8]|8\d|9[0-35-9])\d{8}$/,
    message: '手机号格式不正确',
    trigger: 'blur'
  }],
  email: [{
    pattern: /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/,
    message: '邮箱格式不正确',
    trigger: 'blur'
  }]
})

const formRef = ref()

const register = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const submitData = {
        ...data.form,
        status: 1
      }
       request.post('/user/register', submitData).then(res => {
        console.log(JSON.stringify(res));
        if (res.code === '200') {
          ElMessage.success('恭喜,注册成功!');
          router.push('/login')
        } else {
          ElMessage.error(res.msg);
        }
      })
    }
  })
}

</script>

<style scoped>
.login-container {
  min-height: 100vh;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url("@/assets/imgs/yls.jpg") center/cover;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, transparent 0%, transparent 40%, rgba(255, 255, 255, 0.3) 60%, rgba(255, 255, 255, 0.8) 80%, #ffffff 100%);
  z-index: 0;
}

.login-box {
  width: 420px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  border-radius: 20px;
  padding: 50px 40px;
  position: relative;
  z-index: 1;
  animation: slideUp 0.5s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-wrapper {
  margin-bottom: 20px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto;
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  box-shadow: 0 10px 30px rgba(76, 175, 80, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.login-title {
  font-weight: 600;
  font-size: 26px;
  color: #2d3748;
  margin: 20px 0 8px 0;
  letter-spacing: 1px;
}

.login-subtitle {
  font-size: 14px;
  color: #718096;
  margin: 0;
  font-weight: 300;
  letter-spacing: 2px;
}

.login-form {
  margin-top: 30px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 12px 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.custom-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.15);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.25);
}

.register-btn {
  margin-top: 20px;
  border-radius: 12px;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  border: none;
  box-shadow: 0 8px 20px rgba(76, 175, 80, 0.4);
  transition: all 0.3s;
  letter-spacing: 2px;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(76, 175, 80, 0.5);
}

.register-btn:active {
  transform: translateY(0);
}

.login-link {
  margin-top: 25px;
  text-align: center;
  color: #718096;
  font-size: 14px;
}

.login-link a {
  color: #4CAF50;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
  margin-left: 5px;
}

.login-link a:hover {
  color: #8BC34A;
  text-decoration: underline;
}
</style>
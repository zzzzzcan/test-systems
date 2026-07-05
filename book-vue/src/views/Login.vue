<template>
  <div>
    <div class="login-container">
      <div class="login-box">
        <div class="login-header">
          <div class="logo-wrapper">
            <div class="logo-icon">📚</div>
          </div>
          <h2 class="login-title">图书管理系统</h2>
          <p class="login-subtitle">Welcome Back</p>
        </div>
        <el-form :model="data.form" ref="formRef" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <el-input
                prefix-icon="User"
                type="text"
                v-model="data.form.username"
                placeholder="请输入登录账号"
                size="large"
                class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                prefix-icon="Lock"
                show-password
                v-model="data.form.password"
                placeholder="请输入登录密码"
                size="large"
                class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="usercode">
            <div class="verify-code-wrapper">
              <el-input
                  prefix-icon="Key"
                  v-model="data.form.usercode"
                  type="text"
                  placeholder="输入验证码"
                  size="large"
                  class="custom-input verify-input"
              />
              <img :src="data.url" alt="" class="verify-image" @click="changeVerify"/>
            </div>
          </el-form-item>

          <el-form-item prop="role">
            <el-select size="large" style="width: 100%" v-model="data.form.role" class="custom-select">
              <el-option value="admin" label="管理员"></el-option>
              <el-option value="reader" label="读者"></el-option>
            </el-select>
          </el-form-item>

          <el-button type="primary" size="large" style="width: 100%;" @click="login" class="login-btn">
            <span>登 录</span>
          </el-button>
        </el-form>
        <div class="register-link">还没有账号? 请 <a href="/register">读者注册</a></div>
      </div>
    </div>
  </div>
</template>
<script setup>

import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router";

const data = reactive({
  form: {role: 'admin'},
  url: '/api/createVerify'
})

const rules = reactive({
  username: [
    {required: true, message: '请输入登录账号', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'}
  ],
  usercode: [
    {required: true, message: '请输入验证码', trigger: 'blur'}
  ]
})

const formRef = ref();

const changeVerify = () => {
  data.url = '/api/createVerify?' + Math.random()
}

const login = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      request.post('/checkVerify?verify=' + data.form.usercode).then(result => {
        if (result) {
          const loginData = {
            username: data.form.username,
            password: data.form.password
          }
          const url = data.form.role === 'admin' ? '/admin/login' : '/user/login'
          request.post(url, loginData).then(res => {
            console.log(JSON.stringify(res));
            if (res.code === '200') {
              const userData = {
                ...res.data,
                role: data.form.role
              }
              localStorage.setItem('login-user', JSON.stringify(userData));
              ElMessage.success('登录成功!');
              router.push('/home');
            } else {
              ElMessage.error(res.msg);
            }
          })
        } else {
          ElMessage.error('验证码有误!');
        }
      });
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

.verify-code-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.verify-input {
  flex: 1;
}

.verify-image {
  height: 48px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.verify-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.custom-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 12px 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.login-btn {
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

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(76, 175, 80, 0.5);
}

.login-btn:active {
  transform: translateY(0);
}

.register-link {
  margin-top: 25px;
  text-align: center;
  color: #718096;
  font-size: 14px;
}

.register-link a {
  color: #4CAF50;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
  margin-left: 5px;
}

.register-link a:hover {
  color: #8BC34A;
  text-decoration: underline;
}
</style>
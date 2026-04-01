<template>
  <div class="page">
    <div class="card" style="max-width:520px;margin:40px auto;">
      <h2>{{ isLogin ? '登录' : '注册' }}</h2>
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="邮箱" v-if="!isLogin"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
      </el-form>
      <el-space>
        <el-button type="primary" @click="submit">{{ isLogin ? '登录' : '注册' }}</el-button>
        <el-button @click="isLogin = !isLogin">切换到{{ isLogin ? '注册' : '登录' }}</el-button>
      </el-space>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { api } from '../../api';
import { useAuthStore } from '../../stores/auth';
import { useRouter } from 'vue-router';

const isLogin = ref(true);
const form = reactive({ username: '', email: '', password: '' });
const auth = useAuthStore();
const router = useRouter();

const submit = async () => {
  const req = isLogin.value ? api.login({ username: form.username, password: form.password }) : api.register(form);
  const resp = await req;
  auth.setToken(resp.data.data.accessToken);
  await router.push('/upload');
};
</script>

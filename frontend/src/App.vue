<script setup>
// Vue 的核心思想：数据(ref) 变 → 页面自动变。你只管改数据，不直接操作 DOM。
import { ref, onMounted } from 'vue'
import { api, getToken, setToken } from './api.js'

const user = ref(null)
const products = ref([])
const orders = ref([])
const form = ref({ username: '', password: '' })
const message = ref('')

function notify(msg) {
  message.value = msg
  setTimeout(() => (message.value = ''), 3000)
}

async function loadAll() {
  products.value = await api.products()
  if (getToken()) {
    try {
      user.value = await api.me()
      orders.value = await api.myOrders()
    } catch {
      user.value = null
    }
  }
}

async function register() {
  try {
    await api.register(form.value.username, form.value.password)
    notify('注册成功，请登录')
  } catch (e) { notify(e.message) }
}

async function login() {
  try {
    const { token } = await api.login(form.value.username, form.value.password)
    setToken(token)
    await loadAll()
    notify('登录成功')
  } catch (e) { notify(e.message) }
}

function logout() {
  setToken(null)
  user.value = null
  orders.value = []
}

async function buy(p) {
  if (!user.value) return notify('请先登录')
  try {
    await api.createOrder(p.id, 1)
    notify(`下单成功：${p.name}`)
    await loadAll() // 重新拉取，观察库存变化
  } catch (e) { notify(e.message) }
}

onMounted(loadAll)
</script>

<template>
  <main>
    <h1>Fullstack Lab <small>Day 1 · 单体</small></h1>
    <p v-if="message" class="msg">{{ message }}</p>

    <section class="card">
      <template v-if="user">
        <span>👤 {{ user.username }}（id={{ user.id }}）</span>
        <button @click="logout">退出</button>
      </template>
      <template v-else>
        <input v-model="form.username" placeholder="用户名（≥3位）" />
        <input v-model="form.password" type="password" placeholder="密码（≥6位）" />
        <button @click="login">登录</button>
        <button @click="register">注册</button>
      </template>
    </section>

    <section class="card">
      <h2>商品</h2>
      <table>
        <tr><th>商品</th><th>价格</th><th>库存</th><th></th></tr>
        <tr v-for="p in products" :key="p.id">
          <td>{{ p.name }}</td><td>¥{{ p.price }}</td><td>{{ p.stock }}</td>
          <td><button :disabled="p.stock <= 0" @click="buy(p)">购买</button></td>
        </tr>
      </table>
    </section>

    <section v-if="user" class="card">
      <h2>我的订单</h2>
      <p v-if="!orders.length">暂无</p>
      <table v-else>
        <tr><th>订单号</th><th>商品</th><th>数量</th><th>金额</th><th>时间</th></tr>
        <tr v-for="o in orders" :key="o.id">
          <td>{{ o.id }}</td><td>{{ o.productName }}</td><td>{{ o.quantity }}</td>
          <td>¥{{ o.amount }}</td><td>{{ o.createdAt?.replace('T', ' ') }}</td>
        </tr>
      </table>
    </section>
  </main>
</template>

<style>
body { font-family: system-ui, sans-serif; background: #f5f6f8; margin: 0; }
main { max-width: 820px; margin: 32px auto; padding: 0 16px; }
h1 small { font-size: 14px; color: #888; }
.card { background: #fff; border-radius: 8px; padding: 16px; margin-bottom: 16px; box-shadow: 0 1px 3px #0001; }
.card input { margin-right: 8px; padding: 6px; }
button { padding: 6px 12px; margin-right: 6px; cursor: pointer; }
table { width: 100%; border-collapse: collapse; }
th, td { text-align: left; padding: 8px; border-bottom: 1px solid #eee; }
.msg { background: #fff7d6; padding: 8px 12px; border-radius: 6px; }
</style>

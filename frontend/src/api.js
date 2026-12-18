// 前端与后端唯一的接触点：所有 HTTP 请求都从这里发出。
// 打开浏览器 F12 → Network，就能看到每一次调用。

const TOKEN_KEY = 'token'

export const getToken = () => localStorage.getItem(TOKEN_KEY)
export const setToken = (t) => (t ? localStorage.setItem(TOKEN_KEY, t) : localStorage.removeItem(TOKEN_KEY))

async function request(method, url, body) {
  const headers = { 'Content-Type': 'application/json' }
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}` // JWT 放在请求头里

  const resp = await fetch(url, { method, headers, body: body ? JSON.stringify(body) : undefined })
  const json = await resp.json().catch(() => ({ code: resp.status, msg: resp.statusText }))
  if (resp.status === 401) setToken(null)
  if (json.code !== 0) throw new Error(json.msg || '请求失败')
  return json.data
}

export const api = {
  register: (username, password) => request('POST', '/api/auth/register', { username, password }),
  login: (username, password) => request('POST', '/api/auth/login', { username, password }),
  me: () => request('GET', '/api/me'),
  products: () => request('GET', '/api/products'),
  createOrder: (productId, quantity) => request('POST', '/api/orders', { productId, quantity }),
  myOrders: () => request('GET', '/api/orders'),
}

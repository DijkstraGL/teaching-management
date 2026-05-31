import { getToken, removeToken } from './auth.js'

export const BASE_URL = '/api'

async function request(url, options = {}) {
  const token = getToken()
  const headers = { 'Content-Type': 'application/json', ...options.headers }

  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const res = await fetch(`${BASE_URL}${url}`, {
    ...options,
    headers,
  })

  if (res.status === 401) {
    removeToken()
    const { default: router } = await import('../router/index.js')
    router.replace('/login')
    throw new Error('登录已过期，请重新登录')
  }

  const data = await res.json()
  if (data.code !== 200) {
    throw new Error(data.message || '请求失败')
  }
  return data.data
}

export function get(url) {
  return request(url)
}

export function post(url, body) {
  return request(url, { method: 'POST', body: JSON.stringify(body) })
}

export function put(url, body) {
  return request(url, { method: 'PUT', body: JSON.stringify(body) })
}

export function del(url) {
  return request(url, { method: 'DELETE' })
}

export default { get, post, put, del }

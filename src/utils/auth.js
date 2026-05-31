const TOKEN_KEY = 'teaching_token'
const USER_KEY = 'teaching_user'
let tokenVerified = false

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
  tokenVerified = false
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  tokenVerified = false
}

export function getUser() {
  return localStorage.getItem(USER_KEY)
}

export function setUser(username) {
  localStorage.setItem(USER_KEY, username)
}

export function isLoggedIn() {
  return !!getToken()
}

export function isTokenVerified() {
  return tokenVerified
}

export function markTokenVerified() {
  tokenVerified = true
}

import { reactive } from 'vue'

export const authState = reactive({
  user: null,
  loading: false,
})

export async function fetchMe() {
  authState.loading = true
  try {
    const res = await fetch('http://localhost:8081/api/auth/me', {
      method: 'GET',
      credentials: 'include',
    })
    if (!res.ok) {
      authState.user = null
      return
    }
    const data = await res.json()
    authState.user = data
  } catch (e) {
    authState.user = null
  } finally {
    authState.loading = false
  }
}

export async function logout() {
  try {
    await fetch('http://localhost:8081/api/auth/logout', {
      method: 'POST',
      credentials: 'include',
    })
  } catch (e) {
  }
  authState.user = null
}

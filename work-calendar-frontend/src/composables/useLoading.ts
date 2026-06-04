import { ref } from 'vue'

export function useLoading() {
  const loading = ref(false)

  const setLoading = (value: boolean) => {
    loading.value = value
  }

  const startLoading = () => {
    loading.value = true
  }

  const stopLoading = () => {
    loading.value = false
  }

  return {
    loading,
    setLoading,
    startLoading,
    stopLoading
  }
}

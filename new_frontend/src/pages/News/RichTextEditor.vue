<template>
  <div class="rich-text-editor">
    <div ref="editorContainer" style="border: 1px solid #ccc; border-radius: 4px"></div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import wangEditor from 'wangeditor'
import { useAuthStore } from '@/utils/auth'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const editorContainer = ref(null)
let editorInstance = null
const authStore = useAuthStore()

// 自定义图片上传（带 token）
const uploadImage = async (files, insertFn) => {
  const file = files[0]
  if (!file) return

  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await fetch('/api/upload', {
      method: 'POST',
      headers: {
        Authorization: authStore.token || ''
      },
      body: formData
    })

    const result = await response.json()

    if (result.code === 200) {
      insertFn(result.data)
    } else {
      console.error('图片上传失败:', result)
      alert('图片上传失败：' + (result.msg || ''))
    }
  } catch (error) {
    console.error('上传异常:', error)
    alert('网络错误，图片上传失败')
  }
}

onMounted(() => {
  editorInstance = new wangEditor(editorContainer.value)

  editorInstance.config.placeholder = '请输入新闻内容...'

  // 禁用 base64，使用接口上传
  editorInstance.config.uploadImgShowBase64 = false

  // 自定义上传
  editorInstance.config.customUploadImg = function (files, insertFn) {
    uploadImage(files, insertFn)
  }

  // 内容变化
  editorInstance.config.onchange = function (newHtml) {
    emit('update:modelValue', newHtml)
  }

  editorInstance.create()

  if (props.modelValue) {
    editorInstance.txt.html(props.modelValue)
  }
})

watch(
  () => props.modelValue,
  (newVal) => {
    if (editorInstance && newVal !== editorInstance.txt.html()) {
      editorInstance.txt.html(newVal || '')
    }
  }
)

onBeforeUnmount(() => {
  if (editorInstance) {
    editorInstance.destroy()
    editorInstance = null
  }
})
</script>

<style scoped>
.rich-text-editor :deep(.w-e-toolbar) {
  border-top-left-radius: 4px;
  border-top-right-radius: 4px;
}
.rich-text-editor :deep(.w-e-text) {
  min-height: 300px;
  padding: 10px;
}
</style>
<template>
  <div class="ai-assistant">
    <!-- Floating Button -->
    <div class="float-btn" @click="toggleChat" :class="{ 'params-open': isOpen }">
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </div>

    <!-- Chat Window -->
    <transition name="el-zoom-in-bottom">
      <div v-show="isOpen" class="chat-window">
        <!-- Header -->
        <div class="chat-header">
          <span>智慧校园AI助手</span>
          <el-icon @click="toggleChat" class="close-btn"><Close /></el-icon>
        </div>

        <!-- Messages -->
        <div class="chat-body" ref="msgBox">
          <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
            <div class="avatar">
              <el-avatar :size="30" :icon="msg.role === 'user' ? 'UserFilled' : 'Cpu'" />
            </div>
            <div class="content">
              <div class="bubble">{{ msg.content }}</div>
            </div>
          </div>
          <div v-if="loading" class="message assistant">
             <div class="avatar"><el-avatar :size="30" icon="Cpu" /></div>
             <div class="content"><div class="bubble">思考中...</div></div>
          </div>
        </div>

        <!-- Input -->
        <div class="chat-input">
          <el-input
            v-model="input"
            placeholder="有问题随时问我..."
            @keyup.enter="handleSend"
          >
            <template #append>
              <el-button @click="handleSend" :loading="loading">发送</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { sendChat, getChatHistory } from '@/api/ai'
import { ElMessage } from 'element-plus'

const isOpen = ref(false)
const input = ref('')
const loading = ref(false)
const messages = ref([
  { role: 'assistant', content: '你好！我是你的智慧校园AI助手。有什么我可以帮你的吗？' }
])
const msgBox = ref(null)

const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (msgBox.value) {
      msgBox.value.scrollTop = msgBox.value.scrollHeight
    }
  })
}

// Load History
onMounted(async () => {
  try {
    const res = await getChatHistory(1)
    const list = res.data || []
    if (list && list.length > 0) {
      // Map entity to display format
      messages.value = list.map(item => ({
        role: item.role,
        content: item.content
      }))
      // Optional: Add recent marker or just show
    }
  } catch (e) {
    console.error("Failed to load history", e)
  }
})

const handleSend = async () => {
  const text = input.value.trim()
  if (!text) return

  // Add user message
  messages.value.push({ role: 'user', content: text })
  input.value = ''
  scrollToBottom()
  loading.value = true

  try {
    const res = await sendChat(text)
    // Backend returns Result<String>. request.js returns the full Result.
    // However, sendChat calls request wrapped in promise. 
    // Let's assume request.js interceptor returns `res` (the Result object) or `res.data` depending on implementation.
    // Based on previous checks, request.js returns `res` (response.data).
    // So `res.data` is the content string.
    
    // Safety check
    const content = res.data || res 
    
    if (content) {
      messages.value.push({ role: 'assistant', content: content })
    } else {
       messages.value.push({ role: 'assistant', content: 'Connection Error (Empty Response)' })
    }
  } catch (e) {
    messages.value.push({ role: 'assistant', content: 'Sorry, I encountered an error.' })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 2000;
}
.float-btn {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #409EFF;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
}
.float-btn:hover {
  transform: scale(1.1);
}
.chat-window {
  position: absolute;
  bottom: 70px;
  right: 0;
  width: 350px;
  height: 500px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chat-header {
  padding: 15px;
  background-color: #409EFF;
  color: #fff;
  font-weight: bold;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.close-btn {
  cursor: pointer;
}
.chat-body {
  flex: 1;
  padding: 10px;
  overflow-y: auto;
  background-color: #f5f7fa;
}
.message {
  display: flex;
  margin-bottom: 10px;
}
.message.user {
  flex-direction: row-reverse;
}
.message .content {
  max-width: 70%;
  margin: 0 10px;
}
.bubble {
  padding: 10px;
  border-radius: 8px;
  background-color: #fff;
  word-break: break-word;
  white-space: pre-wrap;
}
.message.user .bubble {
  background-color: #95d475;
}
.chat-input {
  padding: 10px;
  border-top: 1px solid #eee;
}
</style>

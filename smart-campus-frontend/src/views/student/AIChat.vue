<template>
  <div class="chat-container">
    <el-card class="chat-box" header="校园 AI 助手">
      <div class="messages" ref="msgRef">
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="content">{{ msg.content }}</div>
        </div>
      </div>
      <div class="input-area">
        <el-input v-model="inputText" placeholder="询问政策或申请业务..." @keyup.enter="sendMessage" />
        <el-button type="primary" @click="sendMessage">发送</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { sendChat } from '@/api/ai'
import { submitRequest } from '@/api/workflow'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const msgRef = ref(null)
const messages = ref([
    { role: 'assistant', content: '你好！我是校园AI助手，可以帮你查询信息或办理业务（请假/预约/报修）。' }
])
const inputText = ref('')
const loading = ref(false)

onMounted(() => {
    if (route.query.intent) {
        let msg = route.query.intent
        if (['请假', '预约', '报修'].includes(msg)) {
            msg = `我想申请${msg}`
        }
        messages.value.push({ role: 'user', content: msg })
        handleChat(msg)
    }
})

const sendMessage = () => {
    if (!inputText.value.trim() || loading.value) return
    const text = inputText.value
    // DEBUG ALERT
    alert('[DEBUG] 发送中... 如果您看到这个，说明您的前端代码已更新！\n如果不弹这个框，请必须杀掉终端进程重新 npm run dev')
    
    messages.value.push({ role: 'user', content: text })
    inputText.value = ''
    handleChat(text)
}

const handleChat = async (content) => {
    loading.value = true
    try {
        const res = await sendChat(content, userStore.userInfo.id)
        // Backend returns Result<String>, request.js returns the full Result object
        const aiMsg = res.data 
        messages.value.push({ role: 'assistant', content: aiMsg })
        
    } catch (e) {
        console.error(e)
        // If "Connection Error" is shown by Element Plus message, we might also duplicate it here
        // so let's just log it.
        messages.value.push({ role: 'assistant', content: 'AI回应异常: ' + (e.message || '未知错误') })
    } finally {
        loading.value = false
        scrollToBottom()
    }
}

const handleWorkflow = async (params) => {
    try {
        // Construct Request with userRole
        const requestData = {
            userId: userStore.userInfo.id,
            userRole: userStore.userInfo.roleKey, // Critical for decentralized auth
            type: params.type || 'leave',
            title: params.title || 'AI申请',
            reason: params.reason || '通过AI对话申请',
            // Default params if not provided by AI
            startTime: params.startTime,
            endTime: params.endTime
        }
        
        await submitRequest(requestData)
        messages.value.push({ role: 'assistant', content: `[系统] 已为您自动提交 ${requestData.type} 申请。` })
    } catch (e) {
        messages.value.push({ role: 'assistant', content: '[系统] 申请提交失败，请重试。' })
    }
    scrollToBottom()
}

const scrollToBottom = () => {
    nextTick(() => {
        if (msgRef.value) msgRef.value.scrollTop = msgRef.value.scrollHeight
    })
}
</script>

<style scoped>
.chat-container {
    max-width: 800px;
    margin: 20px auto;
}
.messages {
    height: 400px;
    overflow-y: auto;
    padding: 10px;
    border-bottom: 1px solid #eee;
    margin-bottom: 20px;
}
.message {
    margin-bottom: 10px;
}
.message.user {
    text-align: right;
}
.message.user .content {
    background-color: #409EFF;
    color: white;
    display: inline-block;
    padding: 10px;
    border-radius: 10px;
}
.message.assistant .content {
    background-color: #f4f4f5;
    color: #333;
    display: inline-block;
    padding: 10px;
    border-radius: 10px;
}
.input-area {
    display: flex;
    gap: 10px;
}
</style>

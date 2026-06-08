<template>
  <div class="chat-widget">
    <el-badge :hidden="!visible || unread === 0" :value="unread" class="chat-badge">
      <el-button type="primary" icon="el-icon-service" circle @click="toggleChat" class="chat-btn"></el-button>
    </el-badge>

    <el-drawer title="在线客服" :visible.sync="visible" size="380px" direction="rtl" @close="onClose">
      <div class="chat-container">
        <div class="chat-messages" ref="msgBox">
          <div v-for="msg in messages" :key="msg.id" :class="['chat-msg', msg.senderType === 1 ? 'msg-self' : 'msg-other']">
            <div class="msg-bubble">{{ msg.content }}</div>
          </div>
          <div v-if="waiting" class="chat-msg msg-other">
            <div class="msg-bubble typing">AI客服正在输入...</div>
          </div>
          <el-empty v-if="messages.length === 0 && !waiting" description="发送消息开始咨询" :image-size="80" />
        </div>
        <div class="chat-input">
          <el-input v-model="inputText" placeholder="输入消息..." @keyup.enter.native="send" />
          <el-button type="primary" size="small" @click="send" :loading="waiting">发送</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { createSession, sendMessage, getMessages } from '@/api/chat'

export default {
  name: 'ChatWidget',
  data() {
    return {
      visible: false,
      sessionId: null,
      messages: [],
      inputText: '',
      waiting: false
    }
  },
  computed: {
    unread() {
      return this.messages.filter(m => m.senderType === 2 && !m.isRead).length
    }
  },
  methods: {
    toggleChat() {
      this.visible = !this.visible
      if (this.visible && !this.sessionId) this.initSession()
    },
    async initSession() {
      try {
        const res = await createSession({ productId: 0 })
        this.sessionId = String((res.data && res.data.id) || '')
        if (this.sessionId) {
          const msgRes = await getMessages(this.sessionId)
          this.messages = msgRes.data || []
        }
      } catch (e) { console.warn('初始化客服会话失败', e) }
    },
    async send() {
      const text = this.inputText.trim()
      if (!text || !this.sessionId) return
      this.messages.push({ id: Date.now(), content: text, senderType: 1 })
      this.inputText = ''
      this.waiting = true
      this.$nextTick(() => { this.scrollToBottom() })
      try {
        await sendMessage(this.sessionId, text)
        setTimeout(async () => {
          try {
            const msgRes = await getMessages(this.sessionId)
            this.messages = msgRes.data || []
          } catch (e) {}
          this.waiting = false
          this.$nextTick(() => { this.scrollToBottom() })
        }, 3000)
      } catch (e) {
        this.waiting = false
      }
    },
    scrollToBottom() {
      const box = this.$refs.msgBox
      if (box) box.scrollTop = box.scrollHeight
    },
    onClose() { this.visible = false }
  }
}
</script>

<style scoped>
.chat-widget { position: fixed; right: 24px; bottom: 80px; z-index: 999; }
.chat-btn { width: 50px; height: 50px; font-size: 24px; box-shadow: 0 4px 12px rgba(64,158,255,0.4); }
.chat-container { display: flex; flex-direction: column; height: calc(100vh - 100px); }
.chat-messages { flex: 1; overflow-y: auto; padding: 12px; }
.chat-msg { margin-bottom: 12px; display: flex; }
.msg-self { justify-content: flex-end; }
.msg-other { justify-content: flex-start; }
.msg-bubble { max-width: 80%; padding: 10px 14px; border-radius: 8px; font-size: 14px; line-height: 1.5; }
.msg-self .msg-bubble { background: #409EFF; color: #fff; }
.msg-other .msg-bubble { background: #F0F2F5; color: #303133; }
.msg-bubble.typing { background: #F0F2F5; color: #909399; font-style: italic; }
.chat-input { display: flex; gap: 8px; padding: 12px; border-top: 1px solid #EBEEF5; }
</style>

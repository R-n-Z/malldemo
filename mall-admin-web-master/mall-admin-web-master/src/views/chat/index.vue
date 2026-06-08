<template>
  <div class="chat-container">
    <!-- 左侧会话列表 -->
    <div class="session-panel">
      <div class="panel-header">客服会话</div>
      <div class="session-list">
        <div v-for="s in sessions" :key="s.id"
          class="session-item" :class="{ active: currentSession && currentSession.id === s.id }"
          @click="openSession(s)">
          <div class="session-user">
            <span class="user-name">{{ s.member_name }}</span>
            <span class="session-time">{{ s.update_time || s.create_time }}</span>
          </div>
          <div class="session-product" v-if="s.product_name">{{ s.product_name }}</div>
          <div class="session-last">{{ s.last_message || '暂无消息' }}</div>
        </div>
        <div v-if="sessions.length === 0" class="empty">暂无会话</div>
      </div>
    </div>

    <!-- 右侧聊天窗口 -->
    <div class="chat-panel">
      <div v-if="!currentSession" class="no-session">请选择一个会话</div>
      <template v-else>
        <div class="chat-header">
          <span>{{ currentSession.member_name }}</span>
          <span class="product-tag" v-if="currentSession.product_name">{{ currentSession.product_name }}</span>
          <div class="header-actions">
            <el-button v-if="!currentSession.admin_id" size="mini" type="success" @click="takeSession">接单</el-button>
            <el-button size="mini" type="danger" @click="closeCurrentSession">关闭</el-button>
          </div>
        </div>
        <div class="chat-messages" ref="msgBox">
          <div v-for="(m, i) in messages" :key="i" class="msg" :class="m.senderType === 1 ? 'msg-user' : 'msg-admin'">
            <div class="msg-bubble" :class="{ recalled: m.status === 2 }">
              {{ m.status === 2 ? '消息已撤回' : m.content }}
            </div>
            <div class="msg-info">
              {{ m.sender_name }} · {{ m.create_time }}
              <span class="msg-actions" v-if="m.status !== 2">
                <i class="el-icon-document-copy" title="复制" @click="copyMsg(m)"></i>
                <i class="el-icon-refresh-left" title="撤回" v-if="m.senderType === 2" @click="recallMsg(m)"></i>
              </span>
            </div>
          </div>
        </div>
        <div class="chat-input">
          <el-input v-model="inputText" placeholder="输入回复..." @keyup.enter.native="sendMsg" />
          <el-button type="primary" @click="sendMsg" :disabled="!inputText.trim()">发送</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script>
import { getChatSessions, getChatMessages, sendChatMessage, takeChatSession, closeChatSession, recallChatMessage } from '@/api/chat'
import { subscribe } from '@/utils/stomp'

export default {
  data() {
    return {
      sessions: [],
      currentSession: null,
      messages: [],
      inputText: '',
      wsNewSessionSub: null,
      wsChatSub: null
    }
  },
  mounted() {
    this.loadSessions()
    // 订阅新会话通知（WebSocket 实时推送）
    subscribe('/topic/chat/newSession', this.onNewSession).then(function (sub) {
      this.wsNewSessionSub = sub
    }.bind(this)).catch(function () {})
  },
  beforeDestroy() {
    this.unsubscribeAll()
  },
  methods: {
    unsubscribeAll() {
      if (this.wsNewSessionSub) { this.wsNewSessionSub.unsubscribe(); this.wsNewSessionSub = null }
      if (this.wsChatSub) { this.wsChatSub.unsubscribe(); this.wsChatSub = null }
    },
    onNewSession(session) {
      // 新会话实时加入列表（去重）
      var exists = this.sessions.some(function (s) { return s.id === session.id })
      if (!exists) {
        this.sessions.unshift(session)
      }
    },
    onChatMessage(msg) {
      // 实时接收当前会话的新消息
      if (!msg || !msg.id) return
      var exists = this.messages.some(function (m) { return m.id === msg.id })
      if (!exists) {
        this.messages.push(msg)
        this.$nextTick(function () {
          var box = this.$refs.msgBox
          if (box) box.scrollTop = box.scrollHeight
        }.bind(this))
      }
    },
    async loadSessions() {
      try {
        const res = await getChatSessions()
        if (res.code === 200) this.sessions = res.data || []
      } catch (e) {}
    },
    async openSession(s) {
      this.currentSession = s
      // 订阅该会话的 WebSocket 消息
      if (this.wsChatSub) { this.wsChatSub.unsubscribe(); this.wsChatSub = null }
      var self = this
      subscribe('/topic/chat/' + s.id, this.onChatMessage).then(function (sub) {
        self.wsChatSub = sub
      }).catch(function () {})
      await this.loadMessages()
    },
    async loadMessages() {
      if (!this.currentSession) return
      try {
        const res = await getChatMessages(this.currentSession.id)
        if (res.code === 200) {
          this.messages = res.data || []
          this.$nextTick(() => {
            const box = this.$refs.msgBox
            if (box) box.scrollTop = box.scrollHeight
          })
        }
      } catch (e) {}
    },
    async sendMsg() {
      var text = this.inputText.trim()
      if (!text || !this.currentSession) return
      try {
        await sendChatMessage({ sessionId: this.currentSession.id, content: text })
        this.inputText = ''
        // WebSocket 订阅会自动推送新消息，不再手动拉取
      } catch (e) {
        this.$message.error('发送失败')
      }
    },
    async takeSession() {
      try {
        await takeChatSession(this.currentSession.id)
        this.$message.success('已接单')
        await this.loadSessions()
      } catch (e) {}
    },
    async closeCurrentSession() {
      try {
        await closeChatSession(this.currentSession.id)
        this.$message.success('会话已关闭')
        if (this.wsChatSub) { this.wsChatSub.unsubscribe(); this.wsChatSub = null }
        this.currentSession = null
        this.messages = []
        await this.loadSessions()
      } catch (e) {}
    },
    copyMsg(m) {
      navigator.clipboard.writeText(m.content).then(() => {
        this.$message.success('已复制')
      }).catch(() => {
        this.$message.error('复制失败')
      })
    },
    async recallMsg(m) {
      try {
        const res = await recallChatMessage(m.id)
        if (res.code === 200) {
          this.$message.success('消息已撤回')
          await this.loadMessages()
        } else {
          this.$message.error(res.message || '撤回失败')
        }
      } catch (e) {
        this.$message.error('撤回失败')
      }
    }
  }
}
</script>

<style scoped>
.chat-container { display: flex; height: calc(100vh - 100px); background: #fff; border-radius: 4px; overflow: hidden; }
.session-panel { width: 320px; border-right: 1px solid #eee; display: flex; flex-direction: column; }
.panel-header { padding: 16px 20px; font-size: 16px; font-weight: bold; border-bottom: 1px solid #eee; }
.session-list { flex: 1; overflow-y: auto; }
.session-item { padding: 14px 20px; border-bottom: 1px solid #f0f0f0; cursor: pointer; }
.session-item:hover { background: #f5f7fa; }
.session-item.active { background: #F0F5FF; }
.session-user { display: flex; justify-content: space-between; margin-bottom: 6px; }
.user-name { font-weight: bold; font-size: 14px; }
.session-time { font-size: 12px; color: #999; }
.session-product { font-size: 12px; color: #4F8CFF; margin-bottom: 4px; }
.session-last { font-size: 12px; color: #999; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.empty { text-align: center; color: #999; padding: 40px; }
.chat-panel { flex: 1; display: flex; flex-direction: column; }
.no-session { flex: 1; display: flex; align-items: center; justify-content: center; color: #999; font-size: 16px; }
.chat-header { padding: 12px 20px; border-bottom: 1px solid #eee; display: flex; align-items: center; gap: 10px; font-weight: bold; }
.product-tag { font-size: 12px; color: #4F8CFF; background: #F0F5FF; padding: 2px 8px; border-radius: 4px; font-weight: normal; }
.header-actions { margin-left: auto; display: flex; gap: 8px; }
.chat-messages { flex: 1; overflow-y: auto; padding: 20px; }
.msg { margin-bottom: 20px; }
.msg-user { text-align: right; }
.msg-user .msg-bubble { background: #4F8CFF; color: #fff; display: inline-block; }
.msg-admin .msg-bubble { background: #f0f0f0; color: #333; display: inline-block; }
.msg-bubble { max-width: 60%; padding: 10px 16px; border-radius: 8px; font-size: 14px; word-break: break-all; }
.msg-bubble.recalled { background: #e0e0e0 !important; color: #999 !important; font-style: italic; }
.msg-info { font-size: 12px; color: #999; margin-top: 4px; display: flex; align-items: center; gap: 4px; }
.msg-actions { margin-left: 8px; display: inline-flex; gap: 6px; }
.msg-actions i { cursor: pointer; font-size: 14px; color: #999; }
.msg-actions i:hover { color: #4F8CFF; }
.chat-input { padding: 12px 20px; border-top: 1px solid #eee; display: flex; gap: 10px; }
</style>

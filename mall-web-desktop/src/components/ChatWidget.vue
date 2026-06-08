<template>
  <div class="chat-widget">
    <!-- 悬浮客服按钮 -->
    <el-badge :hidden="!visible || unread === 0" :value="unread" class="chat-badge">
      <el-button type="primary" icon="el-icon-service" circle @click="toggleChat" class="chat-btn"></el-button>
    </el-badge>

    <!-- 聊天抽屉 -->
    <el-drawer :title="drawerTitle" :visible.sync="visible" size="400px" direction="rtl"
      :append-to-body="true" :modal-append-to-body="true" @closed="onClosed">
      <div class="chat-container" v-loading="initLoading">
        <!-- 商品信息条 -->
        <div class="product-bar" v-if="productName">
          <el-image v-if="productPic" :src="productPic" fit="cover" style="width:44px;height:44px;border-radius:6px">
            <div slot="error" class="img-placeholder"><i class="el-icon-picture"></i></div>
          </el-image>
          <span class="product-bar-name">{{ productName }}</span>
        </div>

        <!-- 消息列表 -->
        <div class="chat-messages" ref="msgBox">
          <div v-for="(msg, i) in messages" :key="msg.id || i"
            :class="['chat-msg', msg.senderType === 1 ? 'msg-self' : 'msg-other']">
            <div class="msg-bubble" :class="{ recalled: msg.status === 2 }">
              {{ msg.status === 2 ? '消息已撤回' : msg.content }}
            </div>
            <div class="msg-meta">{{ msg.senderType === 2 ? 'AI客服' : '我' }} · {{ formatTime(msg.createTime) }}</div>
          </div>
          <div v-if="waiting" class="chat-msg msg-other">
            <div class="msg-bubble typing">AI客服正在思考...</div>
          </div>
          <el-empty v-if="messages.length === 0 && !waiting && !initLoading" description="发送消息开始咨询" :image-size="60" />
        </div>

        <!-- 快捷问题 -->
        <div class="quick-questions" v-if="messages.length === 0 && !initLoading">
          <div class="qq-item" v-for="(q, i) in quickQuestions" :key="i" @click="sendQuick(q)">{{ q }}</div>
        </div>

        <!-- 输入区 -->
        <div class="chat-input">
          <el-input v-model="inputText" placeholder="输入您的问题..." size="small"
            @keyup.enter.native="sendMsg" :disabled="waiting" />
          <el-button type="primary" size="small" @click="sendMsg" :loading="waiting" :disabled="!inputText.trim()">发送</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { createChatSession, getChatMessages, sendChatMessage } from '@/api/chat'
import { subscribe } from '@/utils/stomp'

export default {
  name: 'ChatWidget',
  props: {
    productId: { type: [Number, String], default: 0 },
    productName: { type: String, default: '' },
    productPic: { type: String, default: '' }
  },
  data() {
    return {
      visible: false,
      sessionId: null,
      messages: [],
      inputText: '',
      waiting: false,
      initLoading: false,
      wsSub: null,
      quickQuestions: [
        '这个商品有什么优惠吗？',
        '支持哪些支付方式？',
        '发货需要多长时间？',
        '可以退换货吗？',
        '如何联系人工客服？'
      ]
    }
  },
  computed: {
    unread() { return 0 },
    drawerTitle() {
      return this.productName ? '商品咨询' : '在线客服'
    }
  },
  beforeDestroy() {
    this.unsubscribeWS()
  },
  methods: {
    toggleChat() {
      this.visible = !this.visible
      if (this.visible && !this.sessionId) this.initSession()
    },
    async initSession() {
      this.initLoading = true
      try {
        const res = await createChatSession({
          productId: this.productId || 0,
          productName: this.productName || '',
          productPic: this.productPic || ''
        })
        this.sessionId = String((res.data && res.data.id) || '')
        if (this.sessionId) {
          await this.loadMessages()
          this.subscribeWS()
        }
      } catch (e) {
        console.warn('初始化客服会话失败', e)
      }
      this.initLoading = false
    },
    subscribeWS() {
      this.unsubscribeWS()
      subscribe('/topic/chat/' + this.sessionId, (body) => {
        this.onWsMessage(body)
      }).then((sub) => {
        this.wsSub = sub
      }).catch((e) => {
        console.warn('WebSocket 订阅失败', e)
      })
    },
    unsubscribeWS() {
      if (this.wsSub) {
        this.wsSub.unsubscribe()
        this.wsSub = null
      }
    },
    onWsMessage(msg) {
      // 收到 WebSocket 推送的新消息，追加到本地列表（去重）
      if (!msg || !msg.id) return
      var exists = this.messages.some(function (m) { return m.id === msg.id })
      if (!exists) {
        this.messages.push(msg)
        this.waiting = false
        this.$nextTick(() => { this.scrollToBottom() })
      }
    },
    async loadMessages() {
      try {
        const res = await getChatMessages(this.sessionId)
        this.messages = res.data || []
        this.$nextTick(() => { this.scrollToBottom() })
      } catch (e) { console.warn('加载消息失败', e) }
    },
    async sendMsg() {
      const text = this.inputText.trim()
      if (!text || !this.sessionId || this.waiting) return
      this.inputText = ''
      this.waiting = true
      try {
        await sendChatMessage({ sessionId: this.sessionId, content: text })
        // WebSocket 订阅会自动接收 Agent 回复，不再轮询
      } catch (e) {
        console.warn('发送消息失败', e)
        this.$message.error('发送失败，请重试')
        this.waiting = false
      }
    },
    sendQuick(q) {
      this.inputText = q
      this.sendMsg()
    },
    scrollToBottom() {
      const box = this.$refs.msgBox
      if (box) box.scrollTop = box.scrollHeight
    },
    formatTime(time) {
      if (!time) return ''
      const d = new Date(time)
      const pad = function (n) { return n < 10 ? '0' + n : n }
      return pad(d.getHours()) + ':' + pad(d.getMinutes())
    },
    onClosed() {
      this.visible = false
    }
  }
}
</script>

<style scoped>
.chat-widget { position: fixed; right: 24px; bottom: 80px; z-index: 999; }
.chat-btn { width: 50px; height: 50px; font-size: 24px; box-shadow: 0 4px 12px rgba(64,158,255,0.4); }
.chat-container { display: flex; flex-direction: column; height: calc(100vh - 100px); }
.product-bar { display: flex; align-items: center; gap: 10px; padding: 10px 16px; background: #F5F7FA; border-radius: 6px; margin-bottom: 8px; }
.product-bar-name { font-size: 13px; color: #606266; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
.img-placeholder { display: flex; align-items: center; justify-content: center; width: 44px; height: 44px; background: #EBEEF5; color: #C0C4CC; border-radius: 6px; }
.chat-messages { flex: 1; overflow-y: auto; padding: 12px; }
.chat-msg { margin-bottom: 14px; display: flex; flex-direction: column; }
.msg-self { align-items: flex-end; }
.msg-other { align-items: flex-start; }
.msg-bubble { max-width: 80%; padding: 10px 14px; border-radius: 8px; font-size: 14px; line-height: 1.5; word-break: break-word; }
.msg-bubble.recalled { color: #909399; font-style: italic; background: #F5F7FA !important; }
.msg-self .msg-bubble { background: #409EFF; color: #fff; }
.msg-other .msg-bubble { background: #F0F2F5; color: #303133; }
.msg-bubble.typing { background: #F0F2F5; color: #909399; font-style: italic; }
.msg-meta { font-size: 11px; color: #C0C4CC; margin-top: 3px; padding: 0 4px; }
.quick-questions { padding: 8px 12px; }
.qq-item { display: inline-block; padding: 6px 12px; margin: 4px 6px; background: #ECF5FF; color: #409EFF; border-radius: 14px; font-size: 12px; cursor: pointer; transition: all 0.2s; }
.qq-item:hover { background: #D9ECFF; }
.chat-input { display: flex; gap: 8px; padding: 12px; border-top: 1px solid #EBEEF5; background: #fff; }
</style>

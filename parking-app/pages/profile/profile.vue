<template>
  <view class="container">
    <view class="user-card">
      <view class="avatar">👤</view>
      <view class="user-info">
        <text class="nickname">{{ userInfo.nickname || '未登录' }}</text>
        <text class="address">{{ userInfo.building }}{{ userInfo.unit }}{{ userInfo.room }}</text>
      </view>
      <view class="balance">
        <text class="balance-label">余额</text>
        <text class="balance-amount">¥{{ userInfo.balance || '0.00' }}</text>
      </view>
    </view>

    <view v-if="!isLogin" class="card">
      <view class="section-title">
        <text>登录/注册</text>
      </view>
      
      <view class="form-item">
        <text class="label">昵称</text>
        <input v-model="loginForm.nickname" placeholder="请输入昵称" class="input" />
      </view>
      <view class="form-item">
        <text class="label">手机号</text>
        <input v-model="loginForm.phone" placeholder="请输入手机号" class="input" />
      </view>
      <view class="form-item">
        <text class="label">楼栋</text>
        <input v-model="loginForm.building" placeholder="如: 1号楼" class="input" />
      </view>
      <view class="form-item">
        <text class="label">单元</text>
        <input v-model="loginForm.unit" placeholder="如: 2单元" class="input" />
      </view>
      <view class="form-item">
        <text class="label">房间号</text>
        <input v-model="loginForm.room" placeholder="如: 301" class="input" />
      </view>
      
      <view class="btn-primary mt-20" @click="login">登录/注册</view>
    </view>

    <view v-else>
      <view class="card">
        <view class="section-title">
          <text>账户充值</text>
        </view>
        <view class="recharge-form">
          <view class="recharge-btns">
            <view v-for="amount in rechargeAmounts" :key="amount"
                  :class="['recharge-btn', selectedAmount === amount ? 'active' : '']"
                  @click="selectedAmount = amount">
              ¥{{ amount }}
            </view>
          </view>
          <view class="btn-primary mt-20" @click="recharge">确认充值</view>
        </view>
      </view>

      <view class="card">
        <view class="section-title">
          <text>我的预约</text>
        </view>
        
        <view v-if="reservations.length > 0">
          <view v-for="res in reservations" :key="res.id" class="reservation-item">
            <view class="flex-between">
              <text class="plate">{{ res.licensePlate }}</text>
              <text :class="'status-' + res.status">{{ getStatusText(res.status) }}</text>
            </view>
            <view class="mt-10 flex-between">
              <text class="text-muted">创建时间: {{ formatDateTime(res.createdAt) }}</text>
              <text class="price">¥{{ res.totalPrice }}</text>
            </view>
            <view class="mt-10 flex">
              <view v-if="res.status === 'PENDING'" class="btn-primary btn-xs" @click="confirmReservation(res.id)">
                确认
              </view>
              <view v-if="res.status === 'CONFIRMED'" class="btn-success btn-xs ml-10" @click="payReservation(res.id)">
                支付
              </view>
              <view v-if="res.status === 'PENDING' || res.status === 'CONFIRMED'" 
                    class="btn-danger btn-xs ml-10" @click="cancelReservation(res.id)">
                取消
              </view>
            </view>
          </view>
        </view>
        
        <view v-else class="empty-state">
          <text>暂无预约记录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/utils/api.js'

export default {
  data() {
    return {
      isLogin: false,
      userInfo: {},
      loginForm: {
        nickname: '',
        phone: '',
        building: '',
        unit: '',
        room: ''
      },
      reservations: [],
      rechargeAmounts: [50, 100, 200, 500],
      selectedAmount: 100
    }
  },
  onLoad() {
    this.checkLogin()
  },
  onShow() {
    this.checkLogin()
  },
  methods: {
    checkLogin() {
      const userId = uni.getStorageSync('userId')
      if (userId) {
        this.isLogin = true
        this.loadUserInfo(userId)
        this.loadReservations(userId)
      } else {
        this.isLogin = false
      }
    },
    formatDateTime(dateStr) {
      if (!dateStr) return ''
      return dateStr.replace('T', ' ').substring(0, 16)
    },
    getStatusText(status) {
      const map = {
        PENDING: '待确认',
        CONFIRMED: '已确认',
        PAID: '已支付',
        CHECKED_IN: '使用中',
        COMPLETED: '已完成',
        CANCELLED: '已取消'
      }
      return map[status] || status
    },
    async loadUserInfo(userId) {
      try {
        this.userInfo = await api.getUser(userId)
      } catch (e) {
        console.error('加载用户信息失败', e)
      }
    },
    async loadReservations(userId) {
      try {
        this.reservations = await api.getUserReservations(userId)
      } catch (e) {
        console.error('加载预约失败', e)
      }
    },
    async login() {
      if (!this.loginForm.nickname || !this.loginForm.building || !this.loginForm.room) {
        uni.showToast({ title: '请填写完整信息', icon: 'none' })
        return
      }
      
      const openId = 'wx_' + Date.now()
      
      try {
        const user = await api.login({
          openId,
          ...this.loginForm
        })
        uni.setStorageSync('userId', user.id)
        uni.setStorageSync('userToken', 'user_token_' + user.id)
        this.isLogin = true
        this.userInfo = user
        uni.showToast({ title: '登录成功', icon: 'success' })
      } catch (e) {
        uni.showToast({ title: '登录失败', icon: 'none' })
      }
    },
    async recharge() {
      try {
        const user = await api.recharge(this.userInfo.id, this.selectedAmount)
        this.userInfo = user
        uni.showToast({ title: '充值成功', icon: 'success' })
      } catch (e) {
        uni.showToast({ title: '充值失败', icon: 'none' })
      }
    },
    async confirmReservation(id) {
      try {
        await api.confirmReservation(id)
        uni.showToast({ title: '确认成功', icon: 'success' })
        this.loadReservations(this.userInfo.id)
      } catch (e) {
        uni.showToast({ title: '操作失败', icon: 'none' })
      }
    },
    async payReservation(id) {
      try {
        const res = await api.payReservation(id)
        this.userInfo.balance = res.totalPrice ? this.userInfo.balance - res.totalPrice : this.userInfo.balance
        uni.showToast({ title: '支付成功', icon: 'success' })
        this.loadUserInfo(this.userInfo.id)
        this.loadReservations(this.userInfo.id)
      } catch (e) {
        uni.showToast({ title: e.message || '支付失败', icon: 'none' })
      }
    },
    async cancelReservation(id) {
      try {
        await api.cancelReservation(id)
        uni.showToast({ title: '取消成功', icon: 'success' })
        this.loadReservations(this.userInfo.id)
      } catch (e) {
        uni.showToast({ title: '取消失败', icon: 'none' })
      }
    }
  }
}
</script>

<style scoped>
.user-card {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  padding: 40rpx 30rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.avatar {
  font-size: 80rpx;
  margin-right: 20rpx;
}

.user-info {
  flex: 1;
}

.nickname {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  display: block;
}

.address {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 10rpx;
  display: block;
}

.balance {
  text-align: right;
}

.balance-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  display: block;
}

.balance-amount {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-top: 5rpx;
  display: block;
}

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.form-item {
  margin-bottom: 20rpx;
}

.label {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 10rpx;
  display: block;
}

.input {
  background: #f5f5f5;
  border-radius: 8rpx;
  padding: 20rpx;
  font-size: 28rpx;
}

.recharge-form {
  margin-top: 20rpx;
}

.recharge-btns {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.recharge-btn {
  width: calc(50% - 10rpx);
  background: #f5f5f5;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  padding: 30rpx;
  text-align: center;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.recharge-btn.active {
  background: #e6f7ff;
  border-color: #1890ff;
  color: #1890ff;
}

.reservation-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.reservation-item:last-child {
  border-bottom: none;
}

.plate {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.price {
  color: #fa8c16;
  font-weight: bold;
}

.status-PENDING { color: #faad14; }
.status-CONFIRMED { color: #1890ff; }
.status-PAID { color: #52c41a; }
.status-CHECKED_IN { color: #722ed1; }
.status-COMPLETED { color: #999; }
.status-CANCELLED { color: #ff4d4f; }

.btn-xs {
  padding: 8rpx 20rpx;
  font-size: 24rpx;
  border-radius: 6rpx;
}

.ml-10 {
  margin-left: 10rpx;
}

.empty-state {
  text-align: center;
  padding: 40rpx 0;
  color: #999;
  font-size: 28rpx;
}

.mt-10 { margin-top: 10rpx; }
.mt-20 { margin-top: 20rpx; }
</style>

<template>
  <view class="container">
    <view class="header">
      <view class="greeting">
        <text class="hello">您好，{{ userInfo.nickname || '访客' }}</text>
        <text class="sub-text">欢迎使用小区车位共享系统</text>
      </view>
      <view class="balance-card">
        <text class="balance-label">账户余额</text>
        <text class="balance-amount">¥{{ userInfo.balance || '0.00' }}</text>
      </view>
    </view>

    <view class="quick-actions">
      <view class="action-item" @click="goPublish">
        <view class="action-icon publish-icon">📢</view>
        <text>发布车位</text>
      </view>
      <view class="action-item" @click="goReserve">
        <view class="action-icon reserve-icon">🚗</view>
        <text>预约车位</text>
      </view>
    </view>

    <view class="section">
      <view class="section-title">
        <text>可预约车位</text>
        <text class="refresh" @click="loadSpots">刷新</text>
      </view>
      
      <view v-if="availableSpots.length > 0">
        <view v-for="spot in availableSpots" :key="spot.id" class="spot-card card">
          <view class="flex-between">
            <view>
              <text class="spot-number">{{ spot.spotNumber }}</text>
              <text class="spot-location">{{ spot.location }}</text>
            </view>
            <view class="price-tag">
              <text>¥{{ spot.pricePerHour }}/小时</text>
            </view>
          </view>
          <view class="mt-20 flex-between">
            <text class="text-muted">有空闲时段可预约</text>
            <view class="btn-primary btn-sm" @click="goReserveDetail(spot.id)">
              立即预约
            </view>
          </view>
        </view>
      </view>
      
      <view v-else class="empty-state">
        <text class="empty-icon">🚫</text>
        <text class="empty-text">暂无可用车位</text>
      </view>
    </view>

    <view class="section">
      <view class="section-title">
        <text>我的预约</text>
        <text class="more" @click="goProfile">查看全部</text>
      </view>
      
      <view v-if="recentReservations.length > 0">
        <view v-for="res in recentReservations" :key="res.id" class="reservation-card card">
          <view class="flex-between">
            <text class="res-plate">{{ res.licensePlate }}</text>
            <text :class="'status-' + res.status">{{ getStatusText(res.status) }}</text>
          </view>
          <view class="mt-10">
            <text class="text-muted">费用: ¥{{ res.totalPrice }}</text>
          </view>
        </view>
      </view>
      
      <view v-else class="empty-state">
        <text class="empty-text">暂无预约记录</text>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/utils/api.js'

export default {
  data() {
    return {
      userInfo: {},
      availableSpots: [],
      recentReservations: []
    }
  },
  onLoad() {
    this.loadUserInfo()
    this.loadSpots()
  },
  onShow() {
    this.loadUserInfo()
    this.loadSpots()
  },
  onPullDownRefresh() {
    this.loadSpots()
    uni.stopPullDownRefresh()
  },
  methods: {
    async loadUserInfo() {
      const userId = uni.getStorageSync('userId')
      if (userId) {
        try {
          this.userInfo = await api.getUser(userId)
        } catch (e) {
          console.error('加载用户信息失败', e)
        }
      }
    },
    async loadSpots() {
      try {
        this.availableSpots = await api.getSpots()
        const userId = uni.getStorageSync('userId')
        if (userId) {
          this.recentReservations = await api.getUserReservations(userId)
          this.recentReservations = this.recentReservations.slice(0, 3)
        }
      } catch (e) {
        console.error('加载数据失败', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },
    goPublish() {
      uni.switchTab({ url: '/pages/publish/publish' })
    },
    goReserve() {
      uni.switchTab({ url: '/pages/reserve/reserve' })
    },
    goReserveDetail(spotId) {
      uni.navigateTo({ url: `/pages/reserve/reserve?spotId=${spotId}` })
    },
    goProfile() {
      uni.switchTab({ url: '/pages/profile/profile' })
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
    }
  }
}
</script>

<style scoped>
.header {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  padding: 40rpx 30rpx;
  border-radius: 0 0 24rpx 24rpx;
  margin-bottom: 20rpx;
}

.greeting {
  margin-bottom: 30rpx;
}

.hello {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  display: block;
}

.sub-text {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 10rpx;
  display: block;
}

.balance-card {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 16rpx;
  padding: 30rpx;
  text-align: center;
}

.balance-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  display: block;
}

.balance-amount {
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
  margin-top: 10rpx;
  display: block;
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30rpx;
}

.action-item {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx 40rpx;
  text-align: center;
  font-size: 24rpx;
  color: #333;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.action-icon {
  font-size: 48rpx;
  margin-bottom: 10rpx;
}

.section {
  margin-bottom: 30rpx;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 10rpx;
  margin-bottom: 20rpx;
}

.section-title text {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.refresh, .more {
  font-size: 24rpx;
  color: #1890ff;
}

.spot-card {
  margin-bottom: 20rpx;
}

.spot-number {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  display: block;
}

.spot-location {
  font-size: 24rpx;
  color: #999;
  margin-top: 5rpx;
  display: block;
}

.price-tag {
  background: #fff7e6;
  color: #fa8c16;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
}

.btn-sm {
  padding: 10rpx 24rpx;
  font-size: 24rpx;
}

.reservation-card {
  margin-bottom: 15rpx;
}

.res-plate {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.status-PENDING { color: #faad14; }
.status-CONFIRMED { color: #1890ff; }
.status-PAID { color: #52c41a; }
.status-CHECKED_IN { color: #722ed1; }
.status-COMPLETED { color: #999; }
.status-CANCELLED { color: #ff4d4f; }

.empty-state {
  text-align: center;
  padding: 60rpx 0;
  color: #999;
}

.empty-icon {
  font-size: 64rpx;
  display: block;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
}
</style>

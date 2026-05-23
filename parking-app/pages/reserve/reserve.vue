<template>
  <view class="container">
    <view class="card">
      <view class="section-title">
        <text>选择车位</text>
      </view>
      
      <view v-if="spots.length > 0">
        <view v-for="spot in spots" :key="spot.id" 
              :class="['spot-item', selectedSpot?.id === spot.id ? 'selected' : '']"
              @click="selectSpot(spot)">
          <view class="flex-between">
            <view>
              <text class="spot-number">{{ spot.spotNumber }}</text>
              <text class="spot-location">{{ spot.location }}</text>
            </view>
            <text class="price">¥{{ spot.pricePerHour }}/小时</text>
          </view>
        </view>
      </view>
      
      <view v-else class="empty-state">
        <text>暂无可预约车位</text>
      </view>
    </view>

    <view v-if="selectedSpot" class="card">
      <view class="section-title">
        <text>选择时段</text>
      </view>
      
      <view v-if="timeSlots.length > 0">
        <view v-for="slot in timeSlots" :key="slot.id" 
              :class="['slot-item', selectedSlots.includes(slot.id) ? 'selected' : '']"
              @click="toggleSlot(slot.id)">
          <view class="flex-between">
            <view>
              <text>{{ formatDateTime(slot.startTime) }}</text>
              <text class="text-muted"> - </text>
              <text>{{ formatDateTime(slot.endTime) }}</text>
            </view>
            <text class="price">¥{{ slot.price }}/时</text>
          </view>
        </view>
      </view>
      
      <view v-else class="empty-state">
        <text>该车位暂无空闲时段</text>
      </view>
    </view>

    <view v-if="selectedSlots.length > 0" class="card">
      <view class="section-title">
        <text>预约信息</text>
      </view>
      
      <view class="form-item">
        <text class="label">车牌号</text>
        <input v-model="licensePlate" placeholder="请输入车牌号" class="input" />
      </view>
      
      <view class="summary">
        <view class="flex-between">
          <text>已选时段</text>
          <text>{{ selectedSlots.length }} 个</text>
        </view>
        <view class="flex-between mt-10">
          <text>预估费用</text>
          <text class="price">¥{{ totalPrice.toFixed(2) }}</text>
        </view>
      </view>
      
      <view class="btn-primary mt-20" @click="submitReservation">
        提交预约
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/utils/api.js'

export default {
  data() {
    return {
      spots: [],
      selectedSpot: null,
      timeSlots: [],
      selectedSlots: [],
      licensePlate: ''
    }
  },
  computed: {
    totalPrice() {
      let total = 0
      this.timeSlots.forEach(slot => {
        if (this.selectedSlots.includes(slot.id)) {
          const start = new Date(slot.startTime)
          const end = new Date(slot.endTime)
          const hours = Math.max(1, Math.round((end - start) / (1000 * 60 * 60)))
          total += hours * (slot.price || 5.0)
        }
      })
      return total
    }
  },
  onLoad(options) {
    this.loadSpots()
    if (options.spotId) {
      this.loadTimeSlots(options.spotId)
    }
  },
  methods: {
    formatDateTime(dateStr) {
      if (!dateStr) return ''
      return dateStr.replace('T', ' ').substring(5, 16)
    },
    async loadSpots() {
      try {
        this.spots = await api.getSpots()
      } catch (e) {
        console.error('加载车位失败', e)
      }
    },
    async selectSpot(spot) {
      this.selectedSpot = spot
      this.selectedSlots = []
      this.timeSlots = []
      await this.loadTimeSlots(spot.id)
    },
    async loadTimeSlots(spotId) {
      try {
        this.timeSlots = await api.getTimeSlots(spotId)
        const spot = this.spots.find(s => s.id === spotId)
        if (spot) {
          this.selectedSpot = spot
        }
      } catch (e) {
        console.error('加载时段失败', e)
      }
    },
    toggleSlot(slotId) {
      const index = this.selectedSlots.indexOf(slotId)
      if (index > -1) {
        this.selectedSlots.splice(index, 1)
      } else {
        this.selectedSlots.push(slotId)
      }
    },
    async submitReservation() {
      if (!this.licensePlate) {
        uni.showToast({ title: '请输入车牌号', icon: 'none' })
        return
      }
      if (this.selectedSlots.length === 0) {
        uni.showToast({ title: '请选择时段', icon: 'none' })
        return
      }
      
      const userId = uni.getStorageSync('userId')
      if (!userId) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        return
      }
      
      try {
        const res = await api.createReservation({
          userId: userId,
          spotId: this.selectedSpot.id,
          licensePlate: this.licensePlate.toUpperCase(),
          timeSlotIds: this.selectedSlots
        })
        
        uni.showModal({
          title: '预约成功',
          content: `预约已创建！\n车牌号: ${this.licensePlate}\n费用: ¥${res.totalPrice}`,
          showCancel: false,
          success: () => {
            this.selectedSlots = []
            this.licensePlate = ''
            this.timeSlots = []
            this.loadTimeSlots(this.selectedSpot.id)
          }
        })
      } catch (e) {
        uni.showToast({ title: e.message || '预约失败', icon: 'none' })
      }
    }
  }
}
</script>

<style scoped>
.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.spot-item {
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 15rpx;
  background: #f9f9f9;
  border: 2rpx solid transparent;
}

.spot-item.selected {
  border-color: #1890ff;
  background: #e6f7ff;
}

.spot-number {
  font-size: 30rpx;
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

.price {
  color: #fa8c16;
  font-weight: bold;
}

.slot-item {
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 15rpx;
  background: #f9f9f9;
  border: 2rpx solid transparent;
}

.slot-item.selected {
  border-color: #52c41a;
  background: #f6ffed;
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

.summary {
  background: #f9f9f9;
  padding: 20rpx;
  border-radius: 12rpx;
  margin-top: 20rpx;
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

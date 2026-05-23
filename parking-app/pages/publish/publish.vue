<template>
  <view class="container">
    <view class="card">
      <view class="section-title">
        <text>我的车位</text>
        <view class="btn-primary btn-sm" @click="showAddSpot = true">+ 添加车位</view>
      </view>
      
      <view v-if="mySpots.length > 0">
        <view v-for="spot in mySpots" :key="spot.id" class="spot-item">
          <view class="flex-between">
            <view>
              <text class="spot-number">{{ spot.spotNumber }}</text>
              <text class="spot-location">{{ spot.location }}</text>
            </view>
            <text class="price">¥{{ spot.pricePerHour }}/时</text>
          </view>
          <view class="mt-10 flex">
            <view class="btn-primary btn-xs" @click="manageSlots(spot)">管理时段</view>
          </view>
        </view>
      </view>
      
      <view v-else class="empty-state">
        <text>暂无车位，请先添加</text>
      </view>
    </view>

    <view v-if="selectedSpot" class="card">
      <view class="section-title">
        <text>空闲时段 - {{ selectedSpot.spotNumber }}</text>
      </view>
      
      <view class="add-slot-form">
        <view class="form-item">
          <text class="label">开始时间</text>
          <picker mode="date" :value="startDate" @change="onStartDateChange">
            <view class="picker">{{ startDate }}</view>
          </picker>
          <picker mode="time" :value="startTime" @change="onStartTimeChange">
            <view class="picker">{{ startTime }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="label">结束时间</text>
          <picker mode="date" :value="endDate" @change="onEndDateChange">
            <view class="picker">{{ endDate }}</view>
          </picker>
          <picker mode="time" :value="endTime" @change="onEndTimeChange">
            <view class="picker">{{ endTime }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="label">价格/小时</text>
          <input v-model="price" type="digit" placeholder="5.00" class="input" />
        </view>
        <view class="btn-primary mt-20" @click="addTimeSlot">发布时段</view>
      </view>

      <view class="mt-30">
        <text class="section-subtitle">已发布的时段</text>
        <view v-if="timeSlots.length > 0">
          <view v-for="slot in timeSlots" :key="slot.id" class="slot-item">
            <view class="flex-between">
              <view>
                <text>{{ formatDateTime(slot.startTime) }}</text>
                <text class="text-muted"> 至 </text>
                <text>{{ formatDateTime(slot.endTime) }}</text>
              </view>
              <view class="flex">
                <text class="price">¥{{ slot.price }}/时</text>
                <view v-if="slot.available" class="btn-danger btn-xs ml-10" @click="deleteSlot(slot.id)">删除</view>
              </view>
            </view>
            <view class="mt-10">
              <text :class="slot.available ? 'status-available' : 'status-booked'">
                {{ slot.available ? '可预约' : '已预约' }}
              </text>
            </view>
          </view>
        </view>
        <view v-else class="empty-state">
          <text>暂无发布的时段</text>
        </view>
      </view>
    </view>

    <view v-if="showAddSpot" class="modal">
      <view class="modal-content card">
        <view class="section-title">
          <text>添加车位</text>
          <text class="close" @click="showAddSpot = false">×</text>
        </view>
        <view class="form-item">
          <text class="label">车位编号</text>
          <input v-model="newSpot.spotNumber" placeholder="如: A-001" class="input" />
        </view>
        <view class="form-item">
          <text class="label">位置描述</text>
          <input v-model="newSpot.location" placeholder="如: 1号楼地下车库" class="input" />
        </view>
        <view class="form-item">
          <text class="label">价格/小时</text>
          <input v-model="newSpot.pricePerHour" type="digit" placeholder="5.00" class="input" />
        </view>
        <view class="btn-primary mt-20" @click="addSpot">确认添加</view>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/utils/api.js'

export default {
  data() {
    return {
      mySpots: [],
      selectedSpot: null,
      timeSlots: [],
      showAddSpot: false,
      newSpot: {
        spotNumber: '',
        location: '',
        pricePerHour: '5.00'
      },
      startDate: '',
      startTime: '09:00',
      endDate: '',
      endTime: '18:00',
      price: ''
    }
  },
  onLoad() {
    this.initDates()
    this.loadMySpots()
  },
  onShow() {
    this.loadMySpots()
  },
  methods: {
    initDates() {
      const today = new Date()
      this.startDate = this.formatDate(today)
      this.endDate = this.formatDate(today)
    },
    formatDate(date) {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    formatDateTime(dateStr) {
      if (!dateStr) return ''
      return dateStr.replace('T', ' ').substring(0, 16)
    },
    async loadMySpots() {
      const userId = uni.getStorageSync('userId')
      if (!userId) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        return
      }
      try {
        this.mySpots = await api.getSpotsByOwner(userId)
      } catch (e) {
        console.error('加载车位失败', e)
      }
    },
    async addSpot() {
      const userId = uni.getStorageSync('userId')
      if (!this.newSpot.spotNumber || !this.newSpot.location) {
        uni.showToast({ title: '请填写完整信息', icon: 'none' })
        return
      }
      try {
        await api.createSpot({
          ...this.newSpot,
          ownerId: userId,
          pricePerHour: parseFloat(this.newSpot.pricePerHour) || 5.0
        })
        uni.showToast({ title: '添加成功', icon: 'success' })
        this.showAddSpot = false
        this.newSpot = { spotNumber: '', location: '', pricePerHour: '5.00' }
        this.loadMySpots()
      } catch (e) {
        uni.showToast({ title: '添加失败', icon: 'none' })
      }
    },
    async manageSlots(spot) {
      this.selectedSpot = spot
      this.price = String(spot.pricePerHour || '5.00')
      try {
        this.timeSlots = await api.getTimeSlots(spot.id)
      } catch (e) {
        console.error('加载时段失败', e)
      }
    },
    onStartDateChange(e) {
      this.startDate = e.detail.value
    },
    onStartTimeChange(e) {
      this.startTime = e.detail.value
    },
    onEndDateChange(e) {
      this.endDate = e.detail.value
    },
    onEndTimeChange(e) {
      this.endTime = e.detail.value
    },
    async addTimeSlot() {
      if (!this.selectedSpot) return
      
      const start = `${this.startDate}T${this.startTime}:00`
      const end = `${this.endDate}T${this.endTime}:00`
      
      if (new Date(start) >= new Date(end)) {
        uni.showToast({ title: '结束时间必须晚于开始时间', icon: 'none' })
        return
      }
      
      try {
        await api.addTimeSlot(this.selectedSpot.id, {
          startTime: start,
          endTime: end,
          price: parseFloat(this.price) || null
        })
        uni.showToast({ title: '发布成功', icon: 'success' })
        this.manageSlots(this.selectedSpot)
      } catch (e) {
        uni.showToast({ title: '发布失败', icon: 'none' })
      }
    },
    async deleteSlot(slotId) {
      try {
        await api.deleteTimeSlot(slotId)
        uni.showToast({ title: '删除成功', icon: 'success' })
        this.manageSlots(this.selectedSpot)
      } catch (e) {
        uni.showToast({ title: '删除失败', icon: 'none' })
      }
    }
  }
}
</script>

<style scoped>
.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title text {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.section-subtitle {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 20rpx;
  display: block;
}

.spot-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.spot-item:last-child {
  border-bottom: none;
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

.picker {
  background: #f5f5f5;
  border-radius: 8rpx;
  padding: 20rpx;
  font-size: 28rpx;
  margin-right: 10rpx;
  display: inline-block;
}

.slot-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.slot-item:last-child {
  border-bottom: none;
}

.status-available {
  color: #52c41a;
  font-size: 24rpx;
}

.status-booked {
  color: #ff4d4f;
  font-size: 24rpx;
}

.btn-xs {
  padding: 8rpx 16rpx;
  font-size: 22rpx;
}

.btn-sm {
  padding: 10rpx 20rpx;
  font-size: 24rpx;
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

.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.modal-content {
  width: 90%;
  max-width: 600rpx;
}

.close {
  font-size: 40rpx;
  color: #999;
  padding: 0 10rpx;
}
</style>

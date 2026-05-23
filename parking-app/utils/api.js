const BASE_URL = 'http://localhost:8080'
const USER_TOKEN_HEADER = 'X-User-Token'

export const request = (options) => {
  return new Promise((resolve, reject) => {
    const header = {
      'Content-Type': 'application/json',
      ...options.header
    }

    const userToken = uni.getStorageSync('userToken')
    if (userToken && !options.withoutToken) {
      header[USER_TOKEN_HEADER] = userToken
    }

    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header,
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(res.data)
        } else if (res.statusCode === 401 || res.statusCode === 403) {
          uni.removeStorageSync('userId')
          uni.removeStorageSync('userToken')
          uni.showToast({ title: '请重新登录', icon: 'none' })
          reject(res.data)
        } else {
          reject(res.data)
        }
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}

export const api = {
  login: (data) => request({ 
    url: '/api/users/login', 
    method: 'POST', 
    data,
    withoutToken: true 
  }),
  
  getUser: (id) => request({ url: `/api/users/${id}` }),
  
  recharge: (id, amount) => request({ 
    url: `/api/users/${id}/recharge`, 
    method: 'POST', 
    data: { amount } 
  }),
  
  getSpots: () => request({ url: '/api/spots' }),
  
  getSpotsByOwner: (ownerId) => request({ url: `/api/spots/owner/${ownerId}` }),
  
  createSpot: (data) => request({ url: '/api/spots', method: 'POST', data }),
  
  getTimeSlots: (spotId) => request({ url: `/api/spots/${spotId}/slots` }),
  
  searchTimeSlots: (spotId, start, end) => request({ 
    url: `/api/spots/${spotId}/slots/search?start=${start}&end=${end}` 
  }),
  
  addTimeSlot: (spotId, data) => request({ 
    url: `/api/spots/${spotId}/slots`, 
    method: 'POST', 
    data 
  }),
  
  deleteTimeSlot: (slotId) => request({ 
    url: `/api/spots/slots/${slotId}`, 
    method: 'DELETE' 
  }),
  
  createReservation: (data) => request({ 
    url: '/api/reservations', 
    method: 'POST', 
    data 
  }),
  
  getReservation: (id) => request({ url: `/api/reservations/${id}` }),
  
  getUserReservations: (userId) => request({ url: `/api/reservations/user/${userId}` }),
  
  confirmReservation: (id) => request({ 
    url: `/api/reservations/${id}/confirm`, 
    method: 'POST' 
  }),
  
  payReservation: (id) => request({ 
    url: `/api/reservations/${id}/pay`, 
    method: 'POST' 
  }),
  
  cancelReservation: (id) => request({ 
    url: `/api/reservations/${id}/cancel`, 
    method: 'POST' 
  }),
  
  verifyGate: (licensePlate) => request({ 
    url: '/api/gate/verify', 
    method: 'POST', 
    data: { licensePlate } 
  })
}

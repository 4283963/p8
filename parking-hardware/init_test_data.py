import requests
import json
from datetime import datetime, timedelta

BASE_URL = "http://localhost:8080"
HARDWARE_API_KEY = "PARKING_HARDWARE_2024_SECURE_KEY"
HARDWARE_HEADER = "X-Hardware-Api-Key"
USER_TOKEN_HEADER = "X-User-Token"

user_tokens = {}


def api_post(url, json_data, headers=None):
    """统一的 POST 请求"""
    if headers is None:
        headers = {}
    headers["Content-Type"] = "application/json"
    return requests.post(url, json=json_data, headers=headers)


def api_get(url, headers=None):
    """统一的 GET 请求"""
    if headers is None:
        headers = {}
    return requests.get(url, headers=headers)


def init_test_data():
    """初始化测试数据"""
    
    print("=" * 60)
    print("  初始化测试数据")
    print("=" * 60)
    
    try:
        print("\n[1] 创建测试用户...")
        users = [
            {
                "openId": "test_user_001",
                "nickname": "张先生",
                "phone": "13800138001",
                "building": "1号楼",
                "unit": "2单元",
                "room": "301"
            },
            {
                "openId": "test_user_002",
                "nickname": "李女士",
                "phone": "13800138002",
                "building": "3号楼",
                "unit": "1单元",
                "room": "502"
            }
        ]
        
        user_ids = []
        for user in users:
            response = api_post(f"{BASE_URL}/api/users/login", user)
            if response.status_code == 200:
                user_data = response.json()
                user_ids.append(user_data["id"])
                user_tokens[user_data["id"]] = f"user_token_{user_data['id']}"
                print(f"  ✓ 用户: {user_data['nickname']} (ID: {user_data['id']})")
            else:
                print(f"  ✗ 创建用户失败: {user['nickname']}")
        
        if len(user_ids) < 2:
            print("[错误] 用户创建失败，无法继续")
            return
        
        owner_id = user_ids[0]
        owner_headers = {USER_TOKEN_HEADER: user_tokens[owner_id]}
        
        print(f"\n[2] 为用户创建车位 (业主ID: {owner_id})...")
        spots = [
            {"spotNumber": "A-001", "location": "1号楼地下车库-01", "ownerId": owner_id, "pricePerHour": 5.0},
            {"spotNumber": "A-002", "location": "1号楼地下车库-02", "ownerId": owner_id, "pricePerHour": 6.0},
            {"spotNumber": "B-001", "location": "3号楼地下车库-01", "ownerId": user_ids[1], "pricePerHour": 5.0}
        ]
        
        spot_ids = []
        for spot in spots:
            response = api_post(f"{BASE_URL}/api/spots", spot, owner_headers)
            if response.status_code == 200:
                spot_data = response.json()
                spot_ids.append(spot_data["id"])
                print(f"  ✓ 车位: {spot_data['spotNumber']} (ID: {spot_data['id']})")
            else:
                print(f"  ✗ 创建车位失败: {spot['spotNumber']} - {response.text}")
        
        if len(spot_ids) < 2:
            print("[错误] 车位创建失败，无法继续")
            return
        
        print(f"\n[3] 为车位添加空闲时段...")
        now = datetime.now()
        today_start = now.replace(hour=9, minute=0, second=0, microsecond=0)
        
        for i, spot_id in enumerate(spot_ids[:2]):
            slots = [
                {
                    "startTime": (today_start + timedelta(hours=i*2)).strftime("%Y-%m-%dT%H:%M:%S"),
                    "endTime": (today_start + timedelta(hours=i*2+2)).strftime("%Y-%m-%dT%H:%M:%S"),
                    "price": 5.0
                },
                {
                    "startTime": (today_start + timedelta(hours=i*2+2)).strftime("%Y-%m-%dT%H:%M:%S"),
                    "endTime": (today_start + timedelta(hours=i*2+4)).strftime("%Y-%m-%dT%H:%M:%S"),
                    "price": 5.0
                }
            ]
            
            for slot in slots:
                response = api_post(f"{BASE_URL}/api/spots/{spot_id}/slots", slot, owner_headers)
                if response.status_code == 200:
                    print(f"  ✓ 时段: {slot['startTime']} - {slot['endTime']}")
                else:
                    print(f"  ✗ 时段创建失败: {response.text}")
        
        print(f"\n[4] 为用户充值...")
        for user_id in user_ids:
            headers = {USER_TOKEN_HEADER: user_tokens[user_id]}
            response = api_post(f"{BASE_URL}/api/users/{user_id}/recharge", {"amount": 200.0}, headers)
            if response.status_code == 200:
                user_data = response.json()
                print(f"  ✓ 用户 {user_id} 余额: ¥{user_data['balance']}")
            else:
                print(f"  ✗ 用户 {user_id} 充值失败: {response.text}")
        
        print(f"\n[5] 创建测试预约...")
        visitor_id = user_ids[1]
        visitor_headers = {USER_TOKEN_HEADER: user_tokens[visitor_id]}
        
        reservation = {
            "userId": visitor_id,
            "spotId": spot_ids[0],
            "licensePlate": "京A12345",
            "timeSlotIds": []
        }
        
        response = api_get(f"{BASE_URL}/api/spots/{spot_ids[0]}/slots", owner_headers)
        if response.status_code == 200:
            slots = response.json()
            if slots:
                reservation["timeSlotIds"] = [slots[0]["id"]]
                
                response = api_post(f"{BASE_URL}/api/reservations", reservation, visitor_headers)
                if response.status_code == 200:
                    res_data = response.json()
                    print(f"  ✓ 预约创建成功 (ID: {res_data['id']})")
                    print(f"    车牌号: {res_data['licensePlate']}")
                    print(f"    状态: {res_data['status']}")
                    print(f"    费用: ¥{res_data['totalPrice']}")
                    
                    print(f"\n[6] 确认并支付预约...")
                    api_post(f"{BASE_URL}/api/reservations/{res_data['id']}/confirm", {}, visitor_headers)
                    pay_response = api_post(f"{BASE_URL}/api/reservations/{res_data['id']}/pay", {}, visitor_headers)
                    if pay_response.status_code == 200:
                        print(f"  ✓ 预约已支付，状态: {pay_response.json()['status']}")
                        print(f"\n  🎉 测试数据初始化完成！")
                        print(f"  💡 现在可以运行 gate_controller.py 测试闸机开闸")
                        print(f"  💡 使用车牌号 '京A12345' 测试开闸功能")
                else:
                    print(f"  ✗ 预约创建失败: {response.text}")
            else:
                print("  ✗ 没有可用的时段")
        else:
            print(f"  ✗ 获取时段失败: {response.text}")

    except requests.exceptions.ConnectionError:
        print("\n[错误] 无法连接到后端服务")
        print("  请确保 parking-server 已启动并运行在 http://localhost:8080")
    except Exception as e:
        print(f"\n[错误] 初始化失败: {e}")
        import traceback
        traceback.print_exc()


if __name__ == "__main__":
    init_test_data()

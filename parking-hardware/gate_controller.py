import requests
import time
import random
import string
from datetime import datetime

BASE_URL = "http://localhost:8080"
HARDWARE_API_KEY = "PARKING_HARDWARE_2024_SECURE_KEY"
HARDWARE_HEADER = "X-Hardware-Api-Key"


class LicensePlateRecognizer:
    """模拟车牌识别器"""
    
    def __init__(self):
        self.plates = [
            "京A12345", "京B67890", "沪C11111", "粤D22222",
            "川E33333", "浙F44444", "苏G55555", "鲁H66666"
        ]
    
    def recognize(self):
        """模拟识别车牌"""
        time.sleep(1)
        return random.choice(self.plates)
    
    def recognize_manual(self, plate):
        """手动输入车牌"""
        return plate


class GateController:
    """闸机控制器"""
    
    def __init__(self):
        self.is_open = False
        self.recognizer = LicensePlateRecognizer()
    
    def open_gate(self, plate, action_type="ENTRY"):
        """开闸"""
        self.is_open = True
        now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        
        print("\n" + "=" * 60)
        print(f"  闸机状态: 已开启")
        print(f"  车牌号: {plate}")
        print(f"  类型: {'入场' if action_type == 'ENTRY' else '出场'}")
        print(f"  时间: {now}")
        print("=" * 60)
        print()
        
        return True
    
    def close_gate(self):
        """关闸"""
        if self.is_open:
            time.sleep(2)
            self.is_open = False
            print("闸机已关闭\n")
    
    def deny_entry(self, plate, message):
        """拒绝进入"""
        print("\n" + "!" * 60)
        print(f"  拒绝通行")
        print(f"  车牌号: {plate}")
        print(f"  原因: {message}")
        print("!" * 60)
        print()


class ParkingHardwareSystem:
    """小区闸机硬件系统"""
    
    def __init__(self):
        self.gate = GateController()
        self.api_url = f"{BASE_URL}/api/gate/verify"
        self.blacklist_url = f"{BASE_URL}/api/gate/blacklist"
        self.pay_url = f"{BASE_URL}/api/gate/blacklist"
    
    def get_headers(self):
        """获取请求头"""
        return {
            "Content-Type": "application/json",
            HARDWARE_HEADER: HARDWARE_API_KEY
        }
    
    def check_health(self):
        """检查后端服务状态"""
        try:
            response = requests.get(
                f"{BASE_URL}/api/gate/health",
                headers={HARDWARE_HEADER: HARDWARE_API_KEY},
                timeout=5
            )
            return response.status_code == 200
        except requests.exceptions.RequestException:
            return False
    
    def check_blacklist(self, license_plate):
        """查询车辆是否在黑名单中"""
        try:
            response = requests.get(
                f"{self.blacklist_url}/{license_plate}",
                headers=self.get_headers(),
                timeout=10
            )
            
            if response.status_code == 200:
                result = response.json()
                if result.get("blacklisted", False):
                    print(f"\n[黑名单] 车辆 {license_plate} 在黑名单中!")
                    print(f"[黑名单] 未缴罚款: ¥{result.get('unpaidPenalty', 0):.2f}")
                    print(f"[黑名单] 原因: {result.get('reason', '未知')}")
                    return True, result
                else:
                    print(f"[黑名单] 车辆 {license_plate} 不在黑名单中")
                    return False, result
            return False, None
            
        except Exception as e:
            print(f"[黑名单] 查询失败: {e}")
            return False, None
    
    def pay_penalty(self, license_plate, amount):
        """缴纳罚款"""
        try:
            response = requests.post(
                f"{self.pay_url}/{license_plate}/pay",
                json={"amount": amount},
                headers=self.get_headers(),
                timeout=10
            )
            
            if response.status_code == 200:
                result = response.json()
                if result.get("success", False):
                    print(f"\n[缴费] 罚款缴纳成功!")
                    print(f"[缴费] {result.get('message', '')}")
                    return True
                else:
                    print(f"\n[缴费] 缴费失败: {result.get('message', '未知错误')}")
                    return False
            return False
            
        except Exception as e:
            print(f"[缴费] 请求失败: {e}")
            return False
    
    def verify_and_open(self, license_plate):
        """验证车牌并开闸"""
        print(f"\n[识别] 检测到车辆，正在识别车牌...")
        print(f"[识别] 识别到车牌号: {license_plate}")
        
        is_blacklisted, blacklist_info = self.check_blacklist(license_plate)
        
        if is_blacklisted:
            unpaid = blacklist_info.get('unpaidPenalty', 0)
            self.gate.deny_entry(
                license_plate, 
                f"该车辆在黑名单中，请先缴纳罚款 ¥{unpaid:.2f}"
            )
            
            choice = input("是否立即缴纳罚款？(y/n): ").strip().lower()
            if choice == 'y':
                try:
                    amount = float(input(f"请输入支付金额 (需 >= ¥{unpaid:.2f}): "))
                    if amount >= unpaid:
                        self.pay_penalty(license_plate, amount)
                    else:
                        print("[缴费] 金额不足，无法完成缴费")
                except ValueError:
                    print("[缴费] 请输入有效金额")
            return False
        
        print(f"[验证] 正在向后端验证预约信息...")
        
        try:
            response = requests.post(
                self.api_url,
                json={"licensePlate": license_plate},
                headers=self.get_headers(),
                timeout=10
            )
            
            if response.status_code == 200:
                result = response.json()
                action = result.get("action")
                message = result.get("message")
                action_type = result.get("type", "ENTRY")
                
                print(f"[验证] 后端返回: {message}")
                
                if action == "OPEN_GATE":
                    self.gate.open_gate(license_plate, action_type)
                    self.gate.close_gate()
                    return True
                else:
                    self.gate.deny_entry(license_plate, message)
                    return False
            else:
                print(f"[错误] 验证请求失败: HTTP {response.status_code}")
                return False
                
        except requests.exceptions.ConnectionError:
            print("[错误] 无法连接到后端服务，请确保 parking-server 已启动")
            return False
        except requests.exceptions.Timeout:
            print("[错误] 验证请求超时")
            return False
        except Exception as e:
            print(f"[错误] 验证异常: {e}")
            return False
    
    def run_demo(self):
        """运行演示模式"""
        print("""
╔══════════════════════════════════════════════════════════════╗
║          老旧小区车位共享系统 - 闸机控制程序                  ║
╠══════════════════════════════════════════════════════════════╣
║  模拟小区大门闸机，识别车牌并验证后自动开闸                    ║
║  支持黑名单检测和罚款缴纳功能                                  ║
╚══════════════════════════════════════════════════════════════╝
        """)
        
        if not self.check_health():
            print("[警告] 后端服务未连接，请启动 parking-server")
            print("[提示] 本程序仍可运行，但验证会失败\n")
        
        while True:
            print("-" * 50)
            print("请选择操作:")
            print("  1. 自动识别车辆 (随机车牌)")
            print("  2. 手动输入车牌")
            print("  3. 连续模拟 (每3秒一辆)")
            print("  4. 查询黑名单")
            print("  5. 缴纳罚款")
            print("  6. 退出")
            print("-" * 50)
            
            choice = input("请输入选项 (1-6): ").strip()
            
            if choice == "1":
                plate = self.gate.recognizer.recognize()
                self.verify_and_open(plate)
                
            elif choice == "2":
                plate = input("请输入车牌号: ").strip().upper()
                if plate:
                    self.verify_and_open(plate)
                else:
                    print("[错误] 车牌号不能为空")
                    
            elif choice == "3":
                count = input("请输入模拟次数 (默认5): ").strip()
                count = int(count) if count.isdigit() and int(count) > 0 else 5
                
                print(f"\n开始连续模拟 {count} 辆车...")
                for i in range(count):
                    print(f"\n--- 第 {i + 1}/{count} 辆车 ---")
                    plate = self.gate.recognizer.recognize()
                    self.verify_and_open(plate)
                    if i < count - 1:
                        time.sleep(3)
                        
            elif choice == "4":
                plate = input("请输入要查询的车牌号: ").strip().upper()
                if plate:
                    self.check_blacklist(plate)
                else:
                    print("[错误] 车牌号不能为空")
                    
            elif choice == "5":
                plate = input("请输入车牌号: ").strip().upper()
                if plate:
                    is_blacklisted, info = self.check_blacklist(plate)
                    if is_blacklisted:
                        unpaid = info.get('unpaidPenalty', 0)
                        try:
                            amount = float(input(f"请输入支付金额 (需 >= ¥{unpaid:.2f}): "))
                            self.pay_penalty(plate, amount)
                        except ValueError:
                            print("[缴费] 请输入有效金额")
                    else:
                        print("[缴费] 该车辆不在黑名单中")
                else:
                    print("[错误] 车牌号不能为空")
                    
            elif choice == "6":
                print("\n感谢使用，再见！")
                break
                
            else:
                print("[错误] 无效选项，请输入 1-6")


def main():
    system = ParkingHardwareSystem()
    system.run_demo()


if __name__ == "__main__":
    main()

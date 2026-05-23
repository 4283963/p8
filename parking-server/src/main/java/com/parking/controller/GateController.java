package com.parking.controller;

import com.parking.service.GateService;
import com.parking.service.OvertimeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/gate")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class GateController {

    private final GateService gateService;
    private final OvertimeService overtimeService;

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyAndOpenGate(@RequestBody Map<String, String> request) {
        String licensePlate = request.get("licensePlate");
        log.info("收到闸机验证请求 - 车牌: {}", licensePlate);
        
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "action", "DENY",
                "message", "车牌号不能为空"
            ));
        }
        
        Map<String, Object> result = gateService.verifyAndOpenGate(licensePlate.trim().toUpperCase());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/blacklist/{licensePlate}")
    public ResponseEntity<Map<String, Object>> checkBlacklist(@PathVariable String licensePlate) {
        log.info("黑名单查询请求 - 车牌: {}", licensePlate);
        Map<String, Object> result = gateService.checkBlacklist(licensePlate);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/blacklist/{licensePlate}/pay")
    public ResponseEntity<Map<String, Object>> payPenalty(
            @PathVariable String licensePlate,
            @RequestBody Map<String, Double> request) {
        Double amount = request.get("amount");
        log.info("缴纳罚款请求 - 车牌: {}, 金额: ¥{}", licensePlate, amount);
        
        if (amount == null || amount <= 0) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "支付金额必须大于0"
            ));
        }
        
        boolean success = overtimeService.payPenalty(licensePlate, amount);
        
        if (success) {
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "罚款已缴纳，车辆已从黑名单移除"
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "支付失败，请检查支付金额是否足够"
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}

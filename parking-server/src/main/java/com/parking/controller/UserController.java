package com.parking.controller;

import com.parking.dto.UserDTO;
import com.parking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<UserDTO> login(@RequestBody Map<String, String> request) {
        String openId = request.get("openId");
        String nickname = request.get("nickname");
        String phone = request.get("phone");
        String building = request.get("building");
        String unit = request.get("unit");
        String room = request.get("room");

        return ResponseEntity.ok(userService.login(openId, nickname, phone, building, unit, room));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("/{id}/recharge")
    public ResponseEntity<UserDTO> recharge(@PathVariable Long id, @RequestBody Map<String, Double> request) {
        Double amount = request.get("amount");
        return ResponseEntity.ok(userService.updateBalance(id, amount));
    }
}

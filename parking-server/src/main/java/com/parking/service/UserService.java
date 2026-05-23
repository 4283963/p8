package com.parking.service;

import com.parking.dto.UserDTO;
import com.parking.entity.User;
import com.parking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserDTO login(String openId, String nickname, String phone, 
                         String building, String unit, String room) {
        return userRepository.findByOpenId(openId)
                .map(user -> {
                    user.setNickname(nickname);
                    user.setPhone(phone);
                    return toDTO(userRepository.save(user));
                })
                .orElseGet(() -> {
                    User user = User.builder()
                            .openId(openId)
                            .nickname(nickname)
                            .phone(phone)
                            .building(building)
                            .unit(unit)
                            .room(room)
                            .balance(0.0)
                            .build();
                    return toDTO(userRepository.save(user));
                });
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    @Transactional
    public UserDTO updateBalance(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setBalance(user.getBalance() + amount);
        return toDTO(userRepository.save(user));
    }

    private UserDTO toDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .openId(user.getOpenId())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .building(user.getBuilding())
                .unit(user.getUnit())
                .room(user.getRoom())
                .balance(user.getBalance())
                .build();
    }
}

package com.parking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String openId;
    private String nickname;
    private String phone;
    private String building;
    private String unit;
    private String room;
    private Double balance;
}

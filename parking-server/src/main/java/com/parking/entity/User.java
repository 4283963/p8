package com.parking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String openId;

    @Column(nullable = false)
    private String nickname;

    @Column
    private String phone;

    @Column(nullable = false)
    private String building;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false)
    private String room;

    @Column(nullable = false, columnDefinition = "double precision default 0")
    private Double balance;
}

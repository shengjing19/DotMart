package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 用户地址实体类
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
@Data
@Entity
@Table(name = "user_addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "recipient_name")
    private String name;

    @Column(name = "street_address")
    private String street;

    private String city;
    private String district;
    private String state;

    @Column(name = "zip_code")
    private String zip;

    private String phone;
    private String label;

    // 防止 Jackson 序列化时丢掉 "is"
    @JsonProperty("isDefault")
    @Column(name = "is_default")
    private Boolean isDefault = false;
}
package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 银行卡实体类
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
@Data
@Entity
@Table(name = "user_payments")
public class PaymentCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @Column(name = "full_card_number")
    private String fullCardNumber;

    @Column(name = "card_number")
    private String last4; // 显示银行卡后四位

    @Column(name = "personal_id")
    private String personalId;

    @Column(name = "card_holder_name")
    private String name; // 持卡人姓名

    @Column(name = "expiry_date")
    private String expiry;

    @Column(name = "card_type")
    private String cardType = "UnionPay";

    @JsonProperty("isDefault")
    @Column(name = "is_default")
    private Boolean isDefault = false;
}
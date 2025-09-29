package com.example.bankcards.entity;

import com.example.bankcards.security.CardNumberAttributeConverter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Builder
@Table(name = "cards")
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Convert(converter = CardNumberAttributeConverter.class)
    @Column(nullable = false, unique = true)
    private String cardNumber;

    @Column(name = "last4", length = 4, nullable = false)
    private String last4;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User owner;

    @Column(nullable = false)
    private LocalDate expirationDate;

    @Enumerated(EnumType.STRING)
    private CardStatus status;


    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (cardNumber != null && !cardNumber.isEmpty()) {
            String plain =  cardNumber;
            String digits = plain.replaceAll("\\D", "");
            if (digits.length() >= 4) {
                this.last4 = digits.substring(digits.length() - 4);
            } else {
                this.last4 = digits;
            }
        }
        if (this.balance == null) this.balance = BigDecimal.ZERO;
        if (this.status == null) this.status = CardStatus.ACTIVE;
    }

    public String getMaskedCardNumber() {
        if (this.cardNumber == null) return "";
        String digits = this.cardNumber.replaceAll("\\D", "");
        if (digits.length() < 4) return "****";
        String last =  digits.substring(digits.length() - 4);
        return "**** **** **** " + last;
    }

}

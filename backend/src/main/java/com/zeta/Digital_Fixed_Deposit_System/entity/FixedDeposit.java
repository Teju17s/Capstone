package com.zeta.Digital_Fixed_Deposit_System.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "fixed_deposit")
public class FixedDeposit implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @NotNull
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private FixedDepositStatus status;

    @Column(name = "accrued_interest", precision = 19, scale = 2)
    private BigDecimal accruedInterest;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // ✅ New field: scheme
    @NotNull
    @Column(name = "scheme", nullable = false, length = 64)
    private String scheme;

    public FixedDeposit() {}

    // Getters and setters
    public Long getId() {
        return id;
    }

    public FixedDeposit setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getUserId() {
        return userId;
    }

    public FixedDeposit setUserId(Long userId) {
        this.userId = userId;
        return this;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public FixedDeposit setAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public FixedDeposit setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
        return this;
    }

    public Integer getTenureMonths() {
        return tenureMonths;
    }

    public FixedDeposit setTenureMonths(Integer tenureMonths) {
        this.tenureMonths = tenureMonths;
        return this;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public FixedDeposit setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        return this;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public FixedDeposit setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
        return this;
    }

    public FixedDepositStatus getStatus() {
        return status;
    }

    public FixedDeposit setStatus(FixedDepositStatus status) {
        this.status = status;
        return this;
    }

    public BigDecimal getAccruedInterest() {
        return accruedInterest;
    }

    public FixedDeposit setAccruedInterest(BigDecimal accruedInterest) {
        this.accruedInterest = accruedInterest;
        return this;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public FixedDeposit setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    // ✅ Getter and setter for scheme
    public String getScheme() {
        return scheme;
    }

    public FixedDeposit setScheme(String scheme) {
        this.scheme = scheme;
        return this;
    }

    @PrePersist
    protected void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.maturityDate == null && this.startDate != null && this.tenureMonths != null) {
            this.maturityDate = this.startDate.plusMonths(this.tenureMonths);
        }
        if (this.accruedInterest == null) {
            this.accruedInterest = BigDecimal.ZERO;
        }
        if (this.status == null) {
            this.status = FixedDepositStatus.ACTIVE;
        }
    }

    @Transient
    public BigDecimal getMaturityValue() {
        if (amount == null || interestRate == null || tenureMonths == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal months = BigDecimal.valueOf(tenureMonths);
        BigDecimal rateFraction = interestRate.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP);
        BigDecimal interest = amount
                .multiply(rateFraction)
                .multiply(months)
                .divide(BigDecimal.valueOf(12), 8, RoundingMode.HALF_UP);

        return amount.add(interest).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FixedDeposit)) return false;
        FixedDeposit that = (FixedDeposit) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "FixedDeposit{" +
                "id=" + id +
                ", userId=" + userId +
                ", amount=" + amount +
                ", interestRate=" + interestRate +
                ", tenureMonths=" + tenureMonths +
                ", startDate=" + startDate +
                ", maturityDate=" + maturityDate +
                ", status=" + status +
                ", accruedInterest=" + accruedInterest +
                ", createdAt=" + createdAt +
                ", scheme='" + scheme + '\'' + // ✅ Include in toString
                '}';
    }
}

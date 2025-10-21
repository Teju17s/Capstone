package com.zeta.Digital_Fixed_Deposit_System.service;
import com.zeta.Digital_Fixed_Deposit_System.dto.BookFdRequest;
import com.zeta.Digital_Fixed_Deposit_System.entity.FixedDeposit;
import com.zeta.Digital_Fixed_Deposit_System.entity.FixedDepositStatus;
import com.zeta.Digital_Fixed_Deposit_System.repository.FixedDepositRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
@Service
public class FixedDepositService {
    private final FixedDepositRepository repo;
    public FixedDepositService(FixedDepositRepository repo){this.repo = repo;}
    public FixedDeposit bookFd(BookFdRequest req){
        FixedDeposit fd = new FixedDeposit();
        fd.setUserId(req.userId);
        fd.setAmount(req.amount);
        BigDecimal rate = getRateForScheme(req.scheme);
        fd.setInterestRate(rate);
        fd.setScheme(req.scheme);


        fd.setTenureMonths(req.tenureMonths);
        LocalDate start = LocalDate.now();
        fd.setStartDate(start);
        LocalDate maturity = start.plusMonths(req.tenureMonths);
        fd.setMaturityDate(maturity);
        //fd.setStatus("ACTIVE");
        fd.setStatus(FixedDepositStatus.ACTIVE);
        fd.setCreatedAt(LocalDateTime.now());
        BigDecimal accrued = calculateAccrued(fd);
        fd.setAccruedInterest(accrued);
        return repo.save(fd);
    }
    public List<FixedDeposit> getByUser(Long userId){
        return repo.findByUserId(userId);
    }
    private BigDecimal getRateForScheme(String scheme){
        switch(scheme){
            case "Regular Saver": return BigDecimal.valueOf(6.5);
            case "Premium Saver": return BigDecimal.valueOf(7.0);
            case "Longterm Growth": return BigDecimal.valueOf(7.5);
            case "Tax Saver": return BigDecimal.valueOf(7.2);
            default: return BigDecimal.valueOf(6.5);
        }
    }
    public BigDecimal calculateAccrued(FixedDeposit fd){
        LocalDate start = fd.getStartDate() == null ? LocalDate.now() : fd.getStartDate();
        LocalDate today = LocalDate.now();
        long days = ChronoUnit.DAYS.between(start, today);
        BigDecimal principal = fd.getAmount();
        BigDecimal annualRate = fd.getInterestRate().divide(BigDecimal.valueOf(100));
        BigDecimal accrued = principal.multiply(annualRate).multiply(BigDecimal.valueOf(days)).divide(BigDecimal.valueOf(365), 2, BigDecimal.ROUND_HALF_UP);
        return accrued;
    }
}

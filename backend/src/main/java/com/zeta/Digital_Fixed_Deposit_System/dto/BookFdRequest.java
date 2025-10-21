//package com.zeta.Digital_Fixed_Deposit_System.dto;
//import java.math.BigDecimal;
//public class BookFdRequest {
//    public Long userId;
//    public BigDecimal amount;
//    public String scheme;
//    public Integer tenureMonths;
//}




package com.zeta.Digital_Fixed_Deposit_System.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookFdRequest {
    public Long userId;
    public BigDecimal amount;
    public String scheme;
    public Integer tenureMonths;
    public BigDecimal interestRate;
    public LocalDate startDate;
    public LocalDate maturityDate;
}

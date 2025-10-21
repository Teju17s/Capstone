package com.zeta.Digital_Fixed_Deposit_System.controller;

import com.zeta.Digital_Fixed_Deposit_System.dto.BookFdRequest;
import com.zeta.Digital_Fixed_Deposit_System.entity.FixedDeposit;
import com.zeta.Digital_Fixed_Deposit_System.service.FixedDepositService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fd")
// @CrossOrigin removed
public class FixedDepositController {

    private final FixedDepositService service;

    public FixedDepositController(FixedDepositService service) {
        this.service = service;
    }

    @PostMapping("/book")
    public ResponseEntity<FixedDeposit> book(@RequestBody BookFdRequest req) {
        if (req.amount == null || req.amount.doubleValue() < 1000)
            return ResponseEntity.badRequest().build();
        FixedDeposit fd = service.bookFd(req);
        return ResponseEntity.ok(fd);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FixedDeposit>> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getByUser(userId));
    }
}

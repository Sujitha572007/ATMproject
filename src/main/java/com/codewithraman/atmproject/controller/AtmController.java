package com.codewithraman.atmproject.controller;

import com.codewithraman.atmproject.dto.OtpRequest;
import com.codewithraman.atmproject.dto.WithdrawRequest;
import com.codewithraman.atmproject.service.AtmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/atm")
public class AtmController {

    private static final Logger logger = LoggerFactory.getLogger(AtmController.class);

    private final AtmService atmService;

    public AtmController(AtmService atmService) {
        this.atmService = atmService;
    }

    // 1) Send OTP for high-value withdrawal
    @PostMapping("/otp/send")
    public ResponseEntity<Map<String, String>> sendOtp(@RequestBody OtpRequest req) {
        logger.info("Sending OTP for account: {}", req.getAccountNumber());
        try {
            atmService.sendOtpForHighAmount(req.getAccountNumber(), req.getAmount());
            return ResponseEntity.ok(Map.of("message", "OTP sent"));
        } catch (ResponseStatusException ex) {
            logger.error("Failed to send OTP: {}", ex.getMessage(), ex);
            throw ex;  // rethrow to let Spring handle it
        } catch (Exception ex) {
            logger.error("Internal error while sending OTP", ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");
        }
    }

    // 2) Withdraw
    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, Object>> withdraw(@RequestBody WithdrawRequest req) {
        logger.info("Withdrawal requested for account: {}, amount: {}", req.getAccountNumber(), req.getAmount());
        try {
            BigDecimal newBal = atmService.withdraw(
                    req.getAccountNumber(),
                    req.getPin(),
                    req.getAmount(),
                    req.getOtp()
            );
            logger.info("Withdrawal successful for account: {}, new balance: {}", req.getAccountNumber(), newBal);
            return ResponseEntity.ok(Map.of(
                    "message", "Withdrawal successful",
                    "newBalance", newBal
            ));
        } catch (ResponseStatusException ex) {
            logger.error("Withdrawal failed for account: {}, reason: {}", req.getAccountNumber(), ex.getMessage(), ex);
            throw ex;  // rethrow to let Spring handle it
        } catch (Exception ex) {
            logger.error("Internal error during withdrawal", ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");
        }
    }
}
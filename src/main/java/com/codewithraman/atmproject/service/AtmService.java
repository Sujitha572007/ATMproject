package com.codewithraman.atmproject.service;

import com.codewithraman.atmproject.entity.Account;
import com.codewithraman.atmproject.repo.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AtmService {

    private static final Logger logger = LoggerFactory.getLogger(AtmService.class);
    private static final BigDecimal OTP_THRESHOLD = BigDecimal.valueOf(10000);

    private final AccountRepository accounts;
    private final OtpService otpService;
    private final SmsService sms;
    private final MailService mail;

    public AtmService(AccountRepository accounts, OtpService otpService, SmsService sms, MailService mail) {
        this.accounts = accounts;
        this.otpService = otpService;
        this.sms = sms;
        this.mail = mail;
    }

    public void sendOtpForHighAmount(String accountNumber, BigDecimal amount) {
        var optionalAcc = accounts.findByAccountNumber(accountNumber);
        System.out.println("Account exists: " + optionalAcc.isPresent());

        Account acc = optionalAcc.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (amount.compareTo(OTP_THRESHOLD) > 0) {
            int code = otpService.generate(accountNumber);

            try {
            	sms.sendOtp(acc.getPhone(), String.valueOf(code));
            } catch (Exception ex) {
                logger.error("❌ Failed to send OTP via Twilio. Check geo permissions or trial limits.", ex);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send OTP. Please try again later.");
            }
        }
    }

    @Transactional
    public BigDecimal withdraw(String accountNumber, String pin, BigDecimal amount, String otp) {
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid withdrawal amount");
        }

        if (amount.remainder(BigDecimal.valueOf(100)).signum() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter only multiples of 100");
        }

        Account acc = accounts.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (!String.valueOf(acc.getPin()).equals(pin)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect PIN");
        }

        // OTP check
        if (amount.compareTo(OTP_THRESHOLD) > 0) {
            try {
                if (otp == null || !otpService.verify(accountNumber, Integer.parseInt(otp))) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "OTP required or invalid");
                }
            } catch (NumberFormatException e) {
                logger.error("Invalid OTP format: " + otp, e);
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP must be numeric");
            }
        }

        if (acc.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        // Deduct balance
        acc.setBalance(acc.getBalance().subtract(amount));
        accounts.save(acc); // ✅ ensure DB update

        // Notification details
        String when = ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"));
        String masked = mask(acc.getAccountNumber());

        // SMS alert
        String smsText = "₹" + amount + " withdrawn from " + masked +
                ". Balance: ₹" + acc.getBalance() + " (" + when + ")";
        try {
            sms.sendTxn(acc.getPhone(), smsText);
        } catch (Exception ex) {
            logger.warn("⚠ Failed to send SMS transaction alert", ex);
        }

        // Email alert
        String emailBody = "ATM Transaction Alert\n\n" +
                "Account Number: " + masked +
                "\nAmount Withdrawn: ₹" + amount +
                "\nDate & Time: " + when +
                "\nAvailable Balance: ₹" + acc.getBalance();
        try {
            mail.sendTxnEmail(acc.getEmail(), "ATM Transaction Alert", emailBody);
        } catch (Exception ex) {
            logger.warn("⚠ Failed to send email alert", ex);
        }

        return acc.getBalance();
    }

    private String mask(String acct) {
        if (acct == null || acct.length() < 4) return "XXXX";
        return "XXXX-XXXX-" + acct.substring(acct.length() - 4);
    }
}
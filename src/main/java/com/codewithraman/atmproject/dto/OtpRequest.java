package com.codewithraman.atmproject.dto;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public class OtpRequest {

	@JsonProperty("account_number")
    private String accountNumber;
    private BigDecimal amount;

    // Getters and setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
package com.bank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

/**
 * Data Transfer Objects (DTOs)
 *
 * Keeps request payloads separate from domain models (clean MVC boundary).
 * Bean Validation annotations give automatic 400 Bad Request on bad input.
 *
 * Note: customerId and targetAccountId are now String because MongoDB uses
 * String ObjectIds instead of auto-increment integers.
 */
public class Dtos {

    // ── Customer DTOs ─────────────────────────────────────────────────────────

    /** POST /api/customers */
    public static class CreateCustomerRequest {

        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        private String email;

        public String getName()  { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    /** PUT /api/customers/{id} */
    public static class UpdateCustomerRequest {

        private String name;

        @Email(message = "Email must be a valid address")
        private String email;

        public String getName()  { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    // ── Account DTOs ──────────────────────────────────────────────────────────

    /** POST /api/accounts */
    public static class CreateAccountRequest {

        // String because MongoDB ObjectIds are 24-char hex strings
        @NotBlank(message = "customerId is required")
        private String customerId;

        @NotBlank(message = "accountType is required")
        @Pattern(regexp = "(?i)SAVINGS|CHECKING",
                 message = "accountType must be SAVINGS or CHECKING")
        private String accountType;

        @Positive(message = "Initial balance must be positive")
        private double balance;

        public String getCustomerId()           { return customerId; }
        public void   setCustomerId(String id)  { this.customerId = id; }

        public String  getAccountType()              { return accountType; }
        public void    setAccountType(String t)      { this.accountType = t; }

        public double  getBalance()                  { return balance; }
        public void    setBalance(double balance)    { this.balance = balance; }
    }

    /** PUT /api/accounts/{id} */
    public static class UpdateAccountRequest {

        @Pattern(regexp = "(?i)SAVINGS|CHECKING",
                 message = "accountType must be SAVINGS or CHECKING")
        private String accountType;

        private Double balance;   // nullable — only update if provided

        public String  getAccountType()           { return accountType; }
        public void    setAccountType(String t)   { this.accountType = t; }

        public Double  getBalance()               { return balance; }
        public void    setBalance(Double balance) { this.balance = balance; }
    }

    /** POST /api/accounts/{id}/deposit  or  POST /api/accounts/{id}/withdraw */
    public static class TransactionRequest {

        @Positive(message = "Amount must be positive")
        private double amount;

        public double getAmount()              { return amount; }
        public void   setAmount(double amount) { this.amount = amount; }
    }

    /** POST /api/accounts/{id}/transfer */
    public static class TransferRequest {

        // String because MongoDB ObjectIds are 24-char hex strings
        @NotBlank(message = "targetAccountId is required")
        private String targetAccountId;

        @Positive(message = "Amount must be positive")
        private double amount;

        public String getTargetAccountId()              { return targetAccountId; }
        public void   setTargetAccountId(String id)     { this.targetAccountId = id; }

        public double  getAmount()                      { return amount; }
        public void    setAmount(double amount)         { this.amount = amount; }
    }
}

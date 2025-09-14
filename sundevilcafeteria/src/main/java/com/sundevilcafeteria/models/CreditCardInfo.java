package com.sundevilcafeteria.models;

public class CreditCardInfo {
    private String cardNumber;
    private String cardholderName;
    private String expiryMonth;
    private String expiryYear;
    private String cvv;
    private String cardType; // "VISA", "MASTERCARD", "AMEX", "DISCOVER"

    public CreditCardInfo(String cardNumber, String cardholderName, String expiryMonth, 
                         String expiryYear, String cvv, String cardType) {
        this.cardNumber = cardNumber;
        this.cardholderName = cardholderName;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.cvv = cvv;
        this.cardType = cardType;
    }

    // Getters and Setters
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    
    public String getCardholderName() { return cardholderName; }
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }
    
    public String getExpiryMonth() { return expiryMonth; }
    public void setExpiryMonth(String expiryMonth) { this.expiryMonth = expiryMonth; }
    
    public String getExpiryYear() { return expiryYear; }
    public void setExpiryYear(String expiryYear) { this.expiryYear = expiryYear; }
    
    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }
    
    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }

    // Method to get masked card number for display
    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    // Method to validate card number (basic Luhn algorithm)
    public boolean isValidCardNumber() {
        if (cardNumber == null || cardNumber.length() < 13 || cardNumber.length() > 19) {
            return false;
        }
        
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        
        return (sum % 10 == 0);
    }

    // Method to validate expiry date
    public boolean isValidExpiryDate() {
        try {
            int month = Integer.parseInt(expiryMonth);
            int year = Integer.parseInt(expiryYear);
            
            if (month < 1 || month > 12) {
                return false;
            }
            
            // Check if card is expired
            java.time.YearMonth expiry = java.time.YearMonth.of(year, month);
            java.time.YearMonth now = java.time.YearMonth.now();
            
            return !expiry.isBefore(now);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Method to validate CVV
    public boolean isValidCvv() {
        if (cvv == null) return false;
        
        // CVV should be 3-4 digits
        if (!cvv.matches("\\d{3,4}")) {
            return false;
        }
        
        // CVV length depends on card type
        if ("AMEX".equals(cardType)) {
            return cvv.length() == 4;
        } else {
            return cvv.length() == 3;
        }
    }
} 
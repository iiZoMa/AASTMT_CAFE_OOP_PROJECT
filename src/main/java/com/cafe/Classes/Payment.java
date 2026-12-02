package com.cafe.Classes;



import java.time.LocalDateTime;
public class Payment{
    private int paymentId;
    private double amount;
    private LocalDateTime paidAt;
    private PaymentStatus status;
    private PaymentMethod method;

    public int getPaymentId(){
        return this.paymentId;
    }

    public double getAmount() {
        return this.amount;
    }

    public PaymentStatus getstatus(){
        return this.status;
    }
}
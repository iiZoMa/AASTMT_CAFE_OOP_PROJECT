package com.cafe.Classes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment{
    private int paymentId;
    private BigDecimal amount;
    private LocalDateTime paidAt;
    private PaymentStatus status;
    private PaymentMethod method;

    public Payment(BigDecimal amount,PaymentMethod method){

        if (amount==null){
            throw new IllegalArgumentException("Amount not found!");
        }
        if (method==null){
            throw new IllegalArgumentException("Method not found!");
        }
        if ( amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        this.amount=amount;
        this.paidAt=null;
        this.status=PaymentStatus.PENDING;
        this.method=method;

    }

    public Payment(int paymentId, BigDecimal amount,PaymentMethod method){

        if (amount==null){
            throw new IllegalArgumentException("Amount not found!");
        }
        if (method==null){
            throw new IllegalArgumentException("Method not found!");
        }
        if ( amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        this.paymentId=paymentId;
        this.amount=amount;
        this.paidAt=null;
        this.status=PaymentStatus.PENDING;
        this.method=method;
    }

    //gettres
    public int getPaymentId(){
        return paymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getStatus(){
        return status;
    }

    public PaymentMethod getPaymentMethod() { return method; }

    public LocalDateTime getPaidAt() { return paidAt; }


    //Methods

    public void completePayment(){
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment is not pending");
        }

        status=PaymentStatus.PAID;
        paidAt=LocalDateTime.now();
    }

    public void failPayment(){
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment is not pending");
        }
        status=PaymentStatus.FAILED;
    }

    public void refundPayment(){
        if (status != PaymentStatus.PAID) {
            throw new IllegalStateException("Payment is not paid");
        }
        status=PaymentStatus.REFUNDED;
    }


}
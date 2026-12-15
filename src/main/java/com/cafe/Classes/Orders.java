package com.cafe.Classes;
import com.cafe.Users.*;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;

public class Orders {
    private Customer customer;
    private Cashier cashier;
    private int orderid;
    private OrderStatus status;
    private OrderMethod method;
    private String notes;
    private LocalDateTime createdAt;
    private List <OrderItems> items;
    private List<Payment> payments;
    private static int globalID=0;




    public Orders(Customer customer , Cashier cashier , OrderMethod method , String notes ){
        // check null statment
        if (customer == null || method == null) {
            throw new IllegalArgumentException("Customer and method cannot be null");
        }
        if (method == OrderMethod.CASHIER && cashier == null) {
            throw new IllegalArgumentException("Cashier cannot be null for cashier orders");
        }

        this.status=OrderStatus.PENDING;
        this.customer=customer;
        this.cashier=cashier;
        this.orderid=globalID;
        this.method=method;
        this.notes=notes;
        this.createdAt=LocalDateTime.now();
        this.items=new ArrayList<>();
        this.payments=new ArrayList<>();
        globalID++;
    }

    public Orders(Customer customer, OrderMethod method, String notes) {
        this(customer, null, method, notes);
    }
//Getters
    public Customer getCustomer(){ return customer; }

    public Cashier getCashier(){ return cashier; }

    public int getOrderid(){ return orderid; }

    public OrderStatus getStatus(){ return status; }

    public  OrderMethod getMethod(){ return method; }

    public String getNotes(){ return notes; }

    public LocalDateTime getOrderDate(){ return createdAt; }

    public List<OrderItems> getItems(){
        // Returns a read-only list that allows reading but rejects modification.
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public List<Payment> getPayments() {
        // Returns a read-only list that allows reading but rejects modification.
        return Collections.unmodifiableList(new ArrayList<>(payments));
    }

//Methods

//    will complete methods when product class is fully added

    public void addItem(Products product , int quantity){
        if (!payments.isEmpty()) {
            throw new IllegalStateException("Cannot modify order after payment");
        }
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled order.");
        }

        if(product == null){
            throw new IllegalArgumentException("product can't be null");
        }
        if(quantity <= 0){
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
//        enhanced for loop used for looping through lists easier
        for(OrderItems item:items){
            if (item.getProduct().getProductId()==product.getProductId()){
                item.setQuantity(item.getQuantity()+quantity);
                return;
            }

        }
        items.add(new OrderItems(product , quantity));
    }

    public void removeItem(int productId){
        if (!payments.isEmpty()) {
            throw new IllegalStateException("Cannot modify order after payment");
        }
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled order.");
        }

        for(int i=0 ;  i<items.size(); i++){
            if (items.get(i).getProduct().getProductId()== productId){
                items.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("product not found in order");
    }

    public void updateQuantity(int productId,int newQuantity){
        if (!payments.isEmpty()) {
            throw new IllegalStateException("Cannot modify order after payment");
        }
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled order.");
        }

    if(newQuantity<0){
        throw new IllegalArgumentException("quantity can't be negative");}
        for(int i=0 ;  i<items.size(); i++){
            if (items.get(i).getProduct().getProductId()== productId){
                if(newQuantity==0){
                items.remove(i);}
                else{items.get(i).setQuantity(newQuantity);}
                return;
            }
        }
        throw new IllegalArgumentException("product not found in order");
    }


   public BigDecimal calculateTotal(){
       BigDecimal total=new BigDecimal(0);
        for(OrderItems item:items){
            total=total.add(item.getSubtotal());}
        return total;
    }

    public void updateStatus(OrderStatus newStatus){
       if (newStatus==null){
           throw new IllegalArgumentException("New status not found");
       }

        if (status==OrderStatus.PENDING&&newStatus==OrderStatus.CONFIRMED&&items.isEmpty()){
            throw new IllegalStateException("Cannot confirm an empty order");
        }

        switch (status){
            case PENDING:

                // From PENDING, the order can only move to CONFIRMED or CANCELLED.
                if (newStatus!=OrderStatus.CONFIRMED && newStatus!=OrderStatus.CANCELLED){
                    throw new IllegalStateException("You can't skip these status transitions.");
                }
                break;

            case CONFIRMED:
                if (newStatus!=OrderStatus.PREPARING && newStatus!=OrderStatus.CANCELLED){
                    throw new IllegalStateException("You can't skip these status transitions.");
                }
                break;

            case PREPARING:
                if (newStatus!=OrderStatus.READY && newStatus!=OrderStatus.CANCELLED){
                    throw new IllegalStateException("You can't skip these status transitions.");
                }
                break;

            case READY:
                if (newStatus!=OrderStatus.COMPLETED){
                    throw new IllegalStateException("You can't skip these status transitions.");
                }

                if (isFullyPaid()==false){
                    throw new IllegalStateException("Payment status  not paid");
                }
                break;

            case COMPLETED:

                throw new IllegalStateException("Completed order cannot be changed.");

            case CANCELLED:
                throw new IllegalStateException("Cancelled order cannot be changed.");

        }
        status=newStatus;
    }


    // Payment Link Methods

    public void addPayment(Payment payment){
        if (status==OrderStatus.COMPLETED){
            throw new IllegalStateException("Order is completed already");
        }
        if (status==OrderStatus.CANCELLED){
            throw new IllegalStateException("Order is cancelled already");
        }
        if (payment==null){
            throw new IllegalArgumentException("Payment Not found");
        }
        if (payment.getStatus()!=PaymentStatus.PAID && payment.getStatus()!=PaymentStatus.FAILED){
            throw new IllegalArgumentException("Payment must be paid or failed");
        }
        if (payment.getStatus()==PaymentStatus.PAID && payment.getAmount().compareTo(calculateRemainingAmount())>0){
            throw new IllegalArgumentException("Payment exceeds remaining amount");
        }
        if (payments.contains(payment)) {
            throw new IllegalArgumentException("Payment already exists");
        }
        payments.add(payment);
    }

    public BigDecimal calculatePaidAmount(){
        BigDecimal amount=BigDecimal.ZERO;

         for (Payment payment : payments){
              if (payment.getStatus()==PaymentStatus.PAID){
                 amount=amount.add(payment.getAmount());
              }
          }
        return amount;
    }

    public BigDecimal calculateRemainingAmount(){
        return calculateTotal().subtract(calculatePaidAmount());
    }

    public boolean isFullyPaid(){
        if (calculateRemainingAmount().compareTo(BigDecimal.ZERO)==0){
            return true;
        }
        return false;
    }

}

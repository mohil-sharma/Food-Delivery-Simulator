package models;

public enum OrderStatus {
    PAYMENT_PENDING,
    PAYMENT_FAILED,
    PLACED,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED
}

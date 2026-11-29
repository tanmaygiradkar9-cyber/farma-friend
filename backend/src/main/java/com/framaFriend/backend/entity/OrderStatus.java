package com.framaFriend.backend.entity;

public enum OrderStatus {
    PLACED, PACKED, SHIPPED, DELIVERED, CANCELLED;

    public boolean canMoveTo(OrderStatus next){
        return  switch(this){
            case PLACED -> next == PACKED || next == CANCELLED;
            case PACKED -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
            
        };
    }
    
}

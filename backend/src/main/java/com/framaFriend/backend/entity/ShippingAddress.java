package com.framaFriend.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// A frozen copy of an address. Later edits to the saved address never change old orders.
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class ShippingAddress {

    @Column(name = "ship_full_name")
    private String fullName;

    @Column(name = "ship_phone")
    private String phone;

    @Column(name = "ship_line1")
    private String line1;

    @Column(name = "ship_line2")
    private String line2;

    @Column(name = "ship_city")
    private String city;

    @Column(name = "ship_state")
    private String state;

    @Column(name = "ship_pincode")
    private String pincode;

    public static ShippingAddress from(Address a) {
        ShippingAddress copy = new ShippingAddress();
        copy.fullName = a.getFullName();
        copy.phone = a.getPhone();
        copy.line1 = a.getLine1();
        copy.line2 = a.getLine2();
        copy.city = a.getCity();
        copy.state = a.getState();
        copy.pincode = a.getPincode();
        return copy;
    }

    public ShippingAddress copy() {
        ShippingAddress copy = new ShippingAddress();
        copy.fullName = fullName;
        copy.phone = phone;
        copy.line1 = line1;
        copy.line2 = line2;
        copy.city = city;
        copy.state = state;
        copy.pincode = pincode;
        return copy;
    }
}

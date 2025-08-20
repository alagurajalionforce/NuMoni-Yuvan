package com.nuMoni.services;

public class TestClass {

    public static void main(String args[]){

        Double amount = 0.0;
        Double totalAmount = 1000.00;

        if (amount == null) {
            System.out.println("Amount is null");
        } else if (amount < 0) {
            System.out.println("Invalid: Amount is negative");
        } else if (amount >= totalAmount) {
            System.out.println("Sufficient balance");
            // your logic
        } else {
            System.out.println("Insufficient balance");
        }
    }
}

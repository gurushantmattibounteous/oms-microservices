package com.oms.auth.security.model;



public enum Role {
    ADMIN,    // Full access: create, cancel, view all, view analytics
    TRADER,   // Can create and cancel orders, view orders
    VIEWER    // Read-only: can only GET orders and analytics
}
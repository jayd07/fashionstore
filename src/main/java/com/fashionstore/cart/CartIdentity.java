package com.fashionstore.cart;

public record CartIdentity(String userEmail, String guestId) {

    public boolean isGuest() {
        return userEmail == null || userEmail.isBlank();
    }

    public String key() {
        return isGuest() ? guestId : userEmail;
    }
}

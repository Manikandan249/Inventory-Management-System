package com.inventory.util;

/**
 * ProductNotFoundException.java
 * --------------------------------------------------------------------
 * A CUSTOM CHECKED EXCEPTION.
 *
 * WHY CREATE A CUSTOM EXCEPTION? (interview talking point)
 * Java already gives us generic exceptions like Exception or
 * RuntimeException, but throwing/catching a custom, meaningfully-named
 * exception makes the code self-documenting. When this exception is
 * thrown, anyone reading the stack trace immediately understands
 * "a product lookup failed" without reading extra messages.
 *
 * This extends Exception (a CHECKED exception), so any method that can
 * throw it must declare "throws ProductNotFoundException", forcing the
 * caller to handle the situation explicitly (good for showing that you
 * understand checked vs. unchecked exceptions in interviews).
 * --------------------------------------------------------------------
 */
public class ProductNotFoundException extends Exception {

    public ProductNotFoundException(String message) {
        super(message);
    }
}

package com.example.demo.model;
public enum BookingStatus {
 PENDING("Очікує підтвердження"), CONFIRMED("Підтверджено"), CANCELLED("Скасовано");
 private final String label;
 BookingStatus(String label) { this.label=label; }
 public String getLabel() { return label; }
}

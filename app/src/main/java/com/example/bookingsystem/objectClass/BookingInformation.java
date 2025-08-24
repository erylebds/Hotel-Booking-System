package com.example.bookingsystem.objectClass;

public class BookingInformation {
    String name, roomName, email, contactNumber, checkInDate, checkOutDate, checkInTime, checkOutTime, validation, bookingNumber;

    public BookingInformation(String name, String roomName, String validation, String bookingNumber) {
        this.name = name;
        this.roomName = roomName;
        this.validation = validation;
        this.bookingNumber = bookingNumber;
    }

    public BookingInformation() {
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getBookingNumber() {
        return bookingNumber;
    }

    public String getValidation() {
        return validation;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCheckInDate(String checkInDate) {
        this.checkInDate = checkInDate;
    }

    public void setCheckOutDate(String checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setCheckInTime(String checkInTime) {
        this.checkInTime = checkInTime;
    }

    public void setCheckOutTime(String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public void setValidation(String validation) {
        this.validation = validation;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }
}

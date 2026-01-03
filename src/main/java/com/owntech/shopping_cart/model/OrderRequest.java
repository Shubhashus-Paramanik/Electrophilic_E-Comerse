package com.owntech.shopping_cart.model;

// import lombok.Data;
// import lombok.ToString;

// @ToString
// @Data
public class OrderRequest {


    private String firstName;
    private String email;
    private String mobileNo;
    private String address;
    private String landmark;
    private String city;
    private String state;
    private String pincode;
    private String paymentType;
    private Long productId;
    private Integer quantity;

    // ✅ Default constructor (important for Spring binding)
    public OrderRequest() {
    }

    // (Optional) Parameterized constructor
    public OrderRequest(String firstName, String email, String mobileNo,
                        String address, String landmark, String city,
                        String state, String pincode, String paymentType,
                        Long productId, Integer quantity) {
        this.firstName = firstName;
        this.email = email;
        this.mobileNo = mobileNo;
        this.address = address;
        this.landmark = landmark;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.paymentType = paymentType;
        this.productId = productId;
        this.quantity = quantity;
    }

    // ---------- Getters & Setters ----------

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    // (Optional but useful for debugging)
    @Override
    public String toString() {
        return "OrderRequest{" +
                "firstName='" + firstName + '\'' +
                ", email='" + email + '\'' +
                ", mobileNo='" + mobileNo + '\'' +
                ", address='" + address + '\'' +
                ", landmark='" + landmark + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", pincode='" + pincode + '\'' +
                ", paymentType='" + paymentType + '\'' +
                ", productId=" + productId +
                ", quantity=" + quantity +
                '}';
    }
}

package com.Vakkaliga.Vakkaliga;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "retailers", uniqueConstraints = {
    @UniqueConstraint(columnNames = "license_number")
})
public class Retailer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "contact_person")
    private String contactPerson;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "address")
    private String address;

    @Column(name = "license_number", unique = true)
    private String licenseNumber;

    @Column(name = "business_type")
    private String businessType;

    @Column(name = "payment_terms")
    private String paymentTerms;

    @Column(name = "credit_limit")
    private Double creditLimit;

    @ManyToMany
    @JoinTable(
        name = "farmer_retailer",
        joinColumns = @JoinColumn(name = "retailer_id", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "farmer_id", referencedColumnName = "id")
    )
    private Set<Farmer> farmers = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buying_crop_id")
    private Crop buyingCrop;

    // Constructor
    public Retailer() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public Double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(Double creditLimit) {
        this.creditLimit = creditLimit;
    }

    public Set<Farmer> getFarmers() {
        return farmers;
    }

    public void setFarmers(Set<Farmer> farmers) {
        this.farmers = farmers;
    }

    public Crop getBuyingCrop() {
        return buyingCrop;
    }

    public void setBuyingCrop(Crop buyingCrop) {
        this.buyingCrop = buyingCrop;
    }

    // Helper methods
    public void addFarmer(Farmer farmer) {
        this.farmers.add(farmer);
        farmer.getRetailers().add(this);
    }

    public void removeFarmer(Farmer farmer) {
        this.farmers.remove(farmer);
        farmer.getRetailers().remove(this);
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Retailer retailer = (Retailer) o;
        return Objects.equals(id, retailer.id) &&
               Objects.equals(licenseNumber, retailer.licenseNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, licenseNumber);
    }
}

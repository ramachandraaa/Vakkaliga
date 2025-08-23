package com.Vakkaliga.Vakkaliga;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "farmers")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Farmer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fid", unique = true)
    private String FID;

    @Column(name = "name")
    private String name;

    @Column(name = "village")
    private String village;

    @Column(name = "land_size")
    private double landSize;

    @Column(name = "contact_info")
    private String contactInfo;

    @Column(name = "latitude")
    private double latitude;

    @Column(name = "longitude")
    private double longitude;

    @Column(name = "soil_type")
    private String soilType;

    @Column(name = "irrigation_type")
    private String irrigationType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "current_crop_id")
    private Crop currentCrop;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fertilizer_id")
    private Fertilizer farmingPractices;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "selling_crop_id")
    private Crop sellingCrop;

    @ManyToMany(mappedBy = "farmers")
    @JsonIgnoreProperties("farmers")
    private Set<Retailer> retailers = new HashSet<>();

    @Column(name = "password_hash")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFID() {
        return FID;
    }

    public void setFID(String FID) {
        this.FID = FID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public double getLandSize() {
        return landSize;
    }

    public void setLandSize(double landSize) {
        this.landSize = landSize;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getIrrigationType() {
        return irrigationType;
    }

    public void setIrrigationType(String irrigationType) {
        this.irrigationType = irrigationType;
    }

    public Crop getCurrentCrop() {
        return currentCrop;
    }

    public void setCurrentCrop(Crop currentCrop) {
        this.currentCrop = currentCrop;
    }

    public Fertilizer getFarmingPractices() {
        return farmingPractices;
    }

    public void setFarmingPractices(Fertilizer farmingPractices) {
        this.farmingPractices = farmingPractices;
    }

    public Crop getSellingCrop() {
        return sellingCrop;
    }

    public void setSellingCrop(Crop sellingCrop) {
        this.sellingCrop = sellingCrop;
    }

    public Set<Retailer> getRetailers() {
        return retailers;
    }

    public void setRetailers(Set<Retailer> retailers) {
        this.retailers = retailers;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Helper methods
    public void addRetailer(Retailer retailer) {
        this.retailers.add(retailer);
        retailer.getFarmers().add(this);
    }

    public void removeRetailer(Retailer retailer) {
        this.retailers.remove(retailer);
        retailer.getFarmers().remove(this);
    }

    // equals and hashCode methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Farmer farmer = (Farmer) o;
        return Objects.equals(id, farmer.id) && Objects.equals(FID, farmer.FID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, FID);
    }
}

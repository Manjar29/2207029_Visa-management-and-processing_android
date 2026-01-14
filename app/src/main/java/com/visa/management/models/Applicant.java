package com.visa.management.models;

/**
 * Applicant model class
 */
public class Applicant {
    private int id;
    private String applicationId;
    private String password;
    private String firstName;
    private String lastName;
    private String nationalId;
    private String nationality;
    private String passport;
    private String email;
    private String phone;
    private String address;
    private String country; // Destination country
    private String visaType;
    private String status;
    private String visaDuration;
    private String approvedBy;
    private String approvalDate;
    private String rejectionReason;
    private String rejectedBy;
    private String bannedUntil; // Ban expiry date
    private String travelHistory; // Previous travel history
    private String createdAt;
    private String passportDocUrl;
    private String photoUrl;
    private String otherDocUrl;
    private String passportFileName;
    private String photoFileName;
    private String otherFileName;
    
    // Constructors
    public Applicant() {
        this.status = "Processing";
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getApplicationId() {
        return applicationId;
    }
    
    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getFullName() {
        String first = firstName != null ? firstName : "";
        String last = lastName != null ? lastName : "";
        return (first + " " + last).trim();
    }
    
    public String getNationalId() {
        return nationalId;
    }
    
    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }
    
    public String getNationality() {
        return nationality;
    }
    
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }
    
    public String getPassport() {
        return passport;
    }
    
    public void setPassport(String passport) {
        this.passport = passport;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getVisaType() {
        return visaType;
    }
    
    public void setVisaType(String visaType) {
        this.visaType = visaType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getVisaDuration() {
        return visaDuration;
    }
    
    public void setVisaDuration(String visaDuration) {
        this.visaDuration = visaDuration;
    }
    
    public String getApprovedBy() {
        return approvedBy;
    }
    
    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
    
    public String getApprovalDate() {
        return approvalDate;
    }
    
    public void setApprovalDate(String approvalDate) {
        this.approvalDate = approvalDate;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public String getRejectedBy() {
        return rejectedBy;
    }
    
    public void setRejectedBy(String rejectedBy) {
        this.rejectedBy = rejectedBy;
    }
    
    public String getBannedUntil() {
        return bannedUntil;
    }
    
    public void setBannedUntil(String bannedUntil) {
        this.bannedUntil = bannedUntil;
    }
    
    public String getTravelHistory() {
        return travelHistory;
    }
    
    public void setTravelHistory(String travelHistory) {
        this.travelHistory = travelHistory;
    }
    
    public String getPassportDocUrl() {
        return passportDocUrl;
    }
    
    public void setPassportDocUrl(String passportDocUrl) {
        this.passportDocUrl = passportDocUrl;
    }
    
    public String getPhotoUrl() {
        return photoUrl;
    }
    
    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
    
    public String getOtherDocUrl() {
        return otherDocUrl;
    }
    
    public void setOtherDocUrl(String otherDocUrl) {
        this.otherDocUrl = otherDocUrl;
    }
    
    public String getPassportFileName() {
        return passportFileName;
    }
    
    public void setPassportFileName(String passportFileName) {
        this.passportFileName = passportFileName;
    }
    
    public String getPhotoFileName() {
        return photoFileName;
    }
    
    public void setPhotoFileName(String photoFileName) {
        this.photoFileName = photoFileName;
    }
    
    public String getOtherFileName() {
        return otherFileName;
    }
    
    public void setOtherFileName(String otherFileName) {
        this.otherFileName = otherFileName;
    }
}

package com.visa.management.models;

import java.util.HashMap;
import java.util.Map;

/**
 * Visa Application model class with visa-specific details
 */
public class VisaApplication {
    private String applicationId;
    private Map<String, String> details;
    
    public VisaApplication(String applicationId) {
        this.applicationId = applicationId;
        this.details = new HashMap<>();
    }
    
    public String getApplicationId() {
        return applicationId;
    }
    
    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }
    
    public Map<String, String> getDetails() {
        return details;
    }
    
    public void addDetail(String key, String value) {
        details.put(key, value);
    }
    
    public String getDetail(String key) {
        return details.get(key);
    }
    
    // Basic applicant information getters
    public String getFullName() {
        return details.get("full_name");
    }
    
    public String getNationality() {
        return details.get("nationality");
    }
    
    public String getPassport() {
        return details.get("passport");
    }
    
    public String getEmail() {
        return details.get("email");
    }
    
    public String getPhone() {
        return details.get("phone");
    }
    
    public String getVisaType() {
        return details.get("visa_type");
    }
    
    public String getStatus() {
        return details.get("status");
    }
    
    public String getCreatedAt() {
        return details.get("created_at");
    }
    
    public String getVisaDuration() {
        return details.get("visa_duration");
    }
    
    public String getApprovedBy() {
        return details.get("approved_by");
    }
    
    // Tourist Visa specific getters
    public String getPlacesToVisit() {
        return details.get("places_to_visit");
    }
    
    public String getHotelPnr() {
        return details.get("hotel_pnr");
    }
    
    public String getFlightNumber() {
        return details.get("flight_number");
    }
    
    public String getJourneyDate() {
        return details.get("journey_date");
    }
    
    public String getBankAccountName() {
        return details.get("bank_account_name");
    }
    
    public String getBankAccountNumber() {
        return details.get("bank_account_number");
    }
    
    public String getFamilyReference() {
        return details.get("family_reference");
    }
    
    public String getLocalReference() {
        return details.get("local_reference");
    }
    
    // Medical Visa specific getters
    public String getMedicalDiagnosis() {
        return details.get("medical_diagnosis");
    }
    
    public String getHospitalName() {
        return details.get("hospital_name");
    }
    
    public String getDoctorName() {
        return details.get("doctor_name");
    }
    
    public String getAppointmentDate() {
        return details.get("appointment_date");
    }
    
    // Student Visa specific getters
    public String getUniversityName() {
        return details.get("university_name");
    }
    
    public String getProgramName() {
        return details.get("program_name");
    }
    
    public String getProgramDuration() {
        return details.get("program_duration");
    }
    
    public String getProgramStartDate() {
        return details.get("program_start_date");
    }
    
    public String getEducationalBackground() {
        return details.get("educational_background");
    }
    
    // Work Visa specific getters
    public String getCompanyName() {
        return details.get("company_name");
    }
    
    public String getCompanyAddress() {
        return details.get("company_address");
    }
    
    public String getJobPosition() {
        return details.get("job_position");
    }
    
    public String getContractDuration() {
        return details.get("contract_duration");
    }
    
    public String getEmploymentStartDate() {
        return details.get("employment_start_date");
    }
    
    public String getSalary() {
        return details.get("salary");
    }
    
    // Travel history
    public String getTravelHistory() {
        return details.get("travel_history");
    }
    
    public String getPreviousTravels() {
        return details.get("previous_travels");
    }
}

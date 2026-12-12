package com.pms.patientservice.dto;

/*This is the data transfer object, which is nothing but a simple POJO or java object to transfer data between layers. Here the datatypes of all the variables that are going to be mapped with patient data model are String. This is make sure that all the complex datatypes are sent as strings to frontend layer. This is how our HTTP response will contain.*/
public class PatientResponseDTO {
    private String uhid;
    private String patientName;
    private String dob;
    private String address;
    private String email;

    public String getUhid() {
        return uhid;
    }

    public void setUhid(String uhid) {
        this.uhid = uhid;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

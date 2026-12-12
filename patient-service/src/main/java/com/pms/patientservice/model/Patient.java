package com.pms.patientservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/*Entity annotation : It represents a table in database, and each instance or object of this class is a row in the table "Patient". This is a JPA model.*/
@Entity
public class Patient {

    /*This is a primary key of the database table, where GeneratedValue with AUTO strategy signifies the identity property of the column.*/
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "uhid")
    //UUID is 128-bit number in java.
    private UUID uhid;

    @NotNull
    @Column(name = "patient_name")
    private String patientName;

    @NotNull
    @Email
    @Column(name = "email_id", unique = true)
    private String emailId;

    @NotNull
    @Column(name="address")
    private String address;

    @NotNull
    @Column(name="dob")
    private LocalDate dob;

    @NotNull
    @Column(name="reg_date")
    private LocalDate regDate;
    /*
    The below getter-setter methods are used to access and modify the private fields of the Patient class. They provide encapsulation, allowing controlled access to the properties of the Patient object.
    * */

    public UUID getUhid() {
        return uhid;
    }

    public void setUhid(UUID uhid) {
        this.uhid = uhid;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public LocalDate getRegDate() {
        return regDate;
    }

    public void setRegDate(LocalDate regDate) {
        this.regDate = regDate;
    }

}

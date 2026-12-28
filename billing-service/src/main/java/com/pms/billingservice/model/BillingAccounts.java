package com.pms.billingservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@Entity
public class BillingAccounts {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    //UUID is 128-bit number in java.
    private Integer s_no;

    @NotNull
    private UUID uhid;

    @NotNull
    private String account_id;

    @NotNull
    private String account_status;

    @NotNull
    private LocalDate date_of_action;

    public int getS_no() {
        return s_no;
    }

    public void setS_no(int s_no) {
        this.s_no = s_no;
    }

    public UUID getUhid() {
        return uhid;
    }

    public void setUhid(UUID uhid) {
        this.uhid = uhid;
    }

    public String getAccount_status() {
        return account_status;
    }

    public void setAccount_status(String account_status) {
        this.account_status = account_status;
    }

    public LocalDate getDate_of_action() {
        return date_of_action;
    }

    public void setDate_of_action(LocalDate date_of_action) {
        this.date_of_action = date_of_action;
    }

    public @NotNull String getAccount_id() {
        return account_id;
    }

    public void setAccount_id(String account_id) {
        this.account_id = account_id;
    }





}

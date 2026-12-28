package com.pms.billingservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;

@Service
public class BillingHelperServices {

    private static final Logger log = LoggerFactory.getLogger(BillingHelperServices.class);

    public String generateAccNo(UUID patient_id){
        try{
            log.info("Inside generateAccNo: patient_id: {}", patient_id);
            String acctNo = patient_id.toString().split("-")[4];
            log.info("Generated acct number: {}", acctNo);
        return acctNo;
        } catch (Exception e){
            log.error("Exception in generateAccNo: {}", String.valueOf(e));
        }
        return "";
    }
}

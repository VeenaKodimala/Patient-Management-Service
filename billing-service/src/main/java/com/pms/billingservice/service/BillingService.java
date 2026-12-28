package com.pms.billingservice.service;

import com.pms.billingservice.model.BillingAccounts;
import com.pms.billingservice.repo.BillingRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Service
public class BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingService.class);
    private final BillingRepo billingRepo;
    private final BillingHelperServices billingHelpers;

public BillingService(BillingRepo billingRepo,BillingHelperServices billingHelpers){
    this.billingRepo=billingRepo;
    this.billingHelpers=billingHelpers;
}

public BillingAccounts createBillingAccount(UUID patient_id){
    log.info("Inside createBillingAccount: {}",patient_id);
    String acctNo = billingHelpers.generateAccNo(patient_id);
    log.info("Account number from helper service: {}",acctNo);

    BillingAccounts ba = new BillingAccounts();
    if (!Objects.equals(acctNo, "")){
        ba.setAccount_id(acctNo);
        ba.setUhid(patient_id);
        ba.setAccount_status("success");
        ba.setDate_of_action(LocalDate.now());
    } else{
        ba.setAccount_status("fail");
        ba.setUhid(patient_id);
        ba.setAccount_id("");
    }

    log.info("billing account model: {}",ba);
    BillingAccounts response = billingRepo.save(ba);
    log.info("response after saving to DB: {}",response);
    return response;
}
}

package com.pms.billingservice.grpc;


import billingservice.BillingRequest;
import billingservice.BillingServiceGrpc.*;
import com.google.api.Billing;
import com.pms.billingservice.model.BillingAccounts;
import com.pms.billingservice.service.BillingService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(BillingGrpcService.class);
    private final BillingService billingService;

    public BillingGrpcService(BillingService billingService){
        this.billingService = billingService;
    }

    @Override
    public void createBillingAccount(billingservice.BillingRequest billingRequest, StreamObserver<billingservice.BillingResponse> respObserver){
        log.info("========== RPC METHOD INVOKED ==========");

        log.info("Received billing request: {}", billingRequest.toString());

        //We can add our business logic here to create a billing account and return the response.
        //save to database, call other services, etc.
       BillingAccounts billingAcc = billingService.createBillingAccount(UUID.fromString(billingRequest.getPatientId()));
       log.info("billingAcc saved in DB nad returned: {}",billingAcc.toString());


        billingservice.BillingResponse response = billingservice.BillingResponse.newBuilder()
                .setAccountId(String.valueOf(billingAcc.getAccount_id()))
                .setStatus(billingAcc.getAccount_status())
                .build();
        log.info("response to be returned: {}",response);

        //onNext() method is used to send the response back to the client.
        respObserver.onNext(response);
        //onCompleted() method is used to indicate that the response has been sent and the RPC call is complete.
        respObserver.onCompleted();
    }
}

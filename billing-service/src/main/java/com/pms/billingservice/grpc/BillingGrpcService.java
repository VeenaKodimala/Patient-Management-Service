package com.pms.billingservice.grpc;


import billingservice.BillingServiceGrpc.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(BillingGrpcService.class);

    @Override
    public void createBillingAccount(billingservice.BillingRequest billingRequest, StreamObserver<billingservice.BillingResponse> respObserver){
        log.info("========== RPC METHOD INVOKED ==========");

        log.info("Received billing request: {}", billingRequest.toString());

        //We can add our business logic here to create a billing account and return the response.
        //save to database, call other services, etc.
        billingservice.BillingResponse response = billingservice.BillingResponse.newBuilder()
                .setAccountId("Acct12345")
                .setStatus("SUCCESS")
                .build();
        //onNext() method is used to send the response back to the client.
        respObserver.onNext(response);
        //onCompleted() method is used to indicate that the response has been sent and the RPC call is complete.
        respObserver.onCompleted();
    }
}

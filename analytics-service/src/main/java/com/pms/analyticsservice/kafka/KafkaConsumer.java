package com.pms.analyticsservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);

    @KafkaListener(topics = "patient", groupId = "analytics-service")
    public void consumerEvent(byte[] patientEvent){
        try {
            PatientEvent pe = PatientEvent.parseFrom(patientEvent);
            //Add the business logic here.
            log.info("Patient Event received from Producer, to Kafka consumer is, patient_id: {}, patient_name: {}, email: {}, account status: {}", pe.getPatientId(),pe.getPatientName(),pe.getPatientEmail(),pe.getEventType());

        } catch (InvalidProtocolBufferException e) {
            log.error("Exception occurred in consumerEvent: {}",e.getMessage());
        }
    }
}

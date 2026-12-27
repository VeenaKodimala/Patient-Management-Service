package com.pms.patientservice.kafka;
import com.pms.patientservice.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, byte[]> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(Patient p){
        PatientEvent patientEvent = PatientEvent.newBuilder().setPatientId(p.getUhid().toString()).setPatientEmail(p.getEmailId()).setPatientName(p.getPatientName()).setEventType("PATIENT_CREATED").build();
        log.info("Sending patient event to Kafka: {}", patientEvent);
        try{
            //Here we are converting the PatientEvent object to a byte array using the toByteArray() method provided by Protocol Buffers. This is necessary because it is easier to send and receive byte arrays over Kafka, and it also ensures that the data is serialized in a compact format.
           //the syntax is kafkaTemplate.send(topicname,key,value or message);
            kafkaTemplate.send("patient", patientEvent.toByteArray());

        } catch (Exception e){
            log.error("Error sending patient event to Kafka: {}", e.getMessage());
        }
    }

}

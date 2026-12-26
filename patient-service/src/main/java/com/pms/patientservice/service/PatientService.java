package com.pms.patientservice.service;

import billingservice.BillingResponse;
import com.pms.patientservice.dto.PatientRequestDTO;
import com.pms.patientservice.dto.PatientResponseDTO;
import com.pms.patientservice.exception.EmailAlreadyExistsException;
import com.pms.patientservice.exception.PatientNotFoundException;
import com.pms.patientservice.grpc.BillingServiceGRPCClient;
import com.pms.patientservice.kafka.KafkaProducer;
import com.pms.patientservice.mapper.PatientMapper;
import com.pms.patientservice.model.Patient;
import com.pms.patientservice.repository.PatientRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/*
* This is the service layer where business logic is implemented. @Service annotation is used to mark this class as a service provider.
* We will be creating a PatientRepo instance, which we will use to interact with the database .
* Dependency Injection has been implemented by using constructor injection, by getting the patient_repo object as parameter. */

@Service
public class PatientService {
    private static final Logger log = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepo patientRepo;
    private final BillingServiceGRPCClient billingServiceGRPCClient;
    private final KafkaProducer kafkaProducer;

    public PatientService(PatientRepo patient_repo, BillingServiceGRPCClient billingServiceGRPCClient,KafkaProducer kafkaProducer){
        this.patientRepo = patient_repo;
        this.billingServiceGRPCClient=billingServiceGRPCClient;
        this.kafkaProducer=kafkaProducer;

    }

    public List<PatientResponseDTO> getAllPatients(){
        try {
            List<Patient> patients = patientRepo.findAll();

            List<PatientResponseDTO> patientDTOs = patients.stream().map(patient -> PatientMapper.toPatientDTO(patient)).toList();
            return patientDTOs;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public PatientResponseDTO newPatient(PatientRequestDTO patientReqDTO){

        log.info("Creating new patient with email: {}", patientReqDTO);

        if(patientRepo.existsByEmailId(patientReqDTO.getEmail())){
            throw new EmailAlreadyExistsException("A patient with this email already exists: " + patientReqDTO.getEmail());
        }

        Patient p = patientRepo.save(PatientMapper.toPstientModel(patientReqDTO));

        BillingResponse patientAccCreationResponse = billingServiceGRPCClient.createPatientBillingAcc(p.getUhid().toString(), p.getPatientName(), p.getEmailId());

        log.info("Billing account creation response for patient {}: {}", p.getUhid(), patientAccCreationResponse);

        kafkaProducer.sendEvent(p);
        return PatientMapper.toPatientDTO(p);
    }

    public PatientResponseDTO updatePatient(UUID id,PatientRequestDTO patientRequestDTO){

        Patient p = patientRepo.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient doesn't Exists: ID: "+id));

        if(patientRepo.existsByEmailIdAndUhidNot(patientRequestDTO.getEmail(),id)){
            throw new EmailAlreadyExistsException("A patient with this email already exists: " + patientRequestDTO.getEmail());
        }
        p.setPatientName(patientRequestDTO.getPatient_name());
        p.setAddress(patientRequestDTO.getAddress());
        p.setDob(LocalDate.parse(patientRequestDTO.getDob()));
        p.setEmailId(patientRequestDTO.getEmail());

        Patient updatedPatient = patientRepo.save(p);
        return PatientMapper.toPatientDTO(updatedPatient);
    }

    public void deletePatient(UUID id){
        patientRepo.deleteById(id);
    }

}

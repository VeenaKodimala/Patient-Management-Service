package com.pms.patientservice.mapper;

import com.pms.patientservice.dto.PatientRequestDTO;
import com.pms.patientservice.dto.PatientResponseDTO;
import com.pms.patientservice.model.Patient;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;

public class PatientMapper {
    public static PatientResponseDTO toPatientDTO(Patient p){
        PatientResponseDTO patientDTO = new PatientResponseDTO();
        patientDTO.setUhid(p.getUhid().toString());
        patientDTO.setPatientName(p.getPatientName());
        patientDTO.setAddress(p.getAddress());
        patientDTO.setDob(p.getDob().toString());
        patientDTO.setEmail(p.getEmailId());
        return patientDTO;
    }

    public static Patient toPstientModel(PatientRequestDTO patientRequestDTO){
        Patient p = new Patient();
        p.setPatientName((patientRequestDTO.getPatient_name()));
        p.setEmailId(patientRequestDTO.getEmail());
        p.setAddress(patientRequestDTO.getAddress());
        p.setDob(LocalDate.parse(patientRequestDTO.getDob()));
        p.setRegDate(LocalDate.parse(patientRequestDTO.getReg_date()));

        return p;
    }
}

package com.pms.patientservice.controller;

import com.pms.patientservice.dto.PatientRequestDTO;
import com.pms.patientservice.dto.PatientResponseDTO;
import com.pms.patientservice.dto.validators.CreatePatientValidationGroup;
import com.pms.patientservice.repository.PatientRepo;
import com.pms.patientservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Validator;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ser.jdk.JDKKeySerializers;

import java.util.List;
import java.util.UUID;

/*This is the class that controlls patient-related endpoints. We are using PatientService to handle the business logic. We use dependency injection to provide an instance of PatientService to this controller.
 */

@RestController
//The below is the base URL for all the endpoints in this controller. All the endpoints will be prefixed with /api/v1/patients.
@RequestMapping("api/v1/patients")
@Tag(name = "Patient Controller", description = "Controller for managing patients")
public class PatientController {

    private final PatientService patientService;
    public PatientController(PatientService ps){
        this.patientService = ps;
    }
/* getAllPatients method will act as a getter and server of the req and resp from and to front-end. The response type ResponseEntity indicates the HTTP response with status code and the body of the response.
* GetMapping - @GetMapping in Spring is used to handle HTTP GET requests in RESTful web services. It maps a specific URL to a controller method that retrieves data from the server.  */

//This getMapping w/o parameters is for the baseURL /api/v1/patients. It will return a list of all patients in the database.We can give a specific URL in the getMapping annotation to handle requests for that URL. For example, we can use @GetMapping("/{id}") to handle requests for a specific patient by ID.Then, the combiner url will become /api/v1/patients/{id}. The {id} is a path variable that will be passed to the method as a parameter. We can use @PathVariable annotation to bind the path variable to the method parameter. For example, we can use public ResponseEntity<PatientResponseDTO> getPatientById(@PathVariable UUID id) to get a specific patient by ID.

    @GetMapping
    @Operation(summary = "Get all patients", description = "Retrieve a list of all patients in the database")
    public ResponseEntity<List<PatientResponseDTO>> getPatientsfromRepo(){

        List<PatientResponseDTO> patients = patientService.getAllPatients();

        //ok() method is a static factory method that creates a ResponseEntity with the HTTP status code 200 OK. The body() method sets the response body to the list of patients retrieved from the service layer.
        return ResponseEntity.ok().body(patients);

    }
    /*This is a post request, where the annotations @Valid is used to check if the data sent via request passes all the checks placed for each tag, in PatientRequestDTO. @RequestBody will convert the json request into PatientRequestDTO object. ResponseEntity<PatientResponseDTO> - this indicates the HTTP response with status code and the body of the response as PatientResponseDTO. */

    /*Validator is used to tell spring that the validations should be applied to each variable, according to the groups that we are sending as params, and the groups we tagged for each variable in the Request DTO. If both matches, then the validatin applies.
    * Default.class will be applied to the variables where no group is tagged, even this will happen, when we send Default.class as param. But this freedon we will not have with @Valid. Bu default, all the validations will be applied.*/
    @PostMapping("new-patient")
    @Operation(summary = "Create patient", description = "Create a new patient in the database")
    public ResponseEntity<PatientResponseDTO> createPatient(@Validated({Default.class, CreatePatientValidationGroup.class}) @RequestBody PatientRequestDTO patientRequestDTO){

           PatientResponseDTO patientResponseDTO = patientService.newPatient(patientRequestDTO);
        return ResponseEntity.ok().body(patientResponseDTO);

    }

    @PutMapping("/{id}")
    @Operation(summary = "Update patient", description = "Update an existing patient's information by ID")
    public ResponseEntity<PatientResponseDTO> updatePatient(@PathVariable UUID id, @Validated({Default.class}) @RequestBody PatientRequestDTO patientRequestDTO){

        PatientResponseDTO patientResponseDTO = patientService.updatePatient(id,patientRequestDTO);
        return ResponseEntity.ok().body(patientResponseDTO);
    }

    @Operation(summary = "Delete patient", description = "Delete an existing patient by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id){
        patientService.deletePatient(id);
        //build() method is used to create a ResponseEntity without a body. In this case, we are returning an empty response with the HTTP status code 200 OK, indicating that the deletion was successful.
        return ResponseEntity.ok().build();
    }


}

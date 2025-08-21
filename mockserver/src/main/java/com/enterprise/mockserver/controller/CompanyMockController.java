package com.enterprise.mockserver.controller;

import com.enterprise.mockserver.model.CompanyPayload;
import com.enterprise.mockserver.model.CompanyResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Random;

@RestController
@RequestMapping("/company")
public class CompanyMockController
{
    private final Random random = new Random();

    @PostMapping("/insert")
    public ResponseEntity<CompanyResponse> insertCompany(@RequestBody CompanyPayload payload) {
        return generateRandomResponse("insert");
    }

    @PutMapping("/update")
    public ResponseEntity<CompanyResponse> updateCompany(@RequestBody CompanyPayload payload) {
        return generateRandomResponse("update");
    }

    @DeleteMapping("/delete")
    public ResponseEntity<CompanyResponse> deleteCompany(@RequestBody CompanyPayload payload) {
        return generateRandomResponse("delete");
    }

    private ResponseEntity<CompanyResponse> generateRandomResponse(String operation) {
        CompanyResponse response = new CompanyResponse();
        int randomChoice = random.nextInt(9); // 0-8 for different response types

        switch (randomChoice) {
            case 0: // 200 OK
                response.setMessage("Company " + operation + " successful");
                response.setStatus("SUCCESS");
                return ResponseEntity.ok(response);

            case 1: // 201 Created
                response.setMessage("Company created successfully");
                response.setStatus("CREATED");
                return ResponseEntity.status(HttpStatus.CREATED).body(response);

            case 2: // 400 Bad Request
                response.setMessage("Invalid company data provided");
                response.setStatus("BAD_REQUEST");
                return ResponseEntity.badRequest().body(response);

            case 3: // 401 Unauthorized
                response.setMessage("Authentication required");
                response.setStatus("UNAUTHORIZED");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

            case 4: // 403 Forbidden
                response.setMessage("Access denied - insufficient permissions");
                response.setStatus("FORBIDDEN");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);

            case 5: // 404 Not Found
                response.setMessage("Company not found");
                response.setStatus("NOT_FOUND");
                return ResponseEntity.notFound().build();

            case 6: // 409 Conflict
                response.setMessage("Company already exists");
                response.setStatus("CONFLICT");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

            case 7: // 500 Internal Server Error
                response.setMessage("Internal server error occurred");
                response.setStatus("INTERNAL_ERROR");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

            case 8: // 503 Service Unavailable
                response.setMessage("Service temporarily unavailable");
                response.setStatus("SERVICE_UNAVAILABLE");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);

            default:
                response.setMessage("Company " + operation + " successful");
                response.setStatus("SUCCESS");
                return ResponseEntity.ok(response);
        }
    }
}

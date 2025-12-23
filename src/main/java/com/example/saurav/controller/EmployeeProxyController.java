package com.example.saurav.controller;

import com.example.saurav.feign.EmployeeClient;
import com.example.saurav.model.EmployeeDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Client-facing API that internally calls employee-service through Feign.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/client")
@Slf4j
public class EmployeeProxyController {

    private final EmployeeClient feignClient;

  /**
   * Example:
   *   GET http://localhost:8095/api/client/employees/E101
   */
  @GetMapping("/employees/{id}")
  public EmployeeDto getEmployee(@PathVariable String id) {
    // Feign will do HTTP call to employee-service and return the deserialized DTO.
      log.info("Before calling employee service through Feign");
    return feignClient.getEmployee(id);
  }
}

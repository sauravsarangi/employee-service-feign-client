package com.example.saurav.feign;

import com.example.saurav.model.EmployeeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign interface: looks like a normal Spring MVC client, but behind the scenes
 * it makes HTTP calls to employee-service.
 */
@FeignClient(
        name = "employeeClient",
        url = "${employee.service.url}",
        configuration = EmployeeFeignConfig.class,
        fallbackFactory = EmployeeClientFallbackFactory.class
)
public interface EmployeeClient {

    @GetMapping("/api/employees/{id}")
    EmployeeDto getEmployee(@PathVariable("id") String id);
}

//package com.crm.crmapp.repository;
//
//import com.crm.crmapp.entity.Department;
//import com.crm.crmapp.entity.Employee;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.test.context.ActiveProfiles;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@DataJpaTest
//@ActiveProfiles("test")
//class EmployeeRepositoryTest {
//
//    @Autowired
//    private EmployeeRepository employeeRepository;
//
//    @Autowired
//    private DepartmentRepository departmentRepository;
//
//    @Test
//    void findByEmail_shouldReturnEmployee_whenEmailExists() {
//        Employee employee = Employee.builder()
//                .firstName("Nadia").lastName("Cherkaoui")
//                .email("nadia.cherkaoui@example.com")
//                .hireDate(LocalDate.of(2023, 5, 1))
//                .baseSalary(7500.0)
//                .build();
//        employeeRepository.save(employee);
//
//        Optional<Employee> found = employeeRepository.findByEmail("nadia.cherkaoui@example.com");
//
//        assertThat(found).isPresent();
//        assertThat(found.get().getFirstName()).isEqualTo("Nadia");
//    }
//
//    @Test
//    void existsByEmail_shouldReturnFalse_whenNoMatch() {
//        assertThat(employeeRepository.existsByEmail("nobody@example.com")).isFalse();
//    }
//
//    @Test
//    void search_shouldMatchOnFirstLastNameOrEmail_caseInsensitive() {
//        employeeRepository.save(Employee.builder()
//                .firstName("Karim").lastName("Fassi").email("karim.fassi@example.com").build());
//        employeeRepository.save(Employee.builder()
//                .firstName("Leila").lastName("Idrissi").email("leila.idrissi@example.com").build());
//
//        List<Employee> results = employeeRepository.search("karim");
//
//        assertThat(results).hasSize(1);
//        assertThat(results.get(0).getLastName()).isEqualTo("Fassi");
//    }
//
//    @Test
//    void findByDepartmentId_shouldReturnOnlyEmployeesInThatDepartment() {
//        Department it = departmentRepository.save(Department.builder().name("IT").build());
//        Department hr = departmentRepository.save(Department.builder().name("HR").build());
//
//        employeeRepository.save(Employee.builder().firstName("A").lastName("B").email("a@x.com").department(it).build());
//        employeeRepository.save(Employee.builder().firstName("C").lastName("D").email("c@x.com").department(hr).build());
//
//        List<Employee> itEmployees = employeeRepository.findByDepartmentId(it.getId());
//
//        assertThat(itEmployees).hasSize(1);
//        assertThat(itEmployees.get(0).getEmail()).isEqualTo("a@x.com");
//    }
//}

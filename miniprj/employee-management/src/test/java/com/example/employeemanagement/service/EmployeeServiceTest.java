package com.example.employeemanagement.service;

import com.example.employeemanagement.config.AppConfig;
import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Module 4/5/7: Unit test cho EmployeeService (CRUD + tìm kiếm + ngoại lệ).
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private DepartmentRepository departmentRepository;

    private EmployeeService employeeService;

    private Department itDepartment;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository, departmentRepository,
                new UtilityService(), AppConfig.configuredModelMapper());
        itDepartment = new Department("IT", "Phòng công nghệ thông tin");
        itDepartment.setId(1L);
        employee = new Employee("EMP-2026-1", "Nguyen Van An", "an@example.com", itDepartment);
        employee.setId(1L);
    }

    @Test
    void create_generatesCodeAndSaves() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(itDepartment));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        EmployeeResponse result = employeeService.create(new EmployeeRequest("  nguyen  van  AN ", "an@example.com", 1L));

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.name()).isEqualTo("Nguyen Van An");
        assertThat(result.code()).startsWith("EMP-");
        assertThat(result.departmentName()).isEqualTo("IT");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void create_doesNotMapDepartmentIdIntoEntityId() {
        // Regression: ModelMapper có thể gán departmentId (Long) vào id (Long) do tên gần giống.
        // Entity mới phải có id = null để JPA coi là transient và thực hiện INSERT.
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(itDepartment));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        employeeService.create(new EmployeeRequest("Nguyen Van An", "an@example.com", 1L));

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getDepartment().getId()).isEqualTo(1L);
    }

    @Test
    void findById_returnsEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponse result = employeeService.findById(1L);

        assertThat(result.name()).isEqualTo("Nguyen Van An");
        assertThat(result.email()).isEqualTo("an@example.com");
    }

    @Test
    void findById_throws404WhenMissing() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Employee not found with id");
    }

    @Test
    void findAll_searchByNameOnly() {
        when(employeeRepository.findByNameContainingIgnoreCase("an")).thenReturn(List.of(employee));

        List<EmployeeResponse> results = employeeService.findAll("an", null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).name()).isEqualTo("Nguyen Van An");
        verify(employeeRepository).findByNameContainingIgnoreCase("an");
    }

    @Test
    void findAll_searchByDepartmentOnly() {
        when(employeeRepository.findByDepartmentId(1L)).thenReturn(List.of(employee));

        List<EmployeeResponse> results = employeeService.findAll(null, 1L);

        assertThat(results).hasSize(1);
        verify(employeeRepository).findByDepartmentId(1L);
    }

    @Test
    void findAll_searchByNameAndDepartment() {
        when(employeeRepository.findByNameContainingIgnoreCaseAndDepartmentId("an", 1L))
                .thenReturn(List.of(employee));

        List<EmployeeResponse> results = employeeService.findAll("an", 1L);

        assertThat(results).hasSize(1);
        verify(employeeRepository).findByNameContainingIgnoreCaseAndDepartmentId("an", 1L);
    }

    @Test
    void findAll_noFilterReturnsAll() {
        when(employeeRepository.findAll()).thenReturn(List.of(employee));

        List<EmployeeResponse> results = employeeService.findAll(null, null);

        assertThat(results).hasSize(1);
        verify(employeeRepository).findAll();
    }

    @Test
    void update_changesFieldsAndSaves() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(itDepartment));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponse result = employeeService.update(1L,
                new EmployeeRequest("Tran Thi Binh", "binh@example.com", 1L));

        assertThat(result.name()).isEqualTo("Tran Thi Binh");
        assertThat(result.email()).isEqualTo("binh@example.com");
        verify(employeeRepository).save(employee);
    }

    @Test
    void delete_removesExistingEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.delete(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void delete_notFoundThrows() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void count_delegatesToRepository() {
        when(employeeRepository.count()).thenReturn(5L);

        assertThat(employeeService.count()).isEqualTo(5L);
        verify(employeeRepository).count();
    }
}
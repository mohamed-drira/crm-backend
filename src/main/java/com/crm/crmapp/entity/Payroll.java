package com.crm.crmapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "payrolls")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    private Double baseSalary;

    @Builder.Default
    private Double bonuses = 0.0;

    @Builder.Default
    private Double deductions = 0.0;

    @Builder.Default
    private Double overtimeHours = 0.0;

    private Double netSalary;

    @Builder.Default
    private LocalDate generatedDate = LocalDate.now();
}

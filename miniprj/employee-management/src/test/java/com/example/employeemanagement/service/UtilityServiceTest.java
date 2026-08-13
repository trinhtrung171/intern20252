package com.example.employeemanagement.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Module 2 - Lab 2: Unit test cho UtilityService (chuẩn hóa tên, sinh mã nhân viên).
 */
class UtilityServiceTest {

    private final UtilityService utilityService = new UtilityService();

    @Test
    void formatName_trimsAndCapitalizesWords() {
        assertThat(utilityService.formatName("  nguyen  van  AN ")).isEqualTo("Nguyen Van An");
        assertThat(utilityService.formatName("tran thi binh")).isEqualTo("Tran Thi Binh");
        assertThat(utilityService.formatName("LE")).isEqualTo("Le");
    }

    @Test
    void formatName_handlesBlank() {
        assertThat(utilityService.formatName(null)).isNull();
        assertThat(utilityService.formatName("   ")).isBlank();
    }

    @Test
    void generateEmployeeCode_hasExpectedPrefixAndSuffix() {
        assertThat(utilityService.generateEmployeeCode()).startsWith("EMP-");
        assertThat(utilityService.generateEmployeeCode()).hasSizeGreaterThan(10);
        assertThat(utilityService.generateEmployeeCode(1)).isEqualTo("EMP0001");
        assertThat(utilityService.generateEmployeeCode(42)).isEqualTo("EMP0042");
    }

    @Test
    void normalizeEmail_lowercasesAndTrims() {
        assertThat(utilityService.normalizeEmail("  An.Nguyen@Example.COM ")).isEqualTo("an.nguyen@example.com");
        assertThat(utilityService.normalizeEmail(null)).isNull();
    }
}
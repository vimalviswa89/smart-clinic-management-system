package com.smartclinic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmartClinicSmokeTest {

    @Test
    void applicationClassIsLoadable() {
        assertEquals("com.smartclinic.SmartClinicApplication", SmartClinicApplication.class.getName());
    }
}

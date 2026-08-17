package com.ezviz.aiot.safety;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EzvizAiotSafetyApplicationTests {

    @Test
    void applicationClassLoads() {
        assertThat(EzvizAiotSafetyApplication.class).isNotNull();
    }
}

package com.example.signaldesk;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
class SignaldeskApplicationTests {

	@Test
	void applicationClassLoads() {
		assertNotNull(SignaldeskApplication.class);
	}

}

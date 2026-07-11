package com.dispatchcore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DispatchCore — Order Fulfillment & Inventory Management Platform.
 *
 * Entry point only. No business logic lives here — see PRD.md / TAD.md
 * for the module boundaries this application is built around.
 */
@SpringBootApplication
public class DispatchCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(DispatchCoreApplication.class, args);
    }
}

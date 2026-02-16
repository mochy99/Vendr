package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class CustomerTest {
    Customer testCustomer;
    
    @BeforeEach
    void runBefore() {
        testCustomer = new Customer("test", 123456789, "test@ubc.ca");
    }

    @Test
    void constructorTest() {
        assertEquals("test", testCustomer.getName());
        assertEquals(123456789, testCustomer.getPhone());
        assertEquals("test@ubc.ca", testCustomer.getEmail());

    }

    @Test
    void toStringTest() {
        String expectedString = "{name:test, email:test@ubc.ca, phone:123456789}";
        assertEquals(expectedString, testCustomer.toString());
    }
}

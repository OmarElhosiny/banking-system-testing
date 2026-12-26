package com.banking.state;

import com.banking.controller.AdminController;
import com.banking.model.Client;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AccountStateTransitionTest {

    private final AdminController admin = new AdminController();

    // Correct State + Satisfied Guard Condition

    @Test
    void TC01_VerifyValidKYC() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertTrue(admin.verify(client, true));
        assertEquals("Verified", client.getStatus());
    }


    @Test
    void TC02_RejectInvalidDocuments() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertTrue(admin.reject(client, true, false));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC03_RejectTimeout() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertTrue(admin.reject(client, false, true));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC04_RejectBothReasons() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertTrue(admin.reject(client, true, true));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC05_SuspendWithViolation() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertTrue(admin.suspend(client, true));
        assertEquals("Suspended", client.getStatus());
    }


    @Test
    void TC06_AppealWithPayment() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertTrue(admin.appeal(client, true, true));
        assertEquals("Verified", client.getStatus());
    }


    @Test
    void TC07_CloseVerified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertTrue(admin.close(client, true));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC08_CloseSuspended() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertTrue(admin.close(client, true));
        assertEquals("Closed", client.getStatus());
    }


    // Correct State + Unsatisfied Guard Condition

    @Test
    void TC09_VerifyWithoutKYC() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertFalse(admin.verify(client, false));
        assertEquals("Unverified", client.getStatus());
    }


    @Test
    void TC10_RejectWithoutReason() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertFalse(admin.reject(client, false, false));
        assertEquals("Unverified", client.getStatus());
    }


    @Test
    void TC11_SuspendWithoutViolation() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertFalse(admin.suspend(client, false));
        assertEquals("Verified", client.getStatus());
    }


    @Test
    void TC12_AppealWithoutPayment() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.appeal(client, true, false));
        assertEquals("Suspended", client.getStatus());
    }


    @Test
    void TC13_PaymentWithoutAppeal() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.appeal(client, false, true));
        assertEquals("Suspended", client.getStatus());
    }


    @Test
    void TC14_NoAppealNoPayment() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.appeal(client, false, false));
        assertEquals("Suspended", client.getStatus());
    }


    @Test
    void TC15_CloseVerifiedWithoutApproval() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertFalse(admin.close(client, false));
        assertEquals("Verified", client.getStatus());
    }


    @Test
    void TC16_CloseSuspendedWithoutApproval() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.close(client, false));
        assertEquals("Suspended", client.getStatus());
    }


    // Incorrect State + Satisfied Guard Condition


    @Test
    void TC17_SuspendFromUnverified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertFalse(admin.suspend(client, true));
        assertEquals("Unverified", client.getStatus());
    }


    @Test
    void TC18_AppealFromUnverified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertFalse(admin.appeal(client, true, true));
        assertEquals("Unverified", client.getStatus());
    }


    @Test
    void TC19_CloseFromUnverified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertFalse(admin.close(client, true));
        assertEquals("Unverified", client.getStatus());
    }



    @Test
    void TC20_VerifyFromVerified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertFalse(admin.verify(client, true));
        assertEquals("Verified", client.getStatus());
    }


    @Test
    void TC21_RejectFromVerified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertFalse(admin.reject(client, true, false));
        assertEquals("Verified", client.getStatus());
    }


    @Test
    void TC22_AppealFromVerified() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertFalse(admin.appeal(client, true, true));
        assertEquals("Verified", client.getStatus());
    }



    @Test
    void TC23_VerifyFromSuspended() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.verify(client, true));
        assertEquals("Suspended", client.getStatus());
    }


    @Test
    void TC24_RejectFromSuspended() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.reject(client, true, false));
        assertEquals("Suspended", client.getStatus());
    }


    @Test
    void TC25_SuspendFromSuspended() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.suspend(client, true));
        assertEquals("Suspended", client.getStatus());
    }



    @Test
    void TC26_VerifyFromClosed() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Closed", 700);

        assertFalse(admin.verify(client, true));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC27_RejectFromClosed() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Closed", 700);

        assertFalse(admin.reject(client, true, false));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC28_SuspendFromClosed() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Closed", 700);

        assertFalse(admin.suspend(client, true));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC29_AppealFromClosed() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Closed", 700);

        assertFalse(admin.appeal(client, true, true));
        assertEquals("Closed", client.getStatus());
    }


    @Test
    void TC30_CloseFromClosed() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Closed", 700);

        assertFalse(admin.close(client, true));
        assertEquals("Closed", client.getStatus());
    }




    @Test
    void TC31_StateTransitionSequence() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertTrue(admin.verify(client, true));
        assertEquals("Verified", client.getStatus());

        assertTrue(admin.suspend(client, true));
        assertEquals("Suspended", client.getStatus());

        assertTrue(admin.appeal(client, true, true));
        assertEquals("Verified", client.getStatus());

        assertTrue(admin.close(client, true));
        assertEquals("Closed", client.getStatus());
    }
}
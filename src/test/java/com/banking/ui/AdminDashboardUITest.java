package com.banking.ui;
import com.banking.controller.AdminController;
import com.banking.model.AuditLog;
import com.banking.model.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class AdminDashboardUITest {

    private AdminDashboard dashboard;
    private AuditLog log;
    private Client client;


    @BeforeEach
    void setUp() {

        log = new AuditLog();

        dashboard = new AdminDashboard(new AdminController(), log);

        client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);
    }



    @Test
    void UI01_UnverifiedButtons() {

        assertTrue(dashboard.isActionEnabled(client, "Verify"));
        assertTrue(dashboard.isActionEnabled(client, "Reject"));

        assertFalse(dashboard.isActionEnabled(client, "Suspend"));
        assertFalse(dashboard.isActionEnabled(client, "Appeal"));
        assertFalse(dashboard.isActionEnabled(client, "Close"));
    }


    @Test
    void UI02_VerifiedButtons() {

        client.setStatus("Verified");

        assertFalse(dashboard.isActionEnabled(client, "Verify"));
        assertFalse(dashboard.isActionEnabled(client, "Reject"));

        assertTrue(dashboard.isActionEnabled(client, "Suspend"));

        assertFalse(dashboard.isActionEnabled(client, "Appeal"));

        assertTrue(dashboard.isActionEnabled(client, "Close"));
    }


    @Test
    void UI03_SuspendedButtons() {

        client.setStatus("Suspended");

        assertFalse(dashboard.isActionEnabled(client, "Verify"));
        assertFalse(dashboard.isActionEnabled(client, "Reject"));
        assertFalse(dashboard.isActionEnabled(client, "Suspend"));

        assertTrue(dashboard.isActionEnabled(client, "Appeal"));
        assertTrue(dashboard.isActionEnabled(client, "Close"));
    }


    @Test
    void UI04_ClosedButtons() {

        client.setStatus("Closed");

        assertFalse(dashboard.isActionEnabled(client, "Verify"));
        assertFalse(dashboard.isActionEnabled(client, "Reject"));
        assertFalse(dashboard.isActionEnabled(client, "Suspend"));
        assertFalse(dashboard.isActionEnabled(client, "Appeal"));
        assertFalse(dashboard.isActionEnabled(client, "Close"));
    }



    @Test
    void UI05_DisabledActionIsBlocked() {

        client.setStatus("Closed");

        assertFalse(dashboard.appeal(client, true, true));

        assertEquals("Closed", client.getStatus());
    }


    @Test
    void UI06_AppealWithoutFeeIsBlocked() {

        client.setStatus("Suspended");

        assertTrue(dashboard.isActionEnabled(client, "Appeal"));

        assertFalse(dashboard.appeal(client, true, false));

        assertEquals("Suspended", client.getStatus());

        assertEquals(1, log.getEntries().size());

        AuditLog.Entry entry = log.getEntries().get(0);

        assertEquals("Appeal", entry.action());
        assertFalse(entry.success());

        assertEquals("Suspended", entry.before());
        assertEquals("Suspended", entry.after());
    }




    @Test
    void UI07_VerifyUpdatesButtonsAndLog() {

        assertTrue(dashboard.verify(client, true));

        assertEquals("Verified", client.getStatus());

        assertFalse(dashboard.isActionEnabled(client, "Verify"));
        assertTrue(dashboard.isActionEnabled(client, "Suspend"));

        assertEquals(1, log.getEntries().size());

        AuditLog.Entry entry = log.getEntries().get(0);

        assertEquals("ACC-1001", entry.clientId());
        assertEquals("Verify", entry.action());
        assertEquals("Unverified", entry.before());
        assertEquals("Verified", entry.after());

        assertTrue(entry.success());
    }
}
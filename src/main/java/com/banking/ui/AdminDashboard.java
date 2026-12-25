package com.banking.ui;

import com.banking.controller.AdminController;
import com.banking.model.AuditLog;
import com.banking.model.Client;
import java.util.function.BooleanSupplier;

public class AdminDashboard {
    private final AdminController controller;
    private final AuditLog log;

    public AdminDashboard(AdminController controller, AuditLog log) {
        this.controller = controller;
        this.log = log;
    }

    public boolean isActionEnabled(Client client, String action) {
        if (client == null || action == null) return false;
        String status = client.getStatus();
        return switch (action) {
            case "Verify", "Reject" -> "Unverified".equals(status);
            case "Suspend" -> "Verified".equals(status);
            case "Appeal" -> "Suspended".equals(status);
            case "Close" -> "Verified".equals(status) || "Suspended".equals(status);
            default -> false;
        };
    }

    private boolean perform(Client client, String action, BooleanSupplier operation) {
        if (client == null) return false;
        String before = client.getStatus();
        boolean success = isActionEnabled(client, action) && operation.getAsBoolean();
        log.record(client.getClientId(), action, before, client.getStatus(), success);
        return success;
    }

    public boolean verify(Client client, boolean kycVerified) {
        return perform(client, "Verify", () -> controller.verify(client, kycVerified));
    }

    public boolean reject(Client client, boolean invalidDocuments, boolean timeout) {
        return perform(client, "Reject", () -> controller.reject(client, invalidDocuments, timeout));
    }

    public boolean suspend(Client client, boolean violationDetected) {
        return perform(client, "Suspend", () -> controller.suspend(client, violationDetected));
    }

    public boolean appeal(Client client, boolean appealSubmitted, boolean feePaid) {
        return perform(client, "Appeal", () -> controller.appeal(client, appealSubmitted, feePaid));
    }

    public boolean close(Client client, boolean closureApproved) {
        return perform(client, "Close", () -> controller.close(client, closureApproved));
    }
}

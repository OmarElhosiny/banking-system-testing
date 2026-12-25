package com.banking.controller;

import com.banking.model.Client;

public class AdminController {

    public boolean verify(Client client, boolean kycVerified) {

        if (client == null) {
            return false;
        }

        if (!"Unverified".equals(client.getStatus()) || !kycVerified) {
            return false;
        }
        client.setStatus("Verified");
        return true;
    }


    public boolean reject(Client client, boolean invalidDocuments,
                          boolean timeout) {

        if (client == null) {
            return false;
        }

        if (!"Unverified".equals(client.getStatus())) {
            return false;
        }

        if (!invalidDocuments && !timeout) {
            return false;
        }

        client.setStatus("Closed");
        return true;
    }


    public boolean suspend(Client client, boolean violationDetected) {

        if (client == null) {
            return false;
        }

        if (!"Verified".equals(client.getStatus()) || !violationDetected) {
            return false;
        }

        client.setStatus("Suspended");
        return true;
    }


    public boolean appeal(Client client, boolean appealSubmitted,
                          boolean feePaid) {

        if (client == null) {
            return false;
        }

        if (!"Suspended".equals(client.getStatus())) {
            return false;
        }

        if (!appealSubmitted || !feePaid) {
            return false;
        }

        client.setStatus("Verified");
        return true;
    }


    public boolean close(Client client, boolean closureApproved) {

        if (client == null) {
            return false;
        }

        if (!"Verified".equals(client.getStatus())
                && !"Suspended".equals(client.getStatus())) {
            return false;
        }

        if (!closureApproved) {
            return false;
        }

        client.setStatus("Closed");
        return true;
    }
}
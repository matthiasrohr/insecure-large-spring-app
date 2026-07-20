package com.example.appsecverificationtarget.csrf;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ContactPreferenceStore {

    private final Map<String, String> contactByUser = new ConcurrentHashMap<>();

    public String get(String username) {
        return contactByUser.getOrDefault(username, username + "@orderdesk.local");
    }

    public void update(String username, String contactEmail) {
        contactByUser.put(username, contactEmail);
    }
}

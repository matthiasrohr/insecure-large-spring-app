package com.example.appsecverificationtarget.clean;

public record CleanProjectResponse(Long id, String ownerUsername, String name, String referenceCode) {

    public static CleanProjectResponse from(CleanProject project) {
        return new CleanProjectResponse(
                project.getId(),
                project.getOwnerUsername(),
                project.getName(),
                project.getReferenceCode()
        );
    }
}

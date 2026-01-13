package com.task.fileapp.model;

public record FileMetadata(
        String customer,
        String type,
        String date,
        String path
) {}
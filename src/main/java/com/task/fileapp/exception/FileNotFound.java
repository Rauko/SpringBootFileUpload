package com.task.fileapp.exception;

public class FileNotFound extends RuntimeException {
    public FileNotFound(String message){
        super(message);
    }
}

package com.task.fileapp.controller;

import com.task.fileapp.model.FileMetadata;
import com.task.fileapp.service.FileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService service;

    public FileController(FileService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileMetadata> upload(@RequestParam("file") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(service.uploadFile(file,false));
    }

    @PostMapping("/replace")
    public ResponseEntity<FileMetadata> replace(@RequestParam("file") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(service.uploadFile(file,true));
    }

    @GetMapping("/{name}")
    public ResponseEntity<String> getFile(@PathVariable String name) throws IOException {
        return ResponseEntity.ok(service.getFile(name));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) throws IOException {
        service.deleteFile(name);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-date/{date}")
    public List<String> getByDate(@PathVariable String date) throws IOException {
        return service.findByDate(date);
    }

    @GetMapping("/by-customer/{customer}")
    public List<String> getByCustomer(@PathVariable String customer) throws IOException {
        return service.findByCustomer(customer);
    }

    @GetMapping("/by-type/{type}")
    public List<String> getByType(@PathVariable String type) throws IOException {
        return service.findByType(type);
    }
}
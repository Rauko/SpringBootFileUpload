package com.task.fileapp.service;

import com.task.fileapp.model.FileMetadata;
import org.json.JSONObject;
import org.json.XML;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

@Service
public class FileService{

    private static final Path STORAGE = Paths.get("storage");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^([\\w-]+)_([\\w-]+)_((\\d{2}-\\d{2}-\\d{4})|(\\d{4}-\\d{2}-\\d{2}))\\.xml$");

    public FileService() throws IOException {
        if (!Files.exists(STORAGE)) Files.createDirectories(STORAGE); {}
    }

    public FileMetadata uploadFile(MultipartFile file, boolean replace) throws IOException {
        Matcher matcher = NAME_PATTERN.matcher(file.getOriginalFilename());
        if(!matcher.matches())
            throw new IllegalArgumentException("Invalid file name format. Expected customer_type_date.xml");

        Path target = STORAGE.resolve(file.getOriginalFilename());
        if (Files.exists(target) && !replace)
            throw new com.task.fileapp.exception.FileAlreadyExistException("File already exists:" + file.getOriginalFilename());

        String xmlContent = new String(file.getBytes());
        JSONObject json = XML.toJSONObject(xmlContent);

        Files.writeString(target, json.toString(2),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return new FileMetadata(
                matcher.group(1),
                matcher.group(2),
                matcher.group(3),
                target.toString());
    }

    public String getFile(String name) throws IOException {
        Path path = STORAGE.resolve(name);
        if (!Files.exists(path))
            throw new FileNotFoundException("File not found: " + name);
        return Files.readString(path);
    }

    public void deleteFile(String name) throws IOException {
        Path path = STORAGE.resolve(name);
        if (!Files.exists(path))
            throw new FileNotFoundException("File not found: " + name);
        Files.delete(path);
    }

    private List<String> filterFiles(java.util.function.Predicate<String> predicate) throws IOException {
        try(var stream = Files.list(STORAGE)) {
            return stream.map(p -> p.getFileName().toString())
                    .filter(predicate)
                    .collect(Collectors.toList());
        }
    }

    public List<String> findByDate(String date) throws IOException {
        return filterFiles(f -> f.contains(("_" + date + ".xml")));
    }

    public List<String> findByCustomer(String customer) throws IOException {
        return filterFiles(f -> f.contains(customer + "_"));
    }

    public List<String> findByType(String type) throws IOException {
        return filterFiles(f -> f.contains(".*_" + type + "_.*\\.xml"));
    }
}
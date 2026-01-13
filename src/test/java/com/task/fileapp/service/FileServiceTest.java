package com.task.fileapp.service;

import com.task.fileapp.model.FileMetadata;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockMultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class FileServiceTest {

    private FileService fileService;
    private static final Path TEST_DIR =  Paths.get("storage");

    @BeforeAll
    void setup() throws IOException {
        fileService = new FileService();
        if (Files.exists(TEST_DIR)){
            Files.walk(TEST_DIR)
                    .map(Path::toFile)
                    .forEach(java.io.File::delete);
        }
        Files.createDirectories(TEST_DIR);
    }

    @BeforeAll
    void cleanStorage() throws IOException {
        if(!Files.exists(TEST_DIR)) return;

        try (var stream = Files.walk(TEST_DIR)) {
            stream.forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    @AfterAll
    void cleanUp() throws IOException {
        try(var stream = Files.list(TEST_DIR)){
            stream.forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {}
            });
        }
    }

    @Test //1
    void uploadFile_shouldSaveAndConvertXmlToJson() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "john_invoice_01-12-2026.xml",
                "application/xml",
                "<root><name>Test</name></root>".getBytes()
        );

        FileMetadata metadata = fileService.uploadFile(file, false);

        assertNotNull(metadata);
        assertTrue(Files.exists(Paths.get(metadata.path())));
        String content = Files.readString(Paths.get(metadata.path()));
        assertTrue(content.contains("\"root\""));
    }

    @Test //2
    void uploadFile_shouldThrowIfFileExists() throws IOException {
        String xml = "<x>data</x>";
        MockMultipartFile file = new MockMultipartFile (
                "file",
                "alex_report_10-10-2025.xml",
                "application/xml",
                xml.getBytes()
        );

        fileService.uploadFile(file, false);
        assertThrows(
                com.task.fileapp.exception.FileAlreadyExistException.class,
                () -> fileService.uploadFile(file, false)
        );
    }

    @Test //3
    void replaceFile_shouldReplaceFile() throws IOException {

        Files.deleteIfExists(TEST_DIR.resolve("some_note_08-01-2025.xml"));   // idk why but it helped...
                                                                                    // @BeforeAll cleanStorage didn't
                                                                                    // solve the situation

        String xmlOld = "<data>old</data>";
        String xmlNew = "<data>new</data>";
        MockMultipartFile fileOld = new MockMultipartFile(
                "file",
                "some_note_08-01-2025.xml",
                "application/xml",
                xmlOld.getBytes()
        );
        MockMultipartFile fileNew = new MockMultipartFile(
                "file",
                "some_note_08-01-2025.xml",
                "application/xml",
                xmlNew.getBytes()
        );

        fileService.uploadFile(fileOld, false);
        fileService.uploadFile(fileNew, true);

        String content = Files.readString(TEST_DIR.resolve("some_note_08-01-2025.xml"));
        assertTrue(content.contains("new"));
    }

    @Test //4
    void deleteFile_shouldDeleteFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "some_doc_15-07-2026.xml",
                "application/xml",
                "<x>1</x>".getBytes()
        );
        fileService.uploadFile(file, false);
        fileService.deleteFile("some_doc_15-07-2026.xml");

        assertFalse(Files.exists(TEST_DIR.resolve("some_doc_15-07-2026.xml")));
    }

    @Test //5
    void deleteFile_shouldThrowIfNotFound() throws IOException {
        assertThrows(FileNotFoundException.class,  () -> fileService.deleteFile("missing.xml"));
    }

    @Test //6
    void getFile_shouldReturnFileContent() throws IOException {
        MockMultipartFile file = new MockMultipartFile (
                "file",
                "alex_doc_19-12-2025.xml",
                "application/xml",
                "<a>1</a>".getBytes()
        );
        fileService.uploadFile(file, false);

        String json = fileService.getFile("alex_doc_19-12-2025.xml");
        assertTrue(json.contains("\"a\""));
    }

    @Test //7
    void findByCustomer_shouldReturnFiles() throws IOException {
        MockMultipartFile file1 = new MockMultipartFile(
                "file",
                "some_doc_08-01-2025.xml",
                "application/xml",
                "<x>1</x>".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
                "file",
                "some_note_08-01-2025.xml",
                "application/xml",
                "<x>2</x>".getBytes()
        );
        fileService.uploadFile(file1, false);
        fileService.uploadFile(file2, false);

        List<String> files = fileService.findByCustomer("some");
        assertEquals(2, files.size());
    }

    @Test //8
    void invalidFileName_shouldThrowError() {
        MockMultipartFile bad = new MockMultipartFile(
                "file",
                "totallyWrongName.xml",
                "application/xml",
                "<x>1</x>".getBytes()
        );
        assertThrows(IllegalArgumentException.class, () -> fileService.uploadFile(bad, false));
    }
}

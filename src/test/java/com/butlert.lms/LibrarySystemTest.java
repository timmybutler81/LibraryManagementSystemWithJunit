package com.butlert.lms;

import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LibrarySystemTest {

    private LibrarySystem system;

    @BeforeEach
    void setUp() {
        system = new LibrarySystem();
    }

    @Test
    void addPatron_addsToListAndFindWorks() {
        system.addPatron(1, "Tim", "123 Main St", 10.50);

        Patron found = system.findPatronById(1);
        assertNotNull(found);
        assertEquals(1, found.getId());
        // If Patron has getName/getAddress/getOverdueFine, you can assert those too:
        // assertEquals("Tim", found.getName());
    }

    @Test
    void findPatronById_returnsNullWhenNotFound() {
        assertNull(system.findPatronById(999));
    }

    @Test
    void removePatron_removesExistingPatron() {
        system.addPatron(10, "Alice", "1 Apple Rd", 0.0);
        assertNotNull(system.findPatronById(10));

        system.removePatron(10);

        assertNull(system.findPatronById(10));
    }

    @Test
    void removePatron_whenPatronDoesNotExist_doesNotThrow() {
        assertDoesNotThrow(() -> system.removePatron(12345));
        assertNull(system.findPatronById(12345));
    }

    @Test
    void loadPatronsFromFile_success_addsAllPatrons() throws IOException {
        Path tempFile = Files.createTempFile("patrons", ".txt");

        Files.writeString(tempFile,
                "1234567 - Tim Butler - 123 Main St - 10.50\n" +
                        "7654321 - Sarah Smith - 456 Oak Ave - 0.00\n"
        );

        boolean result = system.loadPatronsFromFile(tempFile.toString());

        assertTrue(result);
        assertNotNull(system.findPatronById(1234567));
        assertNotNull(system.findPatronById(7654321));

        Files.deleteIfExists(tempFile);
    }

    @Test
    void loadPatronsFromFile_missingFile_returnsFalse() {
        boolean result = system.loadPatronsFromFile("C:/this/file/does/not/exist.txt");
        assertFalse(result);
    }

    @Test
    void loadPatronsFromFile_badFormat_missingFields_returnsFalseAndAddsNothing() throws IOException {
        Path tempFile = Files.createTempFile("patrons-bad", ".txt");
        // Only 3 parts instead of 4
        Files.writeString(tempFile, "1 - Tim Butler - 123 Main St\n");

        boolean result = system.loadPatronsFromFile(tempFile.toString());

        assertFalse(result);
        assertNull(system.findPatronById(1));

        Files.deleteIfExists(tempFile);
    }

    @Test
    void loadPatronsFromFile_duplicateIdInExistingList_returnsFalse() throws IOException {
        // Existing patron in system
        system.addPatron(1, "Existing", "Somewhere", 1.0);

        Path tempFile = Files.createTempFile("patrons-dup", ".txt");
        // Duplicate id 1
        Files.writeString(tempFile, "1 - Tim Butler - 123 Main St - 10.50\n");

        boolean result = system.loadPatronsFromFile(tempFile.toString());

        assertFalse(result);

        Files.deleteIfExists(tempFile);
    }

    @Test
    void loadPatronsFromFile_invalidData_returnsFalseAndAddsNothing() throws IOException {
        Path tempFile = Files.createTempFile("patrons-invalid", ".txt");
        // Example invalid ID (depends on your Validator rules)
        Files.writeString(tempFile, "ABC - Tim Butler - 123 Main St - 10.50\n");

        boolean result = system.loadPatronsFromFile(tempFile.toString());

        assertFalse(result);
        assertNull(system.findPatronById(0)); // just verifying nothing was added

        Files.deleteIfExists(tempFile);
    }
}

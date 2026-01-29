package com.butlert.lms;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private final PrintStream originalOut = System.out;
    private final java.io.InputStream originalIn = System.in;

    private ByteArrayOutputStream testOut;

    @BeforeEach
    void setUp() {
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut));
        Main.librarySystem = new LibrarySystem();
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void main_startsAndShowsMenu() {
        String input = "5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Main.main(new String[]{});
        String output = testOut.toString();
        assertTrue(output.contains("Welcome to the Library Management System"));
        assertTrue(output.contains("Exit"));
    }

    @Test
    void handleUserInput_invalidOption_doesNotCrash() {
        assertDoesNotThrow(() -> Main.handleUserInput(999));
    }

    // TODO: Add tests like:
    // - handleUserInput_addPatron()
    // - handleUserInput_removePatron()
    // - displayMenu_exitsOn5()
    // - etc.
}

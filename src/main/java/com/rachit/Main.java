package com.rachit;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Main entry point for the String Wrapper challenge.
 * <p>
 * This class accepts an input string — either hardcoded (default) or passed via
 * command-line arguments — and prints a word-wrapped version of it to stdout.
 * The wrapping logic is delegated to {@link StringWrapperImpl}, which implements
 * the {@link StringWrapper} interface.
 * <p>
 * Usage:
 * <pre>
 *   # Default text (Gettysburg Address excerpt)
 *   java Main.java
 *
 *   # Inline text
 *   java Main.java The brown fox jumps over the lazy dog
 *
 *   # Text from a file
 *   java Main.java --file input.txt
 * </pre>
 *
 * @author Rachit Shah
 */
public class Main {

    /**
     * Application entry point.
     * <p>
     * Parses command-line arguments, builds the input string (from default text,
     * inline arguments, or an external file), wraps it using
     * {@link StringWrapper#wrap(String)}, and prints the result to stdout.
     *
     * @param argv command-line arguments.
     *             <ul>
     *               <li>If {@code --file <path>} is provided, reads text from the specified file.</li>
     *               <li>If no arguments are given, uses a default Gettysburg Address excerpt.</li>
     *               <li>Otherwise, joins all arguments with spaces as the input.</li>
     *             </ul>
     */
    public static void main(String[] argv) {

        // Retrieve the platform-specific line separator for consistent output formatting.
        // Using System.getProperty("line.separator") is portable across Windows (\r\n),
        // Unix/Linux (\n), and older Mac OS (\r).
        String newline = System.getProperty("line.separator");

        // Instantiate the word-wrapping implementation through the interface.
        // Programming to an interface (StringWrapper) rather than a concrete class
        // keeps the code loosely coupled and testable — the implementation can be
        // swapped out without changing this class.
        StringWrapper stringWrapper = new StringWrapperImpl();

        // -----------------------------------------------------------------
        // 1. Determine the input string
        // -----------------------------------------------------------------
        String inputString;

        if (argv.length == 0) {
            // ---- Default input: Gettysburg Address excerpt ----
            // When no arguments are supplied, use a well-known sample string that
            // demonstrates word wrapping across a mix of short and long words.
            inputString = "Four score and seven years ago our fathers brought forth upon " +
                          "this continent a new nation, conceived in liberty and dedicated " +
                          "to the proposition that all men are created equal";

        } else if (argv.length >= 2 && "--file".equals(argv[0])) {
            // ---- File input mode: --file <path> ----
            // If the first argument is "--file", treat the second argument as a
            // file path and read its entire contents as the input string.
            String filePath = argv[1];
            try {
                // java.nio.file.Files.readString reads the entire file into a String
                // in one shot. This is simple and efficient for small-to-medium files.
                inputString = java.nio.file.Files.readString(java.nio.file.Paths.get(filePath));
            } catch (java.io.IOException e) {
                // If the file can't be read (doesn't exist, permissions issue, etc.),
                // print a helpful error message and exit with a non-zero status code
                // to signal failure to the caller (e.g., a shell script).
                System.err.println("Error reading file: " + filePath);
                System.err.println(e.getMessage());
                System.exit(1);
                return; // Unreachable, but keeps the compiler happy about inputString being initialized.
            }

        } else {
            // ---- Inline text mode ----
            // All command-line arguments are treated as words to form the input string.
            // String.join with a space delimiter reconstructs the original sentence.
            // Note: This is the fallback when argv[0] is not "--file" (or there's only
            // one argument but it's not "--file").
            inputString = String.join(" ", argv);
        }

        // -----------------------------------------------------------------
        // 2. Wrap the input string
        // -----------------------------------------------------------------
        String wrappedString = stringWrapper.wrap(inputString);

        // -----------------------------------------------------------------
        // 3. Print the output
        // -----------------------------------------------------------------
        System.out.println(newline + "-----------OUTPUT-------------");
        System.out.println(wrappedString);
    }

}

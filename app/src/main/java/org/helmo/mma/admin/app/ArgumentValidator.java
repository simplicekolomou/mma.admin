package org.helmo.mma.admin.app;

import joptsimple.OptionException;
import joptsimple.OptionParser;
import joptsimple.OptionSet;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * This class is used to validate the arguments passed to the application
 */
public class ArgumentValidator {
    private final OptionSet options;

    /**
     * Constructor
     * @param args : the arguments passed to the application
     * @throws OptionException : may throw the OptionException exception
     * if the options are incorrect
     */
    public ArgumentValidator(String[] args) throws OptionException {
        OptionParser parser = new OptionParser();
        parser.accepts("dir").withRequiredArg().ofType(String.class).describedAs("directory path");
        parser.accepts("url").withRequiredArg().ofType(String.class).describedAs("url");
        parser.accepts("user").withRequiredArg().ofType(String.class).describedAs("username");
        parser.accepts("pass").withRequiredArg().ofType(String.class).describedAs("password");

        this.options = parser.parse(args);
    }

    /**
     * Check if the file options are valid
     * @return true if the file options are valid, false otherwise
     */
    public boolean hasValidFileOptions() {
        return options.has("dir") && Files.exists(Paths.get((String) options.valueOf("dir")));
    }

    /**
     * Check if the database options are valid
     * @return true if the database options are valid, false otherwise
     */
    public boolean hasValidDbOptions() {
        return options.has("url") && options.has("user") && options.has("pass");
    }

    /**
     * Get the file options
     * @return the file options
     */
    public OptionSet getFileOptions() {
        return options;
    }

    /**
     * Get the database options
     * @return the database options
     */
    public OptionSet getDbOptions() {
        return options;
    }
}
package org.helmo.mma.admin.app;

import joptsimple.OptionException;
import joptsimple.OptionParser;
import joptsimple.OptionSet;

import java.nio.file.Files;
import java.nio.file.Paths;

public class ArgumentValidator {
    private OptionSet options;

    public ArgumentValidator(String[] args) throws OptionException {
        OptionParser parser = new OptionParser();
        parser.accepts("dir").withRequiredArg().ofType(String.class).describedAs("directory path");
        parser.accepts("url").withRequiredArg().ofType(String.class).describedAs("url");
        parser.accepts("user").withRequiredArg().ofType(String.class).describedAs("username");
        parser.accepts("pass").withRequiredArg().ofType(String.class).describedAs("password");

        this.options = parser.parse(args);
    }

    public boolean hasValidFileOptions() {
        return options.has("dir") && Files.exists(Paths.get((String) options.valueOf("dir")));
    }

    public boolean hasValidDbOptions() {
        return options.has("url") && options.has("user") && options.has("pass");
    }

    public OptionSet getFileOptions() {
        return options;
    }

    public OptionSet getDbOptions() {
        return options;
    }
}
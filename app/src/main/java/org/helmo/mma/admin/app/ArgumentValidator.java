package org.helmo.mma.admin.app;

import joptsimple.OptionException;
import joptsimple.OptionParser;
import joptsimple.OptionSet;

import java.nio.file.Files;
import java.nio.file.Paths;

public class ArgumentValidator {
    private OptionSet fileOptions;
    private OptionSet dbOptions;
    private boolean isFileOption = false;
    private boolean isDbOption = false;

    public ArgumentValidator(String[] args) throws OptionException {
        OptionParser parser = new OptionParser();

        if (args.length == 0) {
            return;
        }
        if (args.length == 1) {
            parser.accepts("dir").withRequiredArg().ofType(String.class).describedAs("directory path");
            this.isFileOption = true;
        }

        if (args.length == 3) {
            parser.accepts("url").withRequiredArg().ofType(String.class).describedAs("url");
            parser.accepts("user").withRequiredArg().ofType(String.class).describedAs("username");
            parser.accepts("pass").withRequiredArg().ofType(String.class).describedAs("password");
            this.isDbOption = true;
        }
        this.fileOptions = parser.parse(args);
        this.dbOptions = parser.parse(args);
    }

    public boolean hasValidFileOptions() {
        return fileOptions.has("dir") && Files.exists(Paths.get((String) fileOptions.valueOf("dir")));
    }

    public boolean hasValidDbOptions() {
        return dbOptions.has("url") && dbOptions.has("user") && dbOptions.has("pass");
    }

    public OptionSet getFileOptions() {
        return fileOptions;
    }

    public OptionSet getDbOptions() {
        return dbOptions;
    }

    public boolean isFileOption() {
        return isFileOption;
    }

    public boolean isDbOption() {
        return isDbOption;
    }
}

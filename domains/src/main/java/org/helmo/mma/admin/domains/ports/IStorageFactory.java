package org.helmo.mma.admin.domains.ports;

import java.io.Closeable;

public interface IStorageFactory extends Closeable {
    ISQLStorage createSQLStorage();
}

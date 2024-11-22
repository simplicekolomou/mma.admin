package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;

public interface IStorageFactory {
    ISQLStorage createSQLStorage();
}

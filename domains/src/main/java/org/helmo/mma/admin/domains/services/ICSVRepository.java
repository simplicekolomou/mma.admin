package org.helmo.mma.admin.domains.services;

import java.util.List;

public interface ICSVRepository<T> {
    List<T> load();
    /*void add(T element);
    T getElementById(String id);*/
}

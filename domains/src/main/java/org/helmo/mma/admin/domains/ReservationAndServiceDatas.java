package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Reservation;

import java.util.List;

public record ReservationAndServiceDatas(Reservation reservation, List<ServiceDatas> services) {}

CREATE TABLE members (
    matricule VARCHAR(7) PRIMARY KEY,
    first_name VARCHAR(100),
    last_name VARCHAR(60),
    email VARCHAR(60)
);

CREATE TABLE rooms (
    id_room VARCHAR(3) PRIMARY KEY,
    name VARCHAR(100),
    capacity INTEGER
);

CREATE TABLE reservations (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    matricule VARCHAR(7),
    id_room VARCHAR(3),
    date_start DATE,
    start_time TIME,
    end_time TIME,
    description VARCHAR(255),
    number_of_people INT,
    FOREIGN KEY (matricule) REFERENCES members(matricule),
    FOREIGN KEY (id_room) REFERENCES rooms(id_room)
);

CREATE TABLE services (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    description VARCHAR(255)
);

CREATE TABLE reservations_services (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_reservation INT,
    id_service INT,
    FOREIGN KEY (id_reservation) REFERENCES reservations(id) ON DELETE CASCADE,
    FOREIGN KEY (id_service) REFERENCES services(id)
);

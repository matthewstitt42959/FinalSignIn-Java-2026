package com.finalsignin.backend;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Originally backend/JDBC_Connect.java, which opened a MySQL connection
 * (jdbc:mysql://localhost:3306/signin) and handed it to SqlQuery.
 *
 * Same job, no database: connect() hands back the in-memory DataStore, loaded from a local
 * JSON file. The first time the app runs, the file is created from data/seed.json.
 *
 * Callers that change data do it inside synchronized (connect) { ... connect.commit(); }.
 */
@Component
public class JSON_Connect {

    private final ObjectMapper mapper;
    private final Path file;
    private final PasswordEncoder encoder;
    private DataStore store;

    public JSON_Connect(ObjectMapper mapper,
                        @Value("${finalsignin.data-file:data/finalsignin.json}") String dataFile,
                        PasswordEncoder encoder) {
        this.mapper = mapper.copy().enable(SerializationFeature.INDENT_OUTPUT);
        this.file = Path.of(dataFile);
        this.encoder = encoder;
    }

    /** Like JDBC_Connect.connect(): returns the thing SqlQuery works with. */
    public synchronized DataStore connect() {
        if (store == null) {
            store = load();
        }
        return store;
    }

    /** Writes the current data to disk. Call after any change (the old code relied on MySQL auto-commit). */
    public synchronized void commit() {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = Files.createTempFile(parent, "finalsignin", ".tmp");
            mapper.writeValue(tmp.toFile(), connect());
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save " + file, e);
        }
    }

    private DataStore load() {
        try {
            if (Files.exists(file)) {
                return mapper.readValue(file.toFile(), DataStore.class);
            }
            DataStore seeded;
            try (InputStream in = JSON_Connect.class.getResourceAsStream("/data/seed.json")) {
                if (in == null) {
                    seeded = new DataStore();
                } else {
                    seeded = mapper.readValue(in, DataStore.class);
                }
            }
            // seed.json holds readable demo passwords; hash them before they are ever saved
            for (RegisteredUser u : seeded.getUsers()) {
                if (u.getPassword() != null && !u.getPassword().startsWith("$2")) {
                    u.setPassword(encoder.encode(u.getPassword()));
                }
            }
            store = seeded;
            commit();
            return seeded;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }
}

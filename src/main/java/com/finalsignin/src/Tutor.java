package com.finalsignin.src;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.finalsignin.backend.JSON_Connect;
import com.finalsignin.backend.TutorRecord;

/**
 * Originally src/Tutor.java: filled the tutor combo box on the selection page with
 * "tutorNum fname lname" (from the TUTOR table joined with users whose ACCESS = 2).
 */
@Component
public class Tutor {

    private final JSON_Connect connect;

    public Tutor(JSON_Connect connect) {
        this.connect = connect;
    }

    public List<TutorRecord> getRecord() {
        synchronized (connect) {
            return new ArrayList<>(connect.connect().getTutors());
        }
    }

    public Optional<TutorRecord> selectTutor(int tutorNum) {
        return getRecord().stream().filter(t -> t.getTutorNum() == tutorNum).findFirst();
    }
}

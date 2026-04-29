package fr.nocsy.mcpets.farming;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraceFarmPetControlTest {

    @Test
    void beginPausesPetAiOnlyOnce() {
        AtomicInteger pauses = new AtomicInteger();
        AtomicInteger resumes = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        GraceFarmPetControl control = new GraceFarmPetControl(pauses::incrementAndGet, resumes::incrementAndGet, stops::incrementAndGet);

        control.begin();
        control.begin();

        assertEquals(1, pauses.get());
        assertEquals(0, resumes.get());
    }

    @Test
    void beginClearsCurrentNavigationOnlyOnce() {
        AtomicInteger pauses = new AtomicInteger();
        AtomicInteger resumes = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        GraceFarmPetControl control = new GraceFarmPetControl(pauses::incrementAndGet, resumes::incrementAndGet, stops::incrementAndGet);

        control.begin();
        control.begin();

        assertEquals(1, stops.get());
    }

    @Test
    void finishRestoresAiForNormalStopOnlyOnce() {
        AtomicInteger pauses = new AtomicInteger();
        AtomicInteger resumes = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        GraceFarmPetControl control = new GraceFarmPetControl(pauses::incrementAndGet, resumes::incrementAndGet, stops::incrementAndGet);

        control.begin();
        control.finish(true);
        control.finish(true);

        assertEquals(1, pauses.get());
        assertEquals(1, resumes.get());
    }

    @Test
    void finishDoesNotRestoreAiDuringShutdown() {
        AtomicInteger pauses = new AtomicInteger();
        AtomicInteger resumes = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        GraceFarmPetControl control = new GraceFarmPetControl(pauses::incrementAndGet, resumes::incrementAndGet, stops::incrementAndGet);

        control.begin();
        control.finish(false);

        assertEquals(1, pauses.get());
        assertEquals(0, resumes.get());
    }
}

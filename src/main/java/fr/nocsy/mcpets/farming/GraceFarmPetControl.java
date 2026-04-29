package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.Pet;

class GraceFarmPetControl {

    private final Runnable pauseAi;
    private final Runnable resumeAi;
    private boolean active;

    GraceFarmPetControl(Runnable pauseAi, Runnable resumeAi) {
        this.pauseAi = pauseAi;
        this.resumeAi = resumeAi;
    }

    static GraceFarmPetControl forPet(Pet pet) {
        return new GraceFarmPetControl(pet::stopAI, pet::AI);
    }

    void begin() {
        if (active) {
            return;
        }
        pauseAi.run();
        active = true;
    }

    void finish(boolean restoreAi) {
        if (!active) {
            return;
        }
        active = false;
        if (restoreAi) {
            resumeAi.run();
        }
    }
}

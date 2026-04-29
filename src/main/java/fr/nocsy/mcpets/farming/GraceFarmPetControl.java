package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.utils.PathFindingUtils;

import java.util.UUID;

class GraceFarmPetControl {

    private final Runnable pauseAi;
    private final Runnable resumeAi;
    private final Runnable stopNavigation;
    private boolean active;

    GraceFarmPetControl(Runnable pauseAi, Runnable resumeAi, Runnable stopNavigation) {
        this.pauseAi = pauseAi;
        this.resumeAi = resumeAi;
        this.stopNavigation = stopNavigation;
    }

    static GraceFarmPetControl forPet(Pet pet, UUID owner) {
        return new GraceFarmPetControl(pet::stopAI, pet::AI, () -> forceStop(pet, owner));
    }

    void begin() {
        if (active) {
            return;
        }
        pauseAi.run();
        stopNavigation.run();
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

    private static void forceStop(Pet pet, UUID owner) {
        if (pet == null || owner == null || !pet.isStillHere() || pet.getActiveMob() == null || pet.getActiveMob().getEntity() == null) {
            return;
        }
        PathFindingUtils.forceStop(pet.getActiveMob().getEntity(), owner);
    }
}

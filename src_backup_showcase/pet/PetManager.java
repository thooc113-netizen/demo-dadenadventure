package pet;

import java.awt.Graphics;
import java.util.HashMap;

import entities.Playertest;
import main.gamepanel;

public class PetManager {
    public Pet currentPet;
    public Playertest owner;
    public gamepanel gp;
    public HashMap<String, Pet> petDatabase = new HashMap<>();
    public boolean cooperUnlocked = false;

    public PetManager() {
    }

    public PetManager(Playertest owner) {
        this(owner, owner != null ? owner.gp : null);
    }

    public PetManager(Playertest owner, gamepanel gp) {
        this.owner = owner;
        this.gp = (gp != null) ? gp : (owner != null ? owner.gp : null);
        initDefaultPets();
    }

    private void initDefaultPets() {
        registerPet("cooper", new Cooper(owner, gp));
    }

    public void unlockAndEquipCooper() {
        this.cooperUnlocked = true;
        equipPet("cooper");
    }

    public void registerPet(String id, Pet pet) {
        if (id == null || pet == null) return;
        if (owner != null || gp != null) {
            pet.bindOwner(owner, gp);
        }
        petDatabase.put(id, pet);
    }

    public void equipPet(Pet pet) {
        if (currentPet != null && currentPet != pet) {
            currentPet.active = false;
        }
        this.currentPet = pet;
        if (this.currentPet != null) {
            if (owner != null || gp != null) {
                this.currentPet.bindOwner(owner, gp);
            }
            this.currentPet.active = true;
            this.currentPet.resetPositionToOwner();
        }
    }

    public boolean equipPet(String id) {
        if (id == null) return false;
        Pet pet = petDatabase.get(id);
        if (pet == null) return false;
        equipPet(pet);
        return true;
    }

    public void unequipPet() {
        if (currentPet != null) {
            currentPet.active = false;
            currentPet = null;
        }
    }

    public Pet getCurrentPet() {
        return currentPet;
    }

    public void setCurrentPet(Pet pet) {
        equipPet(pet);
    }

    public boolean hasActivePet() {
        return currentPet != null && currentPet.active;
    }

    public void triggerBuff() {
        if (hasActivePet()) {
            currentPet.buff(owner);
        }
    }

    public void update() {
        if (gp == null && owner != null) {
            gp = owner.gp;
        }
        if (currentPet != null && currentPet.active) {
            if (currentPet.owner == null && owner != null) {
                currentPet.bindOwner(owner, gp);
                currentPet.resetPositionToOwner();
            }
            currentPet.update();
        }
    }

    public void draw(Graphics g) {
        if (g == null) return;
        if (currentPet != null && currentPet.active) {
            currentPet.draw(g);
        }
    }
}

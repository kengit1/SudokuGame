package Model;

public class Catalog {
    public boolean current;

    // True if there is at least one game available for EACH difficulty, False otherwise.
    public boolean allModesExist;

    public Catalog(boolean current, boolean allModesExist) {
        this.current = current;
        this.allModesExist = allModesExist;
    }
}

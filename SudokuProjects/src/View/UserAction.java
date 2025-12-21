package View;

public class UserAction {
    public int x;
    public int y;
    public int val;
    public int prev;

    public UserAction(int x, int y, int val, int prev) {
        this.x = x;
        this.y = y;
        this.val = val;
        this.prev = prev;
    }

    @Override
    public String toString() {
        return x + "," + y + "," + val + "," + prev;
    }
}

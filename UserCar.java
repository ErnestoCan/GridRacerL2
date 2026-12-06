import java.util.Scanner;

/*
User Car controlled by keyboard inputs
negative numbers move left and up
positive numbers move right and down
movement no larger than car's velocity or max speed
 */
public class UserCar extends Car {

    // The one Scanner created in Main (two Scanners on System.in would conflict)
    private final Scanner input;

    public UserCar(char id, Scanner input) {
        super(id);
        this.input = input;
    }

    @Override
    public void move(Racetrack track) {

        System.out.println("YOUR TURN - Car " + getIdNumber() + " at (" + getRow() + "," + getCol() + ")");
        System.out.println("You can move up to " + getRowVelocity() + " row(s) and "
                + getColVelocity() + " column(s). Max speed: " + getMaxSpeed());
        System.out.println("(negative = up / left, positive = down / right)");

        int rows;
        int cols;

        // Keep asking until the movement is allowed
        while (true) {
            rows = askNumber("Rows to move (Up/Down) : ");
            cols = askNumber("Columns to move (Left/Right) : ");

            if (Math.abs(rows) <= getRowVelocity() && Math.abs(cols) <= getColVelocity()
                    && Math.abs(rows) <= getMaxSpeed() && Math.abs(cols) <= getMaxSpeed()) {
                break;
            }
            System.out.println("Too fast! Stay within your velocities and max speed.");
        }

        // Walk toward the chosen cell (stops early on a collision)
        if (rows != 0 || cols != 0) {
            walkTo(track, getRow() + rows, getCol() + cols);
        }
    }

    // Reads a whole number, asking again if the user types something else
    private int askNumber(String prompt) {
        System.out.print(prompt);
        while (!input.hasNextInt()) {
            input.next();                       // clear input
            System.out.print("Please enter a whole number: ");
        }
        return input.nextInt();
    }
}


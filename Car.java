import java.util.Scanner;

abstract public class Car {

    /**
     * Car ID
     **/
    private final char idNumber;
    /**
     * row position
     **/
    private int row;
    /**
     * column position
     **/
    private int col;
    /**
     * Max distance a car can travel vertically
     **/
    private int rowVelocity;
    /**
     * Max distance a car can travel horizontally
     **/
    private int colVelocity;
    /**
     * Max distance a car can travel any direction
     **/
    private int maxSpeed;
    /**
     * Determines if car reached finish line
     **/
    private boolean isWinner;
    /**
     * Track weight of cars current position
     **/
    private int weightPosition;
    /**
     * Number determining when it is a cars turn to move
     **/
    private int moveOrder;
    /**
     * Static member used for order initialization
     **/
    public static int order;
    // Queue ADT storing every position this car passed through
    private final QueueLinkedList<int[]> path = new QueueLinkedList<>();

    /**
     * Constructor
     */
    Car(char id) {
        idNumber = id;
        maxSpeed = 5;
        rowVelocity = 1;
        colVelocity = 1;
        isWinner = false;
        row = 0;
        col = 0;
        weightPosition = 0;
        order++;
        moveOrder = order;
    }

    /**
     * Move car on Racetrack
     **/
    abstract public void move(Racetrack track);

    /**
     * Display stats for car
     */
    public void displayCarInfo(int place) {
        System.out.print("Place: " + place + " Car ID: " + idNumber + " Coordinates: " + row + "," + col);
        System.out.println(" Max Speed: " + maxSpeed + " Velocity: " + rowVelocity + "," + colVelocity);
    }

    /**
     * Set or move car to position on the track
     **/
    public void setCarMove(Racetrack track) {
        track.setTrack(this.getRow(), this.getCol(), this.getIdNumber());
    }

    /**
     * Update cars current position
     **/
    public void updateCoordinates(int row, int col) {
        this.setRow(row);
        this.setCol(col);
    }

    /**
     * Update cars current velocities
     **/
    public void updateVelocity(int row, int col) {
        this.setRowVelocity(Math.min(row, maxSpeed));
        this.setColVelocity(Math.min(col, maxSpeed));
    }

    /**
     * Wrapper Method updating cars current stats and position
     * * pre - requires the racetrack and new row/col position of car
     * * post - updates car information and moves car to new row/col position
     **/
    public void updateCarInfo(Racetrack track, int newRow, int newCol) {

        int rowVelocity = Math.abs(this.getRow() - newRow);
        int colVelocity = Math.abs(this.getCol() - newCol);

        track.setTrack(this.getRow(), this.getCol(), 'T');
        this.updateCoordinates(newRow, newCol);
        this.setWeightPosition(track.getWeight(newRow, newCol));
        this.updateVelocity(this.getRowVelocity() + rowVelocity, this.getColVelocity() + colVelocity);
        this.setCarMove(track);
    }
    /***************************************************************
     /* Program 3 - *
     /***************************************************************/

    //Bresenham
    protected static QueueLinkedList<int[]> bresenham(int r0, int c0, int r1, int c1) {
        QueueLinkedList<int[]> line = new QueueLinkedList<>();

        int dRow = Math.abs(r1 - r0);        // total rows to travel
        int dCol = Math.abs(c1 - c0);        // total columns to travel
        int stepRow = (r0 < r1) ? 1 : -1;    // up or down
        int stepCol = (c0 < c1) ? 1 : -1;    // left or right
        int error = dCol - dRow;

        int r = r0;
        int c = c0;

        while (r != r1 || c != c1) {
            int doubleError = 2 * error;
            if (doubleError > -dRow) {       // step sideways
                error -= dRow;
                c += stepCol;
            }
            if (doubleError < dCol) {        // step vertically
                error += dCol;
                r += stepRow;
            }
            line.add(new int[]{r, c});       // remember this cell
        }
        return line;
    }

    // check cell for collision
    protected String collisionAt(Racetrack track, int r, int c) {
        if (!track.validPosition(r, c)) {
            return "Car " + idNumber + " went out of bounds at (" + r + "," + c + ")";
        }
        if (track.getTrack(r, c) == 'X') {
            return "Car " + idNumber + " struck a wall at (" + r + "," + c + ")";
        }
        if (track.occupiedByCar(r, c)) {
            return "Car " + idNumber + " has hit car " + track.getTrack(r, c) + " at (" + r + "," + c + ")";
        }
        return null;
    }// end collisionAt()

    /*
    car lands on last unoccupied cell
    collision resets velocity to 1 and lowers max speed
     */
    protected void walkTo(Racetrack track, int targetRow, int targetCol) {
        if (path.isEmpty()) {
            path.add(new int[]{row, col});
        }

        QueueLinkedList<int[]> line = bresenham(row, col, targetRow, targetCol);
        int landRow = row;  // car lands here
        int landCol = col;
        String crash = null;
        boolean reachedFinish = false;

        // Walk the line one cell at a time
        while (!line.isEmpty()) {
            int[] cell = line.remove();

            crash = collisionAt(track, cell[0], cell[1]);
            if (crash != null) {
                break;      // car returns to previous cell
            }

            landRow = cell[0]; // this cell is safe, so the car passes through it
            landCol = cell[1];
            path.add(cell);

            if (track.getTrack(landRow, landCol) == 'F') {
                reachedFinish = true;  // finish line reached - stop walking
                break;
            }
        }

        // move car if it occupied a new valid space
        if (landRow != row || landCol != col) {
            updateCarInfo(track, landRow, landCol);
        }

        // collision penalty
        if (crash != null) {
            System.out.println(crash);
            setRowVelocity(1);
            setColVelocity(1);
            setMaxSpeed(Math.max(1, maxSpeed - 1));
        }

        if (reachedFinish) {
            setWinner(true);
        }
    }// End walkTo() method

    // Agile car movement
    protected int[] safeLanding(Racetrack track, int targetRow, int targetCol) {
        QueueLinkedList<int[]> line = bresenham(row, col, targetRow, targetCol);
        int[] landing = {row, col};

        while (!line.isEmpty()) {
            int[] cell = line.remove();
            if (collisionAt(track, cell[0], cell[1]) != null) {
                return null;             // this line is not safe
            }
            landing = cell;
            if (track.getTrack(cell[0], cell[1]) == 'F') {
                break;                   // the walk would end at the finish line
            }
        }
        return landing;
    } //End safeLanding()

    // return the queue holding every cell this car passed through
    public QueueLinkedList<int[]> getPath() {
        return path;
    }

    // Get / Set Methods
    public int getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }

    public int getRowVelocity() {
        return rowVelocity;
    }

    public void setRowVelocity(int rowVelocity) {
        this.rowVelocity = rowVelocity;
    }

    public int getColVelocity() {
        return colVelocity;
    }

    public void setColVelocity(int colVelocity) {
        this.colVelocity = colVelocity;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public char getIdNumber() {
        return idNumber;
    }

    public boolean getWinner() {
        return isWinner;
    }

    public void setWinner(boolean winner) {
        isWinner = winner;
    }

    public int getWeightPosition() {
        return weightPosition;
    }

    public void setWeightPosition(int weightPosition) {
        this.weightPosition = weightPosition;
    }

    public int getMoveOrder() { return moveOrder; }

    public void setMoveOrder(int moveOrder) { this.moveOrder = moveOrder; }
}

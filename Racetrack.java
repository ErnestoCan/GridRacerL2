import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Racetrack {

    /** Racetrack from text file **/
    private char[][] track;
    /** Weights of the track position **/
    private int[][] weights;
    /** Constant Value for finish line weight **/
    final private int FINISH_WEIGHT = 0;
    /** Constant Value for wall weight **/
    final private int WALL_WEIGHT = 9999;
    /** Constant Value for pre initialized track weight **/
    final private int INIT_TRACK_WEIGHT = -1;


    /**
     * @return - track position
     */
    public char getTrack(int row, int col){
        return track[row][col];
    }

    /**
     * Update position on track
     */
    public void setTrack(int row, int col, char value){
        track[row][col] = value;
    }
	
	    /**
     * @return - weight value
     */
    public int getWeight(int row, int col){
        return weights[row][col];
    }

    /**
     * Update position on weight track
     */
    public void setWeight(int row, int col, int value){
        weights[row][col] = value;
    }

    /**
     * @return - number of rows
     */
    public int height() {
        return track.length;
    }

    /**
     * @return - number of columns
     */
    public int width() {
        return  track[0].length;
    }

    /**
     * Display game banner (Optional)
     */
    public void displayBanner(){
		String art = 	"   ______     _     __   ____                           \n" +
						"  / ____/____(_)___/ /  / __ \\____ _________  __________\n" +
						" / / __/ ___/ / __  /  / /_/ / __ `/ ___/ _ \\/ ___/ ___/\n" +
						"/ /_/ / /  / / /_/ /  / _, _/ /_/ / /__/  __/ /  (__  ) \n" +
						"\\____/_/  /_/\\__,_/  /_/ |_|\\__,_/\\___/\\___/_/  /____/  \n" +
						"                                                        ";

        System.out.println(art + "\n");
    }

    //Added Recursion
    public void assignWeights(int row, int col, int currentWeight) {
        // Stop if outside track
        if (row < 0 || row >= height() || col < 0 || col >= width()) {
            return;
        }
        // Stop if at the wall
        if (track[row][col] == 'X') {
            return;
        }
        // Only update if uninitialized OR we found a shorter path
        if (weights[row][col] == INIT_TRACK_WEIGHT || currentWeight < weights[row][col]) {
            weights[row][col] = currentWeight;

            // Recurse outward
            assignWeights(row - 1, col, currentWeight + 1); // up
            assignWeights(row + 1, col, currentWeight + 1); // down
            assignWeights(row, col - 1, currentWeight + 1); // left
            assignWeights(row, col + 1, currentWeight + 1); // right
        }
    }

    //Default constructor for banner
    public Racetrack() {
    }
    // Constructor that accepts a filename
    public Racetrack(String filename) {
        System.out.println("Loading racetrack from file: " + filename);

        try {
            //Open the file
            File file = new File(filename);
            Scanner reader = new Scanner(file);

            //Read all lines into a temporary list
            java.util.List<String> lines = new java.util.ArrayList<>();

            while (reader.hasNextLine()) {
                lines.add(reader.nextLine());
            }
            reader.close();

            //Initialize arrays based on file dimensions
            int rows = lines.size();
            int cols = lines.get(0).length();
            track = new char[rows][cols];
            weights = new int[rows][cols];

            //Fill arrays
            for (int r = 0; r < rows; r++) {
                String line = lines.get(r);
                for (int c = 0; c < cols; c++) {
                    char ch = line.charAt(c);
                    track[r][c] = ch;

                    // Initialize weights based on character
                    if (ch == 'X') {
                        weights[r][c] = WALL_WEIGHT;
                    } else if (ch == 'F') {
                        weights[r][c] = INIT_TRACK_WEIGHT;  // <-- leave finish line uninitialized
                    } else if (ch == 'T' || ch == ' ') {
                        weights[r][c] = INIT_TRACK_WEIGHT;
                    } else {
                        weights[r][c] = INIT_TRACK_WEIGHT;
                    }
                }
            }


        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not find file " + filename);
        }
    }//end of Racetrack method

    //Display the racetrack grid with spacing
    public void displayTrack() {
        for (int r = 0; r < height(); r++) {
            for (int c = 0; c < width(); c++) {
                char ch = track[r][c];
                if (ch == 'X') {
                    System.out.printf("%4s", "X");   // walls
                }
                else if (ch == 'F') {
                    System.out.printf("%4s", "F");   // finish line
                }
                else if (ch == 'T') {
                    System.out.printf("%4s", " ");
                }
                else {
                    System.out.printf("%4c", ch);
                }
            }
            System.out.println();
        }
    }

    //Display the weights grid
    public void displayWeights() {
        for (int r = 0; r < height(); r++) {
            for (int c = 0; c < width(); c++) {
                if (track[r][c] == 'X') {
                    System.out.printf("%4s", "X");
                } else {
                    System.out.printf("%4d", weights[r][c]);
                }
            }
            System.out.println();
        }
    }// End of displayWeights()

    //Display the dimensions of the racetrack
    public void displayDimensions() {
        System.out.println("\nTrack Dimensions: " + height() + " x " + width());
    }

    //helps identify car spaces
    public boolean isCar(char value) {
        return Character.isLetterOrDigit(value);
    }

    //checks to see if location already has a car
    public boolean occupiedByCar(int row, int col) {

        char value = track[row][col];

        return value != 'F'
                && value != 'T'
                && value != 'X'
                && Character.isLetterOrDigit(value);
    }// End of occupiedByCar()

    public int[] findHighestWeightAvailable() {

        int highest = -1;
        int bestRow = -1;
        int bestCol = -1;

        for(int r = 0; r < height(); r++) {
            for(int c = 0; c < width(); c++) {
                if(track[r][c] != 'X'
                        && track[r][c] != 'F'
                        && !occupiedByCar(r,c)) {
                    if(weights[r][c] > highest) {
                        highest = weights[r][c];
                        bestRow = r;
                        bestCol = c;

                    }
                }
            }
        }
        return new int[]{bestRow,bestCol};
    } // End of findHighestWeightAvailable()

    //Verifies a location exists within the racetrack
    public boolean validPosition(int row, int col) {
        return row >= 0 &&
                row < height() &&
                col >= 0 &&
                col < width();
    }

    //Tracks whether a location is the finish line
    public boolean finishLine(int row, int col) {
        return track[row][col] == 'F';
    }

}//end of class

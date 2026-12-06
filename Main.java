import java.util.Scanner;

/*
 Main driver class for the Grid Racer program.
 Allows user to select a track, generate weights, place cars at highest weights, and
 run the race until a winner reaches the finish.
 */
public class Main {

    public static void main(String[] args) {
        //Store the menu selection and selected track filename
        int choice;
        String filename;

        //Racetrack object created so we use displayBanner() method
        Racetrack track = new Racetrack();

        //Display banner
        track.displayBanner();

        //Menu Selection
        System.out.println("track1.txt..........press 1");
        System.out.println("track2.txt..........press 2");
        System.out.println("track3.txt..........press 3");
        System.out.print("\nSelect a track: ");

        Scanner input = new Scanner(System.in);

        //file track selection to load
        choice = input.nextInt();
        if (choice == 1) {
            filename = "track1.txt";
        } else if (choice == 2) {
            filename = "track2.txt";
        } else if (choice == 3) {
            filename = "track3.txt";
        } else {
            System.out.println("Invalid choice. Please restart and select 1, 2, or 3.");
            input.close();
            return; // stop the program if the choice is invalid
        }
        //Load file track
        Racetrack selectedTrack = new Racetrack(filename);

        // Assign weights starting from finish line
        for (int r = 0; r < selectedTrack.height(); r++) {
            for (int c = 0; c < selectedTrack.width(); c++) {
                if (selectedTrack.getTrack(r, c) == 'F') {
                    selectedTrack.assignWeights(r, c, 0);  // recursion sets F=0 and expands
                }
            }
        }

        // Display weights grid
        System.out.println("\n================TRACK WEIGHTS================");
        selectedTrack.displayWeights();
        System.out.println("================TRACK WEIGHTS================");

        // Display the track layout
        selectedTrack.displayTrack();

        // Display dimensions
        selectedTrack.displayDimensions();

        // Creates three race cars
        SportsCar car1 = new SportsCar('1'); // fast but crashes
        AgileCar car2 = new AgileCar('2');   // checks its path, no crashes
        UserCar car3 = new UserCar('3', input); // controlled by user

        // Store cars in an array
        Car[] cars = {car1, car2, car3};

        // Place each race car at highest weight on track
        for(Car car : cars) {

            // locate highest weighted position
            int[] start = selectedTrack.findHighestWeightAvailable();

            // Set cars starting coordinates
            car.updateCoordinates(start[0], start[1]);

            // Record the weight of the starting location
            car.setWeightPosition(selectedTrack.getWeight(start[0], start[1]));

            // Place car on the racetrack
            car.setCarMove(selectedTrack);
        }

        // Display starting positions
        System.out.println("\nSTARTING POSITIONS");
        selectedTrack.displayTrack();
        displayStandings(cars);
        System.out.println();

        // Race Ends when winnerFound = True
        boolean winnerFound = false;
        Car winner = null;

        while(!winnerFound) {
            // Each car takes one turn
            for(Car car : cars) {
                car.move(selectedTrack);

                // Check if car reaches finish line
                if(car.getWinner()) {
                    winnerFound = true;
                    winner = car;
                    break;
                }
            }

            // Display updated track after each round
            selectedTrack.displayTrack();
            System.out.println();

            // Display current rankings
            displayStandings(cars);
            System.out.println();
        }

        System.out.println("CAR " + winner.getIdNumber() + " WINS!");
        displayWinnerPath(selectedTrack, winner);

    }//End of main()

    static void displayStandings(Car[] cars) {

        // Create a copy so original car order is not changed
        Car[] standings = cars.clone();

        // Sort by current weight position (lowest weight first)
        java.util.Arrays.sort(
                standings,
                (a, b) -> Integer.compare(a.getWeightPosition(), b.getWeightPosition()));

        // Display each car's information in placement order
        for (int i = 0; i < standings.length; i++) {
            standings[i].displayCarInfo(i + 1);
        }
    }// End of displayStandings()

    static void displayWinnerPath(Racetrack track, Car winner) {

        // Copy the track into a scratch grid, leaving out every car so only the path shows
        char[][] grid = new char[track.height()][track.width()];
        for (int r = 0; r < track.height(); r++) {
            for (int c = 0; c < track.width(); c++) {
                if (track.occupiedByCar(r, c)) {
                    grid[r][c] = 'T';
                } else {
                    grid[r][c] = track.getTrack(r, c);
                }
            }
        }

        // Read the winner's Queue from front to back (remove until empty, as in the slides)
        // and mark each position with the winner's ID
        QueueLinkedList<int[]> path = winner.getPath();
        while (!path.isEmpty()) {
            int[] position = path.remove();
            grid[position[0]][position[1]] = winner.getIdNumber();
        }

        // Print with the same spacing as Racetrack.displayTrack()
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                char ch = grid[r][c];
                if (ch == 'T') {
                    System.out.printf("%4s", " ");   // empty track
                } else {
                    System.out.printf("%4c", ch);    // wall, finish, car or path
                }
            }
            System.out.println();
        }
    }// End of displayWinnerPath()


}//END Main class

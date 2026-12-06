/*
Before every movement, check path to reachable cell
only moves to path with no collision
 */
public class AgileCar extends Car {

    public AgileCar(char id) {
        super(id);
    }

    @Override
    public void move(Racetrack track) {

        // Best available cell
        int bestRow = getRow();
        int bestCol = getCol();
        int lowestWeight = getWeightPosition();

        //search cells within velocity
        for (int r = getRow() - getRowVelocity(); r <= getRow() + getRowVelocity(); r++) {
            for (int c = getCol() - getColVelocity(); c <= getCol() + getColVelocity(); c++) {

                if (!track.validPosition(r, c)) {
                    continue;
                }

                // Look ahead
                int[] landing = safeLanding(track, r, c);
                if (landing == null) {
                    continue;            // a collision is on this path, skip it
                }

                // Compare the weight of the cell the car would actually land on
                int weight = track.getWeight(landing[0], landing[1]);
                if (weight < lowestWeight) {
                    lowestWeight = weight;
                    bestRow = r;
                    bestCol = c;
                }
            }
        }

        // collision free path
        if (bestRow != getRow() || bestCol != getCol()) {
            walkTo(track, bestRow, bestCol);
        }
    }
}

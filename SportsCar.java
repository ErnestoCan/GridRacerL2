/*
focused on speed, picks lowest weight
does not check for walls or other cars
 */
public class SportsCar extends Car{
    public SportsCar(char id) {
        super(id);
    }

    @Override
    public void move(Racetrack track) {
        int bestRow = getRow();
        int bestCol = getCol();
        int lowestWeight = getWeightPosition();
        //search cells within velocity
        for (int r = getRow() - getRowVelocity(); r <= getRow() + getRowVelocity(); r++) {
            for (int c = getCol() - getColVelocity(); c <= getCol() + getColVelocity(); c++) {

                // Weights only exist for cells on the track
                if (!track.validPosition(r, c)) {
                    continue;
                }

                // No path checking here
                if (track.getWeight(r, c) < lowestWeight) {
                    lowestWeight = track.getWeight(r, c);
                    bestRow = r;
                    bestCol = c;
                }
            }
        }

        // Drive to the target (walkTo() handles any collision on the way)
        if (bestRow != getRow() || bestCol != getCol()) {
            walkTo(track, bestRow, bestCol);
        }
    }
}

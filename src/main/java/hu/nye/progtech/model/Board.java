package hu.nye.progtech.model;
import  java.util.List;
import java.util.ArrayList;

public class Board {
    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = new ArrayList<>();
    }

    // Ellenőrzi, hogy egy adott pozíció a táblán belül van-e
    public boolean isInsideBoard(Position position) {
        return position.row() >= 0 && position.row() < rows &&
               position.col() >= 0 && position.col() < cols;
    }

    // Ellenőrzi, hogy egy pozíciót elfoglal-e már valamilyen jármű
    public boolean isPositionOccupied(Position position) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getOccupiedPositions().contains(position)) {
                return true;
            }
        }
        return false;
    }

    // Új jármű hozzáadása a táblához (ha szabályos)
    public boolean addVehicle(Vehicle vehicle){
        for (Position pos : vehicle.getOccupiedPositions()) {
            if (!isInsideBoard(pos) || isPositionOccupied(pos)) {
                return false;
            }
        }
        vehicles.add(vehicle);
        return true;

    }

    // Ellenőrzi, hogy a megadott azonosítójú céljármű elérte-e a kijáratot
    public boolean isGameWon(String vehicleId){
        for(Vehicle vehicle : vehicles) {
            if (vehicle.getId().equals(vehicleId)) {
                for (Position pos : vehicle.getOccupiedPositions()) {
                    //jatekos iranyitja
                    if (vehicleId.equals("A") && pos.col() == cols - 1) {
                        return true;
                    }
                    //gep iranyitja
                    if (vehicleId.equals("B") && pos.col() == 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }


    public int getRows(){return rows;}
    public int getCols(){return cols;}
    public List<Vehicle> getVehicles(){return vehicles;}
}

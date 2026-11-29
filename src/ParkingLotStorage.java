import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Utility class providing static persistence operations via Java Serialization.
public class ParkingLotStorage 
{
    public static void save(ParkingLot lot,String filePath) throws IOException 
    {
        if (lot == null) 
        {
            throw new IllegalArgumentException("ParkingLot must not be null.");
        }
        if (filePath == null || filePath.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("File path must not be null or blank.");
        }
        // Close automatically
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) 
        {
            oos.writeObject(lot);
            oos.flush();
        }
    }

    public static ParkingLot load(String filePath) throws IOException,ClassNotFoundException 
    {
        if (filePath == null || filePath.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("File path must not be null or blank.");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) 
        {
            ParkingLot lot = (ParkingLot) ois.readObject();
            lot.restoreCounter();
            return lot;
        }
    }
}

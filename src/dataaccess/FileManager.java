
package dataaccess;

import java.io.*;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Function;

public class FileManager<T> {

    private String fileName;

    public FileManager(String fileName) {
        this.fileName = "data" + File.separator + fileName;
    }

    // Write data to a text file.
    public void saveData(ArrayList<T> data,
                         Function<T, String> convertToText)
            throws IOException {

        File file = new File(fileName);
        File folder = file.getParentFile();

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create data folder.");
        }

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(file))) {

            for (T item : data) {
                writer.write(convertToText.apply(item));
                writer.newLine();
            }
        }
    }

    // Read data from a text file.
    public ArrayList<T> loadData(Function<String, T> convertFromText)
            throws IOException {

        ArrayList<T> data = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            return data;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    data.add(convertFromText.apply(line));
                }
            }
        }

        return data;
    }

    // Search for an object using its ID.
    public T searchData(ArrayList<T> data,
                        Function<T, String> getID,
                        String searchID) {

        for (T item : data) {
            if (Objects.equals(getID.apply(item), searchID)) {
                return item;
            }
        }

        return null;
    }
}

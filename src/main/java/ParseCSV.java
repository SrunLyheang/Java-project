/**
 * evaluate:
 *   This file is responsible to check the csv
 *   Returns false upon failed with the message,
 *   however, the program is able to continue!
 * parse:
 *   After which, you can get the values of each
 *   header's column as a List<String>
 */
import org.apache.commons.csv.*;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ParseCSV {
  public static boolean evaluate(Path CSVPath, List<String> Variables) {
    CSVFormat format = CSVFormat.DEFAULT.builder()
      .setHeader().
      setSkipHeaderRecord(true).
      setIgnoreEmptyLines(true).
      setTrim(true).
      get();

    try (Reader reader = Files.newBufferedReader(CSVPath)) {
      CSVParser parser = format.parse(reader);

      List<String> headers = parser.getHeaderNames();

      // is the header the same as what defined by the toml
      if (!headers.equals(Variables)) {
        System.out.println("The header names of the CSV mismatches the TOML! If correct, make sure the order follows the TOML!");
        return false;
      }

      // make sure all the rows has the same value
      boolean hasRows = false;
      for (CSVRecord record : parser) {
        hasRows = true;

        if (!record.isConsistent()) {
          System.out.println("The record is not consistent! This happens because the amount of values in a row doesn't match the columns.");
          return false;
        }
      }

      return hasRows;

    } catch (IOException | IllegalArgumentException e) {
      System.out.println("An unexpected error occured! " + e.getMessage());
      return false;
    }
  }

  public static List<List<String>> parse(Path CSVPath) {

    CSVFormat format = CSVFormat.DEFAULT.builder()
      .setHeader().
      setSkipHeaderRecord(true).
      setIgnoreEmptyLines(true).
      setTrim(true).
      get();

    List<List<String>> CSVLists = new ArrayList<>();

    try (Reader reader = Files.newBufferedReader(CSVPath)) {
      CSVParser parser = format.parse(reader);

      List<String> headers = parser.getHeaderNames();

      // loops through the parser first, IMPORTANT AS IT IS A STREAM
      for (CSVRecord record : parser) {
        List<String> temp = new ArrayList<>();

        // then safely loop through each headers
        for (String header : headers) {
          temp.add(record.get(header));
        }

        // and add them in
        CSVLists.add(temp);
      }

      return CSVLists;
    } catch (IOException | IllegalArgumentException e) {
      System.out.println("An unexpected error occured! " + e.getMessage());
      return CSVLists;
    }
  }

  public static void main(String[] args) {
    CSVFormat format = CSVFormat.DEFAULT.builder()
      .setHeader().
      setSkipHeaderRecord(true).
      setIgnoreEmptyLines(true).
      setTrim(true).
      get();

    List<List<String>> CSVLists = new ArrayList<>();

    try (Reader reader = Files.newBufferedReader(Path.of("data.csv"))) {
      CSVParser parser = format.parse(reader);

      List<String> headers = parser.getHeaderNames();

      for (CSVRecord record : parser) {
        List<String> temp = new ArrayList<>();
        for (String header : headers) {
          temp.add(record.get(header));
        }
        CSVLists.add(temp);
      }

      System.out.println(CSVLists);

    } catch (IOException | IllegalArgumentException e) {
      System.out.println("An unexpected error occured! " + e.getMessage());
      return;
    }

  }
}


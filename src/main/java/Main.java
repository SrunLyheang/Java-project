import com.microsoft.playwright.BrowserType;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
  // one shared Scanner, closing System.in would break the menu loop
  private static final Scanner getInput = new Scanner(System.in);

  private static List<String> BatchRecord(List<EvaluateTOML.RecordInputs> recordInputs, Path HTMLPath, Path CSVPath) throws Exception {
    List<String> combineStrings = new ArrayList<>();

    // for building each HTML
    List<String> variables = new ArrayList<>();
    List<String> results = new ArrayList<>();

    // For evaluating the CSV
    List<String> allInputs = new ArrayList<>();

    for (EvaluateTOML.RecordInputs r : recordInputs) allInputs.add(r.input());

    Boolean isValidCSV = ParseCSV.evaluate(CSVPath, allInputs);

    if (!isValidCSV) return combineStrings;

    List<List<String>> CSVLists = ParseCSV.parse(CSVPath);

    // loop through each headers (expose 1, 1)
    // loop through each inputs and add 1, 1 respectively
    // PEAK problem solving skills
    for (List<String> CSVList : CSVLists) {
      for (int i = 0; i < recordInputs.size(); i++) {
        String value = CSVList.get(i);
        EvaluateTOML.RecordInputs input = recordInputs.get(i);

        String v = input.input();
        String regex = input.regex();
        boolean isOptional = input.isOptional();
        String[] st = input.type().split(" ", 2);
        String t = st[0];
        String f = null;
        if (st.length > 1) f = st[1];

        try {
          if (value.isEmpty() && isOptional) {
            variables.add(v);
            results.add(value);
          } else if (value.isEmpty()) {
            throw new AssertionError(value + " cannot be Empty defined by " + v);
          } else if (value.matches(regex)) {
            if (t.equals("date")) {
              Boolean hasCorrectFormat = EvaluateTOML.isValidDateFormat(f, value);
              if (!hasCorrectFormat) {
                throw new AssertionError("Invalid date " + value + "in " + v + " !");
              }
            }
            variables.add(v);
            results.add(value);
          } else {
            throw new AssertionError("The pattern mismatches for " + value + " against " + v);
          }
        } catch (AssertionError e) {
          System.out.println(e.getMessage());
          combineStrings.clear();
          return combineStrings;
        }
      }

      String html = ConvertHTML.convertToHTML(variables, results, HTMLPath);
      combineStrings.add(html);
      variables.clear();
      results.clear();
    }

    return combineStrings;
  }

  private static String SingleRecord(List<EvaluateTOML.RecordInputs> recordInputs, Path HTMLPath) throws java.io.IOException {
    List<String> variables = new ArrayList<>();
    List<String> results = new ArrayList<>();
    for (EvaluateTOML.RecordInputs record : recordInputs) {
      while (true) {
        String v = record.input();

        // These are type checks
        // if the type is date then we'll do more stuff
        String[] st = record.type().split(" ", 2);
        String t = st[0];
        String f = null;
        if (st.length > 1) f = st[1];

        if (t.equals("date")) {
          String fc = f;
          fc = fc.replaceAll("u", "Y");
          fc = fc.replaceAll("d", "D");

          // user enter their stuff here lol
          System.out.print("Enter " + v + " (" + fc + "): ");
        } else {
          System.out.print("Enter " + v + ": ");
        }
        String var = getInput.nextLine().trim();

        // record is optional here
        // so add anything
        if (var.isEmpty() && record.isOptional()) {
          variables.add(v);
          results.add(var);
          break;
        }
        else {
          // If it is not optional
          // Don't permit empty even if they declared that way
          if (var.isEmpty()) {
            System.out.println(v + " cannot be empty!");
            continue;
          }
        }

        // Check if it actually matches the regex
        if (var.matches(record.regex())) {
          if (t.equals("date")) {
            Boolean hasCorrectFormat = EvaluateTOML.isValidDateFormat(f, var);

            if (!hasCorrectFormat) {
              System.out.println("Invalid date in " + v + "!");
              continue;
            }
          }
          variables.add(v);
          results.add(var);
          break;
        }

        System.out.println("Invalid " + v + "! Please try again.");
      }
    }

    String html = ConvertHTML.convertToHTML(variables, results, HTMLPath);

    return html;
  }

  public static void main(String[] args) throws java.io.IOException, Exception {

    // Check for arguments
    if (args.length < 2) {
      System.err.println("How to use: mvn exec:java -Dexec.args='[HTML file path] [TOML file path] [CSV file path](Optional)'");
      return;
    }

    Path HTMLPath = Path.of(args[0]);
    Path TOMLPath = Path.of(args[1]);

    if (!Files.isRegularFile(HTMLPath)) {
      System.err.println("HTML file path does not exist!");
      return;
    }

    if (!Files.isRegularFile(TOMLPath)) {
      System.err.println("TOML file path does not exist!");
      return;
    }

    Path CSVPath = null;
    if (args.length > 2 && !args[2].isBlank()) {
      CSVPath = Path.of(args[2]);

      if (!Files.isRegularFile(CSVPath)) {
        System.err.println("CSV file path does not exist!");
        return;
      }
    }

    // CSV from the arguments becomes the default for batch
    String defaultCSV = "";
    if (CSVPath != null) defaultCSV = CSVPath.toString();

    List<EvaluateTOML.RecordInputs> recordInputs = EvaluateTOML.evaluate(TOMLPath, HTMLPath);

    // If it has null
    // We know it has failed the test, so don't run the code
    if (recordInputs.contains(null)) return;

    String choice;
    do {
      System.out.println();
      System.out.println("=======================================");
      System.out.println("      PDF ENGINE - Certificate Maker");
      System.out.println("=======================================");
      System.out.println("  1. Generate one certificate");
      System.out.println("  2. Batch generate from CSV");
      System.out.println("  3. Exit");
      System.out.println("---------------------------------------");
      System.out.print("Choose: ");
      if (!getInput.hasNextLine()) break; // stdin closed (EOF): exit instead of NoSuchElementException
      choice = getInput.nextLine().trim();

      // Run what the user picked.
      // try/catch: if something fails, show the error and go back to the menu
      try {
        switch (choice) {
          case "1" -> generateOne(recordInputs, HTMLPath);
          case "2" -> generateBatch(recordInputs, HTMLPath, defaultCSV);
          case "3" -> System.out.println("Bye!");
          default -> System.out.println("Invalid choice, pick 1, 2 or 3.");
        }
      } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
      }
    } while (!choice.equals("3"));
  }

  // Menu option 1: ask for each value, then make one PDF
  private static void generateOne(List<EvaluateTOML.RecordInputs> recordInputs, Path HTMLPath) throws Exception {
    String html = SingleRecord(recordInputs, HTMLPath);

    List<String> htmlList = new ArrayList<>();
    htmlList.add(html);
    savePDFs(htmlList);
  }

  // Menu option 2: ask for a CSV file, then make one PDF per row
  private static void generateBatch(List<EvaluateTOML.RecordInputs> recordInputs, Path HTMLPath, String defaultCSV) throws Exception {
    if (defaultCSV.isBlank()) {
      System.out.print("CSV path: ");
    } else {
      System.out.print("CSV path (press Enter for " + defaultCSV + "): ");
    }

    String csv = getInput.nextLine().trim();
    if (csv.isEmpty()) csv = defaultCSV; // pressed Enter = use the default

    if (csv.isEmpty() || !Files.isRegularFile(Path.of(csv))) {
      System.out.println("CSV file path does not exist!");
      return;
    }

    List<String> htmlList = BatchRecord(recordInputs, HTMLPath, Path.of(csv));
    savePDFs(htmlList);
  }

  // The original output code from main, moved here so both menu options can use it
  private static void savePDFs(List<String> html) throws Exception {
    // there is an error!
    if (html.isEmpty()) return;

    Path outputDir = Path.of(System.getProperty("user.home"), "Desktop");
    Files.createDirectories(outputDir); // creates Desktop/certificates if it isn't there yet

    Path cDir = outputDir.resolve("certificates");
    int j = 1;
    while (Files.exists(cDir)) {
      j++;
      cDir = outputDir.resolve("certificates-" + j);
    };

    Path outputPath = cDir.resolve("certificate.pdf");
    int n = 1;
    while (Files.exists(cDir)) { // don't overwrite an existing certificate, add a number instead
      n++;
      outputPath = cDir.resolve("certificate-" + n + ".pdf");
    }

    // Use the system PATH if the execution fail
    // MUST have chrome or chromium installed!
    // the PATH name MUST be CHROMIUM_PATH that points to chromium!
    String chromePath = System.getenv("CHROMIUM_PATH");
    BrowserType.LaunchOptions opts = new BrowserType.LaunchOptions();

    if (chromePath != null && !chromePath.isBlank()) {
      opts.setExecutablePath(Path.of(chromePath));
    };

    // Render the HTML in headless Chromium and print it to PDF

    if (html.size() > 1) {
      PDFGenerator.generate(html, cDir, opts);
      System.out.println("Done! " + html.size() + " certificates saved in: " + cDir);
    } else {
      PDFGenerator.generate(html.get(0), outputPath, opts);
      System.out.println("Done! Certificate saved at: " + outputPath);
    }
  }
}


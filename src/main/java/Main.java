import com.microsoft.playwright.BrowserType;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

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
      int maxSize = CSVList.size();

      int counter = 0;
      while (counter < maxSize) {
        for (EvaluateTOML.RecordInputs input: recordInputs) {
          String value = CSVList.get(counter);

          String v = input.input();
          String regex = input.regex();
          boolean isOptional = input.isOptional();
          String[] st = input.type().split(" ");
          String t = st[0];
          String f = null;
          if (st.length > 1) f = st[1];

          try {
            if (value.isEmpty() && isOptional) {
              variables.add(v);
              results.add(value);
            } else if (value.isEmpty()) {
              // the first error
              throw new AssertionError(value + " cannot be Empty defined by " + v);
            }

            if (value.matches(regex)) {
              if (t.equals("date")) {
                Boolean hasCorrectFormat = EvaluateTOML.isValidDateFormat(f, value);

                if (!hasCorrectFormat) {
                  // the second error
                  throw new AssertionError("Invalid date " + value + "in " + v + " !");
                }
              }
              variables.add(v);
              results.add(value);
            } else {
              throw new AssertionError("The pattern mismatches for " + value + " against " + v);
            }

            counter += 1;
          } catch (AssertionError e) {
            System.out.println(e.getMessage());

            // fail once, fail the entire thing!
            combineStrings.clear();
            return combineStrings;
          }
        }

        String html = ConvertHTML.convertToHTML(variables, results, HTMLPath);

        combineStrings.add(html);

        variables.clear();
        results.clear();
      }
    }

    return combineStrings;
  }

  private static String SingleRecord(List<EvaluateTOML.RecordInputs> recordInputs, Path HTMLPath) throws java.io.IOException {
    Scanner getInput = new Scanner(System.in);

    List<String> variables = new ArrayList<>();
    List<String> results = new ArrayList<>();
    for (EvaluateTOML.RecordInputs record : recordInputs) {
      while (true) {
        String v = record.input();

        // These are type checks
        // if the type is date then we'll do more stuff
        String[] st = record.type().split(" ");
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

    getInput.close();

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

    List<EvaluateTOML.RecordInputs> recordInputs = EvaluateTOML.evaluate(TOMLPath, HTMLPath);

    // If it has null
    // We know it has failed the test, so don't run the code
    if (recordInputs.contains(null)) return;

    List<String> html = new ArrayList<>();
    if (CSVPath == null) {
      html.add(SingleRecord(recordInputs, HTMLPath));
    } else {
      html = BatchRecord(recordInputs, HTMLPath, CSVPath);
    }

    // there is an error!
    if (html.isEmpty()) return;

    Path outputDir = Path.of(System.getProperty("user.home"), "Desktop");
    Files.createDirectories(outputDir); //make sure desktop exist before sending the file

    Path outputPath = outputDir.resolve("certificate.pdf");
    int n = 1;
    while (Files.exists(outputPath)) { // don't overwrite an existing certificate, add a number instead
      n++;
      outputPath = outputDir.resolve("certificate-" + n + ".pdf");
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

    if (html.size() > 1) PDFGenerator.generate(html, outputDir, opts);
    else PDFGenerator.generate(html.get(0), outputPath, opts);
  }
}


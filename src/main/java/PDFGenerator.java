/*
 *  This file is to generate the PDF that will be written to disk
 *  Anything related to PDF options or change should be here
 *  Input: String html, Path outputPath, BrowserType.LaunchOptions opts
 *  Output: None
 */
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.LoadState;

public class PDFGenerator {
  private static void savedPDF(String html, Path outputPath, BrowserType.LaunchOptions opts) throws Exception {
    try (
        Playwright playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(opts);
        ) {
      Page page = browser.newPage(); //new tab
      page.setContent(html);
      page.waitForLoadState(LoadState.NETWORKIDLE); // wait for Google Fonts
      page.evaluate("document.fonts.ready"); //wait for fonts to be applied

      Page.PdfOptions options = new Page.PdfOptions();
      options.setPath(outputPath);
      options.setPrintBackground(true); //include background colours and images
      options.setPreferCSSPageSize(true); // uses @page size from  HTML
      page.pdf(options);
    }

    System.out.println("Saved to " + outputPath);
  }

  public static void generate(List<String> html, Path outputDir, BrowserType.LaunchOptions opts) throws Exception {
    // very cool but very dangerous fast :)
    int threads = Math.min(Runtime.getRuntime().availableProcessors(), 4);
    ExecutorService executer = Executors.newFixedThreadPool(threads);

    try {
      List<Callable<Void>> tasks = new ArrayList<>();

      int index = 0;
      for (int i = 0; i < html.size(); i++) {
        final String htmlContent = html.get(i);

        // names are picked here, before threads start, and skip files that already exist
        Path candidate;
        do {
          index++;
          candidate = outputDir.resolve("certificate_" + index + ".pdf");
        } while (Files.exists(candidate));
        final Path outputPath = candidate;

        tasks.add(() -> {
          savedPDF(htmlContent, outputPath, opts);

          return null;
        });
      }

      List<Future<Void>> features = executer.invokeAll(tasks);

      for (Future<Void> future : features) {
        future.get();
      }
    } finally {
      executer.shutdown();
    }
  }

  public static void generate(String html, Path outputPath, BrowserType.LaunchOptions opts) throws Exception {
    savedPDF(html, outputPath, opts);
  }
}


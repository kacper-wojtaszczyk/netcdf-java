package ucar.nc2.grib.grib2;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import org.junit.Assert;
import org.junit.Test;
import ucar.unidata.io.RandomAccessFile;

/**
 * Test reading GRIB2 files with multiple records containing different
 * atmospheric chemical constituent types (PDT 4.40).
 */
public class TestGrib2MultiConstituent {

  private static final String TEST_FILE = "../grib/src/test/data/cams.multi.grib2";

  @Test
  public void testMultipleConstituentTypes() throws IOException {
    try (RandomAccessFile raf = new RandomAccessFile(TEST_FILE, "r")) {
      raf.order(RandomAccessFile.BIG_ENDIAN);
      raf.seek(0);

      Grib2RecordScanner reader = new Grib2RecordScanner(raf);
      int recordCount = 0;
      Set<Integer> constituentTypes = new HashSet<>();

      System.out.println("=== Analyzing GRIB2 Multi-Constituent File ===");
      System.out.println("File: " + TEST_FILE);
      System.out.println();
      System.out.printf("%-8s %-8s %-15s %-12s %-12s%n", "Record", "PDT", "ConstituentType", "ParamCat", "ParamNum");
      System.out.println("------------------------------------------------------------");

      while (reader.hasNext()) {
        Grib2Record gr = reader.next();
        if (gr == null)
          break;

        recordCount++;
        Grib2SectionProductDefinition pdss = gr.getPDSsection();
        Grib2Pds pds = pdss.getPDS();
        int pdsTemplate = pdss.getPDSTemplateNumber();
        int paramCat = pds.getParameterCategory();
        int paramNum = pds.getParameterNumber();

        if (pdsTemplate == 40) {
          Assert.assertTrue("PDT 40 should produce Grib2Pds40 instance", pds instanceof Grib2Pds.Grib2Pds40);

          Grib2Pds.Grib2Pds40 pds40 = (Grib2Pds.Grib2Pds40) pds;
          int constituentType = pds40.getConstituentType();
          constituentTypes.add(constituentType);

          System.out.printf("%-8d %-8d %-15d %-12d %-12d%n", recordCount, pdsTemplate, constituentType, paramCat,
              paramNum);
        } else {
          System.out.printf("%-8d %-8d %-15s %-12d %-12d%n", recordCount, pdsTemplate, "N/A", paramCat, paramNum);
        }
      }

      System.out.println("------------------------------------------------------------");
      System.out.printf("Total records: %d%n", recordCount);
      System.out.printf("Unique constituent types: %d%n", constituentTypes.size());
      System.out.printf("Constituent types found: %s%n", constituentTypes);

      // Verify we have the expected number of records
      Assert.assertEquals("Expected 26 records", 26, recordCount);

      // Verify we have exactly 2 different constituent types
      Assert.assertEquals("Expected 2 unique constituent types", 2, constituentTypes.size());

      // Verify the specific constituent types are present (40008 and 40009 from GRIB2 Code Table 4.230)
      Assert.assertTrue("Expected constituent type 40008 (PM2.5)", constituentTypes.contains(40008));
      Assert.assertTrue("Expected constituent type 40009 (PM10)", constituentTypes.contains(40009));
    }
  }
}

package ucar.nc2.grib.grib2;

import java.io.IOException;
import java.util.Formatter;
import org.junit.Assert;
import org.junit.Test;
import ucar.unidata.io.RandomAccessFile;

/**
 * Test reading GRIB2 files with Product Definition Template 4.40
 * (atmospheric chemical constituents).
 */
public class TestGrib2Pds40 {

  private static final String TEST_FILE = "../grib/src/test/data/cams.pds40.grib2";

  @Test
  public void testReadPds40() throws IOException {
    try (RandomAccessFile raf = new RandomAccessFile(TEST_FILE, "r")) {
      raf.order(RandomAccessFile.BIG_ENDIAN);
      raf.seek(0);

      Grib2RecordScanner reader = new Grib2RecordScanner(raf);
      Assert.assertTrue("Expected at least one record", reader.hasNext());

      Grib2Record gr = reader.next();
      Assert.assertNotNull("Record should not be null", gr);

      Grib2SectionProductDefinition pdss = gr.getPDSsection();
      Grib2Pds pds = pdss.getPDS();

      // Verify it's PDT 40
      Assert.assertEquals("Expected PDT 40", 40, pdss.getPDSTemplateNumber());
      Assert.assertEquals("Template length should be 36", 36, pds.templateLength());

      // Verify it's a Grib2Pds40 instance
      Assert.assertTrue("PDS should be Grib2Pds40 instance", pds instanceof Grib2Pds.Grib2Pds40);

      Grib2Pds.Grib2Pds40 pds40 = (Grib2Pds.Grib2Pds40) pds;

      // Verify constituent type is readable (should be a valid code from table 4.230)
      int constituentType = pds40.getConstituentType();
      Assert.assertTrue("Constituent type should be non-negative", constituentType >= 0);

      // Verify other basic fields are accessible
      Assert.assertTrue("Time unit should be valid", pds.getTimeUnit() >= 0);
      Assert.assertTrue("Level type should be valid", pds.getLevelType1() >= 0);

      // Log what we read
      Formatter f = new Formatter();
      pds.show(f);
      System.out.printf("PDT 40 record: constituentType=%d, timeUnit=%d, forecastTime=%d, levelType1=%d%n",
          constituentType, pds.getTimeUnit(), pds.getForecastTime(), pds.getLevelType1());
      System.out.printf("PDS info: %s%n", f.toString());

      // Try reading data to ensure no errors
      float[] data = gr.readData(raf);
      Assert.assertTrue("Data array should have elements", data.length > 0);
      System.out.printf("Successfully read %d data values%n", data.length);
    }
  }

  @Test
  public void testAllRecordsPds40() throws IOException {
    try (RandomAccessFile raf = new RandomAccessFile(TEST_FILE, "r")) {
      raf.order(RandomAccessFile.BIG_ENDIAN);
      raf.seek(0);

      Grib2RecordScanner reader = new Grib2RecordScanner(raf);
      int recordCount = 0;
      int pds40Count = 0;

      while (reader.hasNext()) {
        Grib2Record gr = reader.next();
        if (gr == null)
          break;

        recordCount++;
        Grib2SectionProductDefinition pdss = gr.getPDSsection();
        Grib2Pds pds = pdss.getPDS();

        if (pdss.getPDSTemplateNumber() == 40) {
          pds40Count++;
          Assert.assertTrue("PDT 40 should produce Grib2Pds40 instance", pds instanceof Grib2Pds.Grib2Pds40);

          Grib2Pds.Grib2Pds40 pds40 = (Grib2Pds.Grib2Pds40) pds;
          int constituentType = pds40.getConstituentType();

          System.out.printf("Record %d: PDT=40, constituent=%d, param=%d.%d%n", recordCount, constituentType,
              pds.getParameterCategory(), pds.getParameterNumber());
        }
      }

      System.out.printf("Total records: %d, PDT 40 records: %d%n", recordCount, pds40Count);
      Assert.assertTrue("Expected at least one PDT 40 record", pds40Count > 0);
    }
  }
}

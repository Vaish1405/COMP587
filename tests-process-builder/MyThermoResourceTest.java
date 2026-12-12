import org.junit.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.*;
import static org.junit.Assert.*;

/** Uses a fresh Python monitor process so ru_maxrss belongs to the actual MyThermo child. */
public class MyThermoResourceTest {
    private static final int RUNS=10;
    private static final Pattern MEASUREMENT=Pattern.compile("RESOURCE_MEASUREMENT=\\{\\\"exitCode\\\":\\s*(-?\\d+),\\s*\\\"cpuSeconds\\\":\\s*([0-9.Ee+-]+),\\s*\\\"peakRssBytes\\\":\\s*(\\d+)");
    @Test public void recordChildCpuAndPeakMemoryAcrossRepeatedCommands() throws Exception {
        String os=System.getProperty("os.name").toLowerCase();
        Assume.assumeTrue("Resource monitor is implemented for macOS and Linux only.", os.contains("mac") || os.contains("linux"));
        double cpuTotal=0; long peak=0; int measured=0;
        Path state=ApplicationRunner.freshState();
        try {
            for(int i=0;i<RUNS;i++) {
                List<String> command=new ArrayList<>(List.of(ApplicationRunner.python(),"resource_monitor.py",ApplicationRunner.python(),"../application-process-builder/MyThermo.py","-tmpr","70","-tstart","08:00"));
                ProcessBuilder builder=new ProcessBuilder(command); builder.redirectErrorStream(true);
                builder.environment().put("MYTHERMO_STATE_FILE",state.toAbsolutePath().toString());
                Process process=builder.start(); ByteArrayOutputStream output=new ByteArrayOutputStream();
                Thread reader=new Thread(()->{try{process.getInputStream().transferTo(output);}catch(IOException ignored){}}); reader.setDaemon(true); reader.start();
                boolean finished=process.waitFor(ApplicationRunner.PROTECTIVE_TIMEOUT_SECONDS,TimeUnit.SECONDS);
                if (!finished) { process.destroyForcibly(); process.waitFor(1,TimeUnit.SECONDS); }
                assertTrue("Resource monitor timed out",finished);
                process.getInputStream().close(); reader.join(1000);
                String text=output.toString(StandardCharsets.UTF_8); Matcher match=MEASUREMENT.matcher(text);
                assertTrue("Missing resource measurement: "+text,match.find());
                assertEquals("Measured application exit status: "+text,0,Integer.parseInt(match.group(1)));
                assertEquals("Monitor must return the application's status: "+text,0,process.exitValue());
                cpuTotal+=Double.parseDouble(match.group(2)); peak=Math.max(peak,Long.parseLong(match.group(3))); measured++;
            }
        } finally { ApplicationRunner.deleteState(state); }
        System.out.printf("RESOURCE schedule runs=%d cpuSecondsTotal=%.4f cpuSecondsAverage=%.4f peakRSSBytes=%d (project observation budget: 64 MiB)%n",measured,cpuTotal,cpuTotal/measured,peak);
        assertEquals(RUNS,measured);
        assertTrue("Project-defined observation budget exceeded",peak < 64L*1024*1024);
    }
}

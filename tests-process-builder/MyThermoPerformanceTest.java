import org.junit.Test;
import static org.junit.Assert.*;

/** End-to-end response-time tests. The 2,000 ms threshold is the assignment requirement. */
public class MyThermoPerformanceTest {
    private static final int RUNS = 10;
    private void measure(String name, int expectedExit, String... args) throws Exception {
        long min=Long.MAX_VALUE, max=0, sum=0; int over=0;
        StringBuilder samples = new StringBuilder();
        for (int i=0; i<RUNS; i++) {
            ApplicationRunner.Result r = ApplicationRunner.run(args);
            assertFalse(name + " timed out", r.timedOut); assertEquals(r.output, expectedExit, r.exitCode);
            min=Math.min(min,r.nanos); max=Math.max(max,r.nanos); sum+=r.nanos;
            if (r.nanos > 2_000_000_000L) over++;
            samples.append(String.format("%.1f ", r.millis()));
            assertTrue(name + " exceeded the two-second requirement: " + r.millis() + " ms", r.nanos <= 2_000_000_000L);
        }
        System.out.printf("PERF %-18s samples(ms)=[%s] min=%.1f max=%.1f avg=%.1f over2s=%d PASS%n", name, samples, min/1e6, max/1e6, sum/(RUNS*1e6), over);
    }
    @Test public void defaultExecution() throws Exception { measure("default",0); }
    @Test public void setRange() throws Exception { measure("set range",0,"-rmin","65","-rmax","75"); }
    @Test public void setSchedule() throws Exception { measure("set schedule",0,"-tmpr","70","-tstart","08:00"); }
    @Test public void reset() throws Exception { measure("reset",0,"--reset"); }
    @Test public void help() throws Exception { measure("help",0,"?"); }
    @Test public void unknownArgument() throws Exception { measure("unknown argument",2,"-unknown"); }
    @Test public void invalidTemperature() throws Exception { measure("invalid temperature",2,"-tmpr","80","-tstart","08:00"); }
    @Test public void invalidTime() throws Exception { measure("invalid time",2,"-tmpr","70","-tstart","25:00"); }
}

import org.junit.Test;
import java.nio.file.Path;
import static org.junit.Assert.*;

/** Workloads use 20 repetitions: a project-defined smoke reliability sample. */
public class MyThermoReliabilityTest {
    private static final int RUNS=20;
    private ApplicationRunner.Result run(Path state, String... args) throws Exception { return ApplicationRunner.run(state,args); }
    private void assertShow(Path state, String expected) throws Exception {
        ApplicationRunner.Result shown=run(state,"--show");
        assertFalse(shown.timedOut); assertEquals(shown.output,0,shown.exitCode); assertEquals(expected,shown.output.trim());
    }
    @Test public void repeatedValidCommandsAreConsistent() throws Exception {
        Path state=ApplicationRunner.freshState(); int successful=0, timeouts=0, unexpected=0;
        try { for(int i=0;i<RUNS;i++) { ApplicationRunner.Result r=run(state,"-rmin","65","-rmax","75"); if(r.timedOut) timeouts++; else if(r.exitCode==0) successful++; else unexpected++; }
            assertShow(state,"Current range: 65 - 75");
        } finally { ApplicationRunner.deleteState(state); }
        System.out.printf("RELIABILITY valid attempted=%d successful=%d unexpected=%d timeouts=%d%n",RUNS,successful,unexpected,timeouts);
        assertEquals(RUNS,successful); assertEquals(0,unexpected); assertEquals(0,timeouts);
    }
    @Test public void repeatedInvalidCommandsAreGraceful() throws Exception {
        int rejected=0, crashes=0, timeouts=0;
        for(int i=0;i<RUNS;i++) { ApplicationRunner.Result r=ApplicationRunner.run("-tmpr","80","-tstart","08:00"); if(r.timedOut) timeouts++; else if(r.exitCode==2&&r.output.contains("Temperature must")) rejected++; else crashes++; }
        System.out.printf("RELIABILITY invalid attempted=%d expectedRejections=%d crashes=%d timeouts=%d%n",RUNS,rejected,crashes,timeouts);
        assertEquals(RUNS,rejected); assertEquals(0,crashes); assertEquals(0,timeouts);
    }
    @Test public void errorRecoveryAndMixedWorkload() throws Exception {
        Path state=ApplicationRunner.freshState(); int recovery=0, stateConsistent=0, failures=0, timeouts=0;
        try { for(int i=0;i<RUNS;i++) { ApplicationRunner.Result bad=run(state,"-bad"); ApplicationRunner.Result good=run(state,"-tmpr","70","-tstart","08:00");
                if(bad.timedOut||good.timedOut) { timeouts++; continue; }
                if(bad.exitCode==2&&good.exitCode==0) { recovery++; ApplicationRunner.Result shown=run(state,"--show"); if(shown.exitCode==0&&!shown.timedOut&&shown.output.trim().equals("Current scheduled temperature: 70 starting 08:00")) stateConsistent++; else failures++; } else failures++;
            }
        } finally { ApplicationRunner.deleteState(state); }
        System.out.printf("RELIABILITY mixed attempted=%d successfulRecoveries=%d stateConsistency=%d unexpectedFailures=%d timeouts=%d%n",RUNS*2,recovery,stateConsistent,failures,timeouts);
        assertEquals(RUNS,recovery); assertEquals(RUNS,stateConsistent); assertEquals(0,failures); assertEquals(0,timeouts);
    }
    @Test public void savedSettingsSurviveAndInvalidInputDoesNotCorruptThem() throws Exception {
        Path state=ApplicationRunner.freshState();
        try { assertEquals(0,run(state,"-rmin","65","-rmax","75").exitCode); assertShow(state,"Current range: 65 - 75");
            assertEquals(2,run(state,"-rmin","80","-rmax","81").exitCode); assertShow(state,"Current range: 65 - 75");
            assertEquals(0,run(state,"-tmpr","70","-tstart","08:00","-tend","09:30").exitCode); assertShow(state,"Current scheduled temperature: 70 starting 08:00 till 09:30");
        } finally { ApplicationRunner.deleteState(state); }
    }
    @Test public void resetClearsScheduleRepeatedly() throws Exception {
        Path state=ApplicationRunner.freshState();
        try { for(int i=0;i<RUNS;i++) { assertEquals(0,run(state,"-tmpr","70","-tstart","08:00","-tend","09:30").exitCode); assertShow(state,"Current scheduled temperature: 70 starting 08:00 till 09:30");
                assertEquals(0,run(state,"--reset").exitCode); assertShow(state,"Current range: 69 - 73"); }
        } finally { ApplicationRunner.deleteState(state); }
    }
}

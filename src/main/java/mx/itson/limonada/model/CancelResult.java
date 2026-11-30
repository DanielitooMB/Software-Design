package mx.itson.limonada.model;
public class CancelResult { private final boolean reassigned; private final String patientName; private final int waitingBefore;
 public CancelResult(boolean reassigned,String patientName,int waitingBefore){this.reassigned=reassigned;this.patientName=patientName;this.waitingBefore=waitingBefore;}
 public boolean isReassigned(){return reassigned;} public String getPatientName(){return patientName;} public int getWaitingBefore(){return waitingBefore;}
}

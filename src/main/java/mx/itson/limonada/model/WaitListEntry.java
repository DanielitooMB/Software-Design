package mx.itson.limonada.model;
import java.time.LocalDateTime;
public class WaitListEntry {
 private final int id,patientId,doctorId,place; private final String patient,rut,doctor,specialty,reason; private final LocalDateTime createdAt;
 public WaitListEntry(int id,int patientId,int doctorId,int place,String patient,String rut,String doctor,String specialty,String reason,LocalDateTime createdAt){this.id=id;this.patientId=patientId;this.doctorId=doctorId;this.place=place;this.patient=patient;this.rut=rut;this.doctor=doctor;this.specialty=specialty;this.reason=reason;this.createdAt=createdAt;}
 public int getId(){return id;} public int getPatientId(){return patientId;} public int getDoctorId(){return doctorId;} public int getPlace(){return place;} public String getPatient(){return patient;} public String getRut(){return rut;} public String getDoctor(){return doctor;} public String getSpecialty(){return specialty;} public String getReason(){return reason;} public LocalDateTime getCreatedAt(){return createdAt;}
}

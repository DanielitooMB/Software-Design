package mx.itson.limonada.controller;
import java.sql.*; import mx.itson.limonada.db.DbConnection; import mx.itson.limonada.model.*;
public class AppointmentController {
 public Appointment getNext(){
  String sql="SELECT a.id,a.doctor_id,a.date,a.time,a.location,a.reason,a.status,a.patient_id,d.name doctor_name,d.specialty,p.rut,p.name patient_name,p.age,p.status patient_status FROM appointment a JOIN doctor d ON d.id=a.doctor_id LEFT JOIN patient p ON p.id=a.patient_id WHERE a.status=1 ORDER BY a.date,a.time LIMIT 1";
  try(Connection c=DbConnection.getInstance().open();PreparedStatement ps=c.prepareStatement(sql);ResultSet r=ps.executeQuery()){
   if(!r.next()) return null;
   Doctor d=new Doctor(r.getInt("doctor_id"),r.getString("doctor_name"),r.getString("specialty"),true);
   Appointment a=new Appointment(r.getInt("id"),d,r.getDate("date").toLocalDate(),r.getTime("time").toLocalTime(),r.getString("location"),r.getString("reason"),r.getBoolean("status"));
   a.setPatientId(r.getInt("patient_id")); return a;
  }catch(SQLException e){throw new IllegalStateException("No se pudieron cargar las citas: "+e.getMessage(),e);}
 }
}

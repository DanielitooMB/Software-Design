package mx.itson.limonada.controller;
import java.sql.*; import mx.itson.limonada.db.DbConnection; import mx.itson.limonada.model.CancelResult;
public class CancelAppointmentController {
 public CancelResult cancel(int appointmentId)throws SQLException{
  try(Connection c=DbConnection.getInstance().open()){
   c.setAutoCommit(false); try{
    int doctorId; java.sql.Date date; java.sql.Time time;
    try(PreparedStatement p=c.prepareStatement("SELECT doctor_id,`date`,`time` FROM appointment WHERE id=? AND status=1 FOR UPDATE")){p.setInt(1,appointmentId);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("La cita ya no está activa.");doctorId=r.getInt(1);date=r.getDate(2);time=r.getTime(3);}}
    int waiting=0;try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM wait_list w JOIN patient pt ON pt.id=w.patient_id WHERE w.doctor_id=? AND w.status='WAITING' AND pt.status=1")){p.setInt(1,doctorId);try(ResultSet r=p.executeQuery()){r.next();waiting=r.getInt(1);}}
    int entryId=-1,patientId=-1;String patientName=null;
    String find="SELECT w.id,w.patient_id,p.name FROM wait_list w JOIN patient p ON p.id=w.patient_id WHERE w.doctor_id=? AND w.status='WAITING' AND p.status=1 ORDER BY w.created_at,w.id LIMIT 1 FOR UPDATE";
    try(PreparedStatement p=c.prepareStatement(find)){p.setInt(1,doctorId);try(ResultSet r=p.executeQuery()){if(r.next()){entryId=r.getInt(1);patientId=r.getInt(2);patientName=r.getString(3);}}}
    if(entryId>=0){try(PreparedStatement p=c.prepareStatement("UPDATE appointment SET patient_id=?,reason=NULL WHERE id=?")){p.setInt(1,patientId);p.setInt(2,appointmentId);p.executeUpdate();}try(PreparedStatement p=c.prepareStatement("UPDATE wait_list SET status='ASSIGNED',assigned_appointment_id=?,assigned_at=CURRENT_TIMESTAMP WHERE id=? AND status='WAITING'")){p.setInt(1,appointmentId);p.setInt(2,entryId);if(p.executeUpdate()!=1)throw new SQLException("La entrada de espera cambió; intenta nuevamente.");}c.commit();return new CancelResult(true,patientName,waiting);}
    try(PreparedStatement p=c.prepareStatement("DELETE FROM appointment WHERE id=?")){p.setInt(1,appointmentId);p.executeUpdate();}c.commit();return new CancelResult(false,null,waiting);
   }catch(SQLException e){c.rollback();throw e;}
  }
 }
}

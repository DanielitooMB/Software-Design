package mx.itson.limonada.controller;
import java.sql.*; import java.util.*; import mx.itson.limonada.db.DbConnection; import mx.itson.limonada.model.WaitListEntry;
public class WaitListController {
 public List<WaitListEntry> getWaiting(Integer doctorId) throws SQLException {
  String sql="SELECT w.id,w.patient_id,w.doctor_id,w.reason,w.created_at,p.name patient,p.rut,d.name doctor,d.specialty FROM wait_list w JOIN patient p ON p.id=w.patient_id JOIN doctor d ON d.id=w.doctor_id WHERE w.status='WAITING' AND p.status=1 AND d.status=1 "+(doctorId==null?"":"AND w.doctor_id=? ")+"ORDER BY w.doctor_id,w.created_at,w.id";
  List<WaitListEntry> out=new ArrayList<>(); Map<Integer,Integer> places=new HashMap<>();
  try(Connection c=DbConnection.getInstance().open();PreparedStatement ps=c.prepareStatement(sql)){if(doctorId!=null)ps.setInt(1,doctorId);try(ResultSet r=ps.executeQuery()){while(r.next()){int did=r.getInt("doctor_id"),place=places.merge(did,1,Integer::sum);out.add(new WaitListEntry(r.getInt("id"),r.getInt("patient_id"),did,place,r.getString("patient"),r.getString("rut"),r.getString("doctor"),r.getString("specialty"),r.getString("reason"),r.getTimestamp("created_at").toLocalDateTime()));}}} return out;
 }
 public int countWaiting(int doctorId)throws SQLException{try(Connection c=DbConnection.getInstance().open();PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM wait_list w JOIN patient p ON p.id=w.patient_id WHERE w.doctor_id=? AND w.status='WAITING' AND p.status=1")){p.setInt(1,doctorId);try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);}}}
 public int add(int patientId,int doctorId,String reason)throws SQLException,WaitListException{
  if(reason==null||reason.trim().isEmpty())throw new WaitListException("Escribe el motivo de consulta.");
  try(Connection c=DbConnection.getInstance().open()){
   c.setAutoCommit(false); try{
    try(PreparedStatement p=c.prepareStatement("SELECT status FROM patient WHERE id=? FOR UPDATE")){p.setInt(1,patientId);try(ResultSet r=p.executeQuery()){if(!r.next()||!r.getBoolean(1))throw new WaitListException("El paciente no existe o está inactivo.");}}
    try(PreparedStatement p=c.prepareStatement("SELECT status FROM doctor WHERE id=?")){p.setInt(1,doctorId);try(ResultSet r=p.executeQuery()){if(!r.next()||!r.getBoolean(1))throw new WaitListException("El médico no existe o está inactivo.");}}
    try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM wait_list WHERE patient_id=? AND doctor_id=? AND status='WAITING'")){p.setInt(1,patientId);p.setInt(2,doctorId);try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)>0)throw new WaitListException("Este paciente ya está esperando con ese médico.");}}
    try(PreparedStatement p=c.prepareStatement("INSERT INTO wait_list(patient_id,doctor_id,reason,status) VALUES(?,?,?,'WAITING')",Statement.RETURN_GENERATED_KEYS)){p.setInt(1,patientId);p.setInt(2,doctorId);p.setString(3,reason.trim());p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){r.next();int id=r.getInt(1);c.commit();return id;}}
   }catch(Exception e){c.rollback();if(e instanceof WaitListException w)throw w;if(e instanceof SQLException q)throw q;throw new SQLException(e);}
  }
 }
 public void remove(int entryId)throws SQLException{try(Connection c=DbConnection.getInstance().open();PreparedStatement p=c.prepareStatement("UPDATE wait_list SET status='CANCELLED' WHERE id=? AND status='WAITING'")){p.setInt(1,entryId);if(p.executeUpdate()==0)throw new SQLException("La entrada ya no está esperando.");}}
}

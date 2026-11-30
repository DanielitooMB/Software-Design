/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.itson.limonada.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import mx.itson.limonada.db.DbConnection;
import mx.itson.limonada.model.Patient;

/**
 *
 * @author Daniel
 */
public class PatientController {
    
    public ArrayList<Patient> getAll() {
        ArrayList<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patient";
        try (Connection cx = DbConnection.getInstance().open();
             PreparedStatement ps = cx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Patient(
                    rs.getInt("id"),
                    rs.getString("rut"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getBoolean("status")
                ));
            }

        } catch (SQLException ex) {
            System.getLogger(PatientController.class.getName())
                  .log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return list;
    }
    

    public Patient getById(int id) {
        String sql = "SELECT * FROM patient WHERE id=?";
        try (Connection cx = DbConnection.getInstance().open(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return new Patient(rs.getInt("id"),rs.getString("rut"),rs.getString("name"),rs.getInt("age"),rs.getBoolean("status")); }
        } catch(SQLException ex) { throw new IllegalStateException("No se pudo cargar el paciente: "+ex.getMessage(),ex); }
        return null;
    }
}

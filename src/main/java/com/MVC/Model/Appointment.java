package com.MVC.Model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import jakarta.servlet.http.HttpSession;

public class Appointment {
	private Connection con;
	HttpSession se;
	public Appointment(HttpSession session) {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			con=DriverManager.getConnection("jdbc:mysql://localhost:3306/pethub2","root","tiger" );
			se=session;
		} catch (ClassNotFoundException | SQLException e) {
			
			e.printStackTrace();
		}
	}
//	public String addPatient(String name,String phone,String date,String disease) {
//		PreparedStatement ps=null;
//		String status="";
//		String query="SELECT * FROM patient WHERE phone='"+phone + "'or disease='"+disease+"';";
//		try {
//			Statement st = null;
//			ResultSet rs = null;
//			st=con.createStatement();
//			rs=st.executeQuery(query);
//			boolean b = rs.next();
//			if(b) {
//				status="existed";
//			}
//			else {
//				ps=con.prepareStatement("insert into patient values(?,?,?,?)");
//				ps.setString(1, name);
//				ps.setString(2, phone);
//				ps.setString(3, date);
//				ps.setString(4, disease);
//				int a=ps.executeUpdate();
//				if(a>0) {
//					status="success";
//				}else {
//					status="failure";
//				}
//			}
//		}
//		catch(Exception e) {
//			e.printStackTrace();
//		}
//		
//		return status;
//		
//	}
	public String addPatient(String name, String phone, String date, String disease) {
	    PreparedStatement ps = null;
	    ResultSet rs = null;
	    String status = "";

	    try {
	        // Step 1: Create a SQL query to count how many appointments are booked for the selected date
	        String countQuery = "SELECT COUNT(*) FROM patient WHERE date = ?";

	        // Prepare the SQL statement and set the appointment date
	        ps = con.prepareStatement(countQuery);
	        ps.setString(1, date);

	        // Execute the query and get the result
	        rs = ps.executeQuery();

	        // If there are already 10 or more appointments on that date, return "limit_reached"
	        if (rs.next()) {
	            int appointmentCount = rs.getInt(1);  // Get the count from the result
	            if (appointmentCount >= 10) {
	                return "limit_reached";
	            }
	        }


	        // ✅ Step 2: Check for duplicate entry (optional but cleaner now)
	        String checkQuery = "SELECT * FROM patient WHERE phone = ? AND date = ?";
	        ps = con.prepareStatement(checkQuery);
	        ps.setString(1, phone);
	        ps.setString(2, date);
	        rs = ps.executeQuery();
	        if (rs.next()) {
	            return "existed";
	        }

	        // ✅ Step 3: Insert if all conditions passed
	        String insertQuery = "INSERT INTO patient (name, phone, date, disease) VALUES (?, ?, ?, ?)";
	        ps = con.prepareStatement(insertQuery);
	        ps.setString(1, name);
	        ps.setString(2, phone);
	        ps.setString(3, date);
	        ps.setString(4, disease);
	        int rows = ps.executeUpdate();

	        if (rows > 0) {
	            status = "success";
	        } else {
	            status = "failure";
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	        status = "error";
	    } finally {
	        try { if (rs != null) rs.close(); } catch (Exception ignored) {}
	        try { if (ps != null) ps.close(); } catch (Exception ignored) {}
	    }

	    return status;
	}

	public ArrayList<AppointmentPojo> getAppinfo(){
		PreparedStatement ps = null;
		ResultSet rs = null;
		ArrayList<AppointmentPojo> al = new ArrayList<>();
		try {
		    String query = "select * from patient";
		    ps = con.prepareStatement(query);
		   
		    rs = ps.executeQuery();
		    while (rs.next()) {
		        AppointmentPojo a = new AppointmentPojo();
		        a.setP_name(rs.getNString("p_name"));
		        a.setPhone(rs.getNString("phone"));
		        a.setDate(rs.getDate("appointment_date"));
		        a.setDisease(rs.getString("disease"));
		        al.add(a);
		    }
		} catch (SQLException e) {
		    e.printStackTrace();
		} finally {
		    if (rs != null) {
		        try {
		            rs.close();
		        } catch (SQLException e) {
		            e.printStackTrace();
		        }
		    }
		    if (ps != null) {
		        try {
		            ps.close();
		        } catch (SQLException e) {
		            e.printStackTrace();
		        }
		    }
		}
		return al;
	}
	

}

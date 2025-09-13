package com.bank;
import java.sql.*;
public class DBconnection {
	private static final String URL="jdbc:mysql://localhost:3306/banking_db";
	private static final String USER="root";
	private static final String PASSWORD="";
	public static Connection getConnection() {
		try {
			return DriverManager.getConnection(URL,USER,PASSWORD);
		}
		catch(SQLException e) {
			System.out.println("Database Connection Failed"+e.getMessage());
			return null;
		}
	}
}

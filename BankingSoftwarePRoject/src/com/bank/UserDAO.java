package com.bank;
import java.sql.*;
public class UserDAO {
	public boolean createAccount(String name,String email,String password) {
		String sql="Insert Into account(name,email,password,balance)Values(?,?,?,?)";
		try(Connection conn=DBconnection.getConnection();
				PreparedStatement stmt=conn.prepareStatement(sql)){
			stmt.setString(1, name);
			stmt.setString(2, email);
			stmt.setString(3, password);
			stmt.setDouble(4, 0.0);
			int rows=stmt.executeUpdate();
			return rows>0;
		}
		catch(SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	public boolean login(String email,String password) {
		String sql="Select * from account where email=? AND password=?";
		try(Connection conn=DBconnection.getConnection();
				PreparedStatement stmt=conn.prepareStatement(sql)){
			stmt.setString(1, email);
			stmt.setString(2, password);
			ResultSet rs=stmt.executeQuery();
			return rs.next();
		}
		catch(SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	public boolean deposit(int accountId, double amount) {
		String updateBalance="update account set balance=balance+? where id=?";
		String insertTxn="insert into transactions(account_id,atype,amount,balance_after) values (?,'Deposit',?,?)";
		try(Connection conn=DBconnection.getConnection()){
			conn.setAutoCommit(false);
			try(PreparedStatement stmt1=conn.prepareStatement(updateBalance);
					PreparedStatement stmt2=conn.prepareStatement(insertTxn)){
				stmt1.setDouble(1, amount);
				stmt1.setInt(2, accountId);
				stmt1.executeUpdate();
				double newBalance=0.0;
				try(PreparedStatement stmt3=conn.prepareStatement("select balance from account where id=?")){
					stmt3.setInt(1, accountId);
					ResultSet rs=stmt3.executeQuery();
					if(rs.next()) {
						newBalance=rs.getDouble("balance");
					}
				}
				
				stmt2.setInt(1, accountId);
				stmt2.setDouble(2, amount);
				stmt2.setDouble(3, newBalance);
				stmt2.executeUpdate();
				conn.commit();
				return true;
			}
			catch(SQLException e) {
				conn.rollback();
				e.printStackTrace();
				return false;
			}
		}
		catch(SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	public boolean withdraw(int accountId,double amount) {
		String checkBalance="select balance from account where id=?";
		String updateBalance="update account set balance=balance-? where id=?";
		String insertTxn="insert into transactions (account_id,atype,amount,balance_after) values(?,'withdraw',?,?)";
		try(Connection conn=DBconnection.getConnection()){
			conn.setAutoCommit(false);
			try(PreparedStatement stmt1=conn.prepareStatement(checkBalance)){
				stmt1.setInt(1, accountId);
				ResultSet rs=stmt1.executeQuery();
				if(rs.next()) {
					double balance=rs.getDouble("balance");
					if(balance<amount) {
						System.out.println("Insufficiant Balance!");
						return false;
					}
				}
			}
			try(PreparedStatement stmt2=conn.prepareStatement(updateBalance);
					PreparedStatement stmt3=conn.prepareStatement(insertTxn)){
				stmt2.setDouble(1, amount);
				stmt2.setInt(2, accountId);
				stmt2.executeUpdate();
				double newBalance=0.0;
				try(PreparedStatement stmt1=conn.prepareStatement("select balance from account where id=?")){
					stmt1.setInt(1, accountId);
					ResultSet rs=stmt1.executeQuery();
					if(rs.next()) {
						newBalance=rs.getDouble("balance");
					}
				}
				
				stmt3.setInt(1, accountId);
				stmt3.setDouble(2, amount);
				stmt3.setDouble(3, newBalance);
				stmt3.executeUpdate();
				
				conn.commit();
				return true;
			}
			catch(SQLException e) {
				conn.rollback();
				e.printStackTrace();
				return false;
			}
		}
		catch(SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	public double checkBalance(int accountId) {
		String sql="select balance from account where id=?";
		try(Connection conn=DBconnection.getConnection();
				PreparedStatement stmt=conn.prepareStatement(sql)){
			stmt.setInt(1, accountId);
			ResultSet rs=stmt.executeQuery();
			if(rs.next()) {
				return rs.getDouble("balance");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		
		return 0.0;
	}
	public int getAccountIdByEmail(String email) {
		try(Connection conn=DBconnection.getConnection();
				PreparedStatement ps=conn.prepareStatement("select id from account where email=?")){
			ps.setString(1, email);
			ResultSet rs=ps.executeQuery();
			if(rs.next()) {
				return rs.getInt("id");
			}
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return -1;
	}
	public void miniStatement(int accountId) {
		String sql="select atype,amount,timestamp from transactions where account_id=? order by timestamp desc limit 5";
		try(Connection conn=DBconnection.getConnection();
				PreparedStatement stmt=conn.prepareStatement(sql)){
				stmt.setInt(1, accountId);
				ResultSet rs=stmt.executeQuery();
				System.out.println("-------Mini Statement-------");
				while(rs.next()) {
					String type=rs.getString("atype");
					double amount=rs.getDouble("amount");
					String time=rs.getString("timestamp");
					System.out.println(type+"|"+amount+"|"+time);
				}
				System.out.println("-------------------------");
		}catch(Exception e) {
			e.printStackTrace();
		}
	}
}

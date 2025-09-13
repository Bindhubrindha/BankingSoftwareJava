package com.bank;
import java.util.*;
public class MainApp {
	public static void main(String[] args) {
		Scanner sc=new Scanner(System.in);
		UserDAO userdao=new UserDAO();
		while(true) {
			System.out.println("\n==== Banking System ====");
			System.out.println("1.Create Account");
			System.out.println("2.Login");
			System.out.println("3.Exit");
			System.out.println("Choose:");
			int choice=sc.nextInt();
			sc.nextLine();
			switch(choice) {
			case 1:
				System.out.println("Enter Name:");
				String name=sc.nextLine();
				System.out.println("Enter Emailid:");
				String email=sc.nextLine();
				System.out.println("Enter Password:");
				String password=sc.nextLine();
				if(userdao.createAccount(name, email, password)) {
					System.out.println("Account Created Succcessfully");
				}
				else
					System.out.println("Failed to create account.");
				break;
			case 2:
				System.out.println("Enter Emailid:");
				String loginemail=sc.nextLine();
				System.out.println("Enter Password:");
				String loginpassword=sc.nextLine();
				if(userdao.login(loginemail, loginpassword)) {
					System.out.println("Login Successful!");
					int accountId=userdao.getAccountIdByEmail(loginemail);
					while(true) {
						System.out.println("\n--- Banking Menu ---");
				        System.out.println("1. Deposit");
				        System.out.println("2. Withdraw");
				        System.out.println("3. Check Balance");
				        System.out.println("4.Get mini statement");
				        System.out.println("5. Logout");
				        System.out.print("Choose: ");
				        int bankChoice=sc.nextInt();
				        switch(bankChoice) {
				        case 1:
				        	System.out.println("Enter amount to deposit");
				        	double depositAmt=sc.nextDouble();
				        	if(userdao.deposit(accountId, depositAmt)) {
				        		System.out.println("Deposit successful!");
				        	}
				        	else
				        		System.out.println("Failed!--");
				        	break;
				        case 2:
				        	System.out.print("Enter amount to withdraw: ");
			                double withdrawAmt = sc.nextDouble();
			                if (userdao.withdraw(accountId, withdrawAmt)) {
			                    System.out.println("Withdrawal successful!");
			                } else {
			                    System.out.println("Withdrawal failed!");
			                }
			                break;
				        case 3:
			                double balance = userdao.checkBalance(accountId);
			                System.out.println("Current Balance: " + balance);
			                break;
				        case 4:
				        	System.out.println("Get Mini Statement");
				        	userdao.miniStatement(accountId);
				        	break;
			            case 5:
			                System.out.println("Logged out.");
			                break;
				        }
				        if(bankChoice==5)
				        	break;
					}
				}
				else {
					System.out.println("Invalid credentials.");
				}
				break;
			case 3:
				System.out.println("Exiting...");
				sc.close();
				System.exit(0);
			}
		}
	}
}

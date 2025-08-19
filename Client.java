import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client
{
	public static void main(String[] args)
	{
		Scanner scanner = new Scanner(System.in);

		System.out.print("Enter Server IP: ");
		String serverIP = scanner.nextLine();

		System.out.print("Enter Server Port: ");
		int port = scanner.nextInt();
		scanner.nextLine();	// Consume the newline

		System.out.print("Enter your username: ");
		String username = scanner.nextLine();




		try(Socket socket = new Socket(serverIP, port);
			DataOutputStream dout = new DataOutputStream(socket.getOutputStream());
			DataInputStream din = new DataInputStream(socket.getInputStream()))
		{
			dout.writeUTF(username);
			dout.flush();


			new Thread(() -> {
				try
				{
					while(true)
					{
						String message = din.readUTF();
						System.out.print("\r" + new String(new char[50]).replace("\0", " ") + "\r");	// Clear the line
						System.out.println(message);
						System.out.print("You: ");
					}
				}
				catch(IOException i)
				{
					// System.out.println("Disconnected from server.");
				}
			}).start();

			System.out.println("Connected to the server as " + username);
			System.out.print("You: ");

			String message;
			while(true)
			{
				message = scanner.nextLine();
				if(!message.equals(""))
				{
					if(message.startsWith("/"))
					{
						Commands(message, din, dout, socket);
					}
					else
					{
						dout.writeUTF(message);
					}
					
					dout.flush();

					if(message.equalsIgnoreCase("/leave"))
					{
						break;
					}
				}
				System.out.print("You: ");		
			}
		}
		catch(IOException i)
		{
			System.out.println("Connection Error: " + i.getMessage());
		}
	}

	public static void Commands(String message, DataInputStream din, DataOutputStream dout, Socket socket) throws IOException
	{
		dout.writeUTF(message);
		dout.flush();
	
		switch(message)
		{
			case "/leave":
				dout.flush();
				dout.close();
				din.close();
				socket.close();
				System.out.println("Disconnecting from the server...");
				break;

			case "/say_hey":
				System.out.println("Hey!");
				break;

			case "/clear":
				System.out.print("\033[H\033[2J");
				System.out.flush();
				break;

				
			case "/list":
				// dout.writeUTF("/list");	// Don't need this since the message is
				// dout.flush();			// Already being sent to server in the start of Commands funtion

				// We can't remove this altogether since it won't be recognized
				// as a command then and we will get error message...
				break;
				
			case "/help":
				System.out.println("Commands:");
				System.out.println("1. /leave");
				System.out.println("2. /clear");
				System.out.println("3. /help");
				System.out.println("4. /say_hey");
				System.out.println("5. /list");
				
			default:
				System.out.println("ERROR: This commands doesn't exist...");
				break;
		}
	}
}

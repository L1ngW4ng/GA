import java.io.*;
import java.net.*;
import java.util.*;

public class Server
{
	private static final List<ClientHandler> clients = new ArrayList<>();

	public static void main(String[] args)
	{
		Scanner scanner = new Scanner(System.in);

		System.out.print("Enter the port to host the server on: ");
		int port = scanner.nextInt();
		scanner.nextLine();

		try
		{
			ServerSocket serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"));
			System.out.println("Server started on port " + port);

			new Thread(() -> {
				while(true)
				{
					String command = scanner.nextLine();

					switch(command)
					{
						case "/list":
							synchronized(clients)
							{
								System.out.println("Conncted clients:");
								for(ClientHandler client : clients)
								{
									System.out.println("- " + client.username);
								}
								System.out.println("\n");
							}
							break;

						case "/shutdown":
							System.out.println("Shitting down server...\n");
							System.exit(0);
							break;

						default:
							System.out.println("Unknown server command: " + command + "\n");
							break;
					}
				}
			}).start();

			while(true)
			{
				Socket clientSocket = serverSocket.accept();
				new Thread(new ClientHandler(clientSocket)).start();
			}
		}
		catch(IOException i)
		{
			i.printStackTrace();
		}
	}

	static class ClientHandler implements Runnable
	{
		private final Socket socket;
		private DataInputStream din;
		private DataOutputStream dout;
		private String username;

		public ClientHandler(Socket socket)
		{
			this.socket = socket;
		}

		@Override
		public void run()
		{
			try
			{
				din = new DataInputStream(socket.getInputStream());
				dout = new DataOutputStream(socket.getOutputStream());

				username = din.readUTF();
				System.out.println(username + " has joined.\n");

				synchronized(clients)
				{
					clients.add(this);
					broadcastMessage("SERVER: " + username + " has joined the chat!", null);
				}

				String message;
				while(true)
				{
					message = din.readUTF();
					if(message.equalsIgnoreCase("stop"))
					{
						break;
					}

					if(message.startsWith("/"))
					{
						switch(message)
						{
							case "/list":
								StringBuilder listMessage = new StringBuilder("Connected clients:\n");
								synchronized(clients)
								{
									for(ClientHandler client : clients)
									{
										listMessage.append("- ").append(client.username).append("\n");
									}
								}
								sendMessage(listMessage.toString());
								break;

							default:
								System.out.println("This command doesn't exist...");
								break;
						}


						
						System.out.println(username + " ran command: " + message + "\n");
						// continue;
					}
					else
					{
						broadcastMessage(username + ": " + message, this);
					}
				}

				System.out.println(username + " has left.\n");
				synchronized(clients)
				{
					clients.remove(this);
					broadcastMessage("SERVER: " + username + " has left the chat.", null);
				}

				din.close();
				dout.close();
				socket.close();
			}
			catch(IOException i)
			{
				System.out.println(username + " disconnected.\n");
			}
			finally
			{
				try
				{
					synchronized(clients)
					{
						clients.remove(this);
						broadcastMessage("SERVER: " + username + " has left the chat.", null);
					}
					if(din != null) din.close();
					if(dout != null) dout.close();
					if(socket != null) socket.close();
				} catch(IOException i) {}
			}
		}

		private void sendMessage(String message)
		{
			try
			{
				dout.writeUTF(message);
				dout.flush();
			}
			catch(IOException ignored)
			{
				
			}
		}

		private static void broadcastMessage(String message, ClientHandler sender)
		{
			synchronized(clients)
			{
				System.out.println(message);
				for(ClientHandler client : clients)
				{
					if(client != sender)
					{
						client.sendMessage(message);
					}
				}
			}
		}
	}
}

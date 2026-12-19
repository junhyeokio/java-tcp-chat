package chat;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {

	//create map that save id,string
    private static HashMap<String, PrintWriter> clientMap = new HashMap<>();
    
    //manage user info
    private static UserManager userManager = new UserManager();

    public static void main(String[] args) throws Exception {
        System.out.println("The chat server is running...");
     // Reference Base Code : Thread Pool& server socket setup
        ExecutorService pool = Executors.newFixedThreadPool(500); //maximum 500
        
        try (ServerSocket listener = new ServerSocket(9999)) {
            while (true) {
                pool.execute(new Handler(listener.accept()));
            }
        }
    }
    //A thread class that communicates 1:1 
    private static class Handler implements Runnable {
        private String name;
        private Socket socket;
        private Scanner in;
        private PrintWriter out;

        public Handler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {//Input/output from socket
                in = new Scanner(socket.getInputStream());
                out = new PrintWriter(socket.getOutputStream(), true);
                //Login and register processing
                while (true) {
                    if (!in.hasNextLine()) {
                        return;
                    }
                    String input = in.nextLine();
                    //Login Request
                    if (input.startsWith("LOGIN ")) {
                        String[] parts = input.split(" ", 3);
                        if (parts.length < 3) continue; 
                        
                        String id = parts[1];
                        String pw = parts[2];
                      //Verifying File Information
                        if (userManager.login(id, pw)) {
                            synchronized (clientMap) {
                                if (!clientMap.containsKey(id)) {
                                    clientMap.put(id, out);
                                    this.name = id;
                                    out.println("LOGIN_SUCCESS " + id);
                                    System.out.println(name + " has logged in.");
                                    break;
                                } else {
                                    out.println("LOGIN_FAILED");
                                }
                            }
                        } else {
                            out.println("LOGIN_FAILED");
                        }
                    } 
                    //register request
                    else if (input.startsWith("REGISTER ")) {
                        String[] parts = input.split(" ", 5);
                        if (parts.length < 5) {
                             out.println("REG_FAIL");
                             continue;
                        }
                        if (userManager.register(parts[1], parts[2], parts[3], parts[4])) {
                            out.println("REG_SUCCESS");
                            System.out.println("New user registered: " + parts[1]);
                        } else {
                            out.println("REG_FAIL");
                        }
                    } 
                    //check id request 
                    else if (input.startsWith("CHECK_ID ")) {
                        String checkId = input.substring(9).trim();
                        if (userManager.exists(checkId)) {
                            out.println("CHECK_ID_FAIL");
                        } else {
                            out.println("CHECK_ID_SUCCESS");
                        }
                    }
                }
                //chat part code
                out.println("NAMEACCEPTED " + name);
                //Display join messages
                synchronized (clientMap) {
                    for (PrintWriter writer : clientMap.values()) {
                        writer.println("MESSAGE " + name + " has joined");
                    }
                }
                //Receiving and processing messages
                while (true) {
                    String input = in.nextLine();
                    if (input.toLowerCase().startsWith("/quit")) {
                        return;
                    }
                    //whisper request
                    if (input.startsWith("WHISPER ")) {
                        String[] parts = input.split(" ", 3);
                        if (parts.length == 3) {
                            String targetId = parts[1];
                            String msg = parts[2];
                            //Send only to the person i want
                            synchronized (clientMap) {
                                PrintWriter targetOut = clientMap.get(targetId);
                                if (targetOut != null) {
                                    targetOut.println("MESSAGE [Whisper from " + name + "]: " + msg);
                                    out.println("MESSAGE [Whisper to " + targetId + "]: " + msg);
                                } else {
                                    out.println("MESSAGE System: User " + targetId + " not found.");
                                }
                            }
                        }
                    } else { //not whisper, send everyone
                        synchronized (clientMap) {
                            for (PrintWriter writer : clientMap.values()) {
                                writer.println("MESSAGE " + name + ": " + input);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {//exit
                if (name != null) {
                    System.out.println(name + " is leaving");
                    synchronized (clientMap) {
                        clientMap.remove(name);
                        for (PrintWriter writer : clientMap.values()) {
                            writer.println("MESSAGE " + name + " has left");
                        }
                    }
                }
                try { socket.close(); } catch (IOException e) {}
            }
        }
    }
}
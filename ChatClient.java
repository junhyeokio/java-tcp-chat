package chat;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import javax.swing.*;

public class ChatClient {

    String serverAddress;
    int serverPort;
    Scanner in;
    PrintWriter out;
    //chat GUI
    JFrame frame = new JFrame("Chatter");
    JTextField textField = new JTextField(40);
    JTextArea messageArea = new JTextArea(16, 50);
    
    //whisper GUI
    JTextField targetField = new JTextField(10);
    JCheckBox whisperCheck = new JCheckBox("Whisper");
    //Login GUI
    JFrame loginFrame;
    JTextField idField;
    JPasswordField pwField;
    JButton loginBtn, regBtn;
    //register GUI
    JFrame regFrame;
    JTextField regId, regName, regEmail;
    JPasswordField regPw;
    JButton checkIdBtn, submitBtn;
    //Receive and initialize the server IP and port.
    public ChatClient(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;

     // Maintaining GUI settings for Base Code
        textField.setEditable(false);
        messageArea.setEditable(false);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel whisperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        whisperPanel.add(new JLabel("To:"));
        whisperPanel.add(targetField);
        whisperPanel.add(whisperCheck);
        
        bottomPanel.add(whisperPanel, BorderLayout.WEST);
        bottomPanel.add(textField, BorderLayout.CENTER);
        
        frame.getContentPane().add(bottomPanel, BorderLayout.SOUTH);
        frame.getContentPane().add(new JScrollPane(messageArea), BorderLayout.CENTER);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //Action when you enter a message and press Enter
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String msg = textField.getText();
                if (whisperCheck.isSelected() && !targetField.getText().equals("")) {
                    out.println("WHISPER " + targetField.getText() + " " + msg);
                } else {
                    out.println(msg);
                }
                textField.setText("");
            }
        });

        // Login GUI .use Null to make same like pdf
        loginFrame = new JFrame("Login");
        loginFrame.setSize(400, 250);
        loginFrame.setLayout(null);
        loginFrame.setResizable(false);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel l1 = new JLabel("Username:"); l1.setBounds(40, 40, 80, 25); loginFrame.add(l1);
        idField = new JTextField(20); idField.setBounds(130, 40, 200, 25); loginFrame.add(idField);
        
        JLabel l2 = new JLabel("Password:"); l2.setBounds(40, 80, 80, 25); loginFrame.add(l2);
        pwField = new JPasswordField(20); pwField.setBounds(130, 80, 200, 25); loginFrame.add(pwField);

        loginBtn = new JButton("Login"); loginBtn.setBounds(250, 120, 80, 30); loginFrame.add(loginBtn);
        JLabel l3 = new JLabel("Forgot your password?"); l3.setBounds(20, 170, 150, 25); loginFrame.add(l3);
        regBtn = new JButton("Click here to register"); regBtn.setBounds(190, 170, 180, 25); loginFrame.add(regBtn);
        JLabel ver = new JLabel("4.0.12"); ver.setBounds(340, 5, 50, 20); loginFrame.add(ver);
        //click login button
        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String id = idField.getText();
                String pw = new String(pwField.getPassword());
                if (out != null) out.println("LOGIN " + id + " " + pw);
            }
        });
        //click register button
        regBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { showRegisterWindow(); }
        });
    }
    //show register GUI
    public void showRegisterWindow() {
        if (regFrame != null && regFrame.isVisible()) return;

        regFrame = new JFrame("Register");
        regFrame.setLayout(new GridLayout(6, 2, 5, 5)); 
        
        regId = new JTextField(); regPw = new JPasswordField();
        regName = new JTextField(); regEmail = new JTextField();
        checkIdBtn = new JButton("Check ID"); submitBtn = new JButton("Submit Register");

        regFrame.add(new JLabel(" User ID:")); regFrame.add(regId);
        regFrame.add(new JLabel("")); regFrame.add(checkIdBtn);
        regFrame.add(new JLabel(" Password:")); regFrame.add(regPw);
        regFrame.add(new JLabel(" Name:")); regFrame.add(regName);
        regFrame.add(new JLabel(" Email:")); regFrame.add(regEmail);
        regFrame.add(new JLabel("")); regFrame.add(submitBtn);

        regFrame.pack();
        regFrame.setLocationRelativeTo(loginFrame);
        regFrame.setVisible(true);
        //check id button
        checkIdBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (out != null && !regId.getText().equals("")) {
                    out.println("CHECK_ID " + regId.getText());
                }
            }
        });
        //submit register button
        submitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String id = regId.getText(); String pw = new String(regPw.getPassword());
                String name = regName.getText(); String email = regEmail.getText();
                if (id.equals("") || pw.equals("")) { JOptionPane.showMessageDialog(regFrame, "ID/PW required."); return; }
                if (out != null) out.println("REGISTER " + id + " " + pw + " " + name + " " + email);
            }
        });
    }
    // main code communicate with server
    private void run() {
        try {
            // reference Base Code
            Socket socket = new Socket(serverAddress, serverPort);
            in = new Scanner(socket.getInputStream());
            out = new PrintWriter(socket.getOutputStream(), true);

            loginFrame.setVisible(true);

            while (in.hasNextLine()) {
                String line = in.nextLine();
                //if login success code (open chat)
                if (line.startsWith("LOGIN_SUCCESS")) {
                    loginFrame.setVisible(false);
                    if (regFrame != null) regFrame.dispose();
                    
                    String myId = line.split(" ")[1];
                    frame.setTitle("Chatter - " + myId);
                    textField.setEditable(true);
                    frame.setVisible(true);
                } 
                else if (line.startsWith("LOGIN_FAILED")) JOptionPane.showMessageDialog(loginFrame, "Login Failed.");
                else if (line.startsWith("CHECK_ID_SUCCESS")) JOptionPane.showMessageDialog(regFrame, "ID Available.");
                else if (line.startsWith("CHECK_ID_FAIL")) JOptionPane.showMessageDialog(regFrame, "ID Taken.");
                else if (line.startsWith("REG_SUCCESS")) { 
                    JOptionPane.showMessageDialog(regFrame, "Register Success! Please Login."); 
                    regFrame.dispose(); regFrame = null; 
                }
                else if (line.startsWith("MESSAGE")) {
                    messageArea.append(line.substring(8) + "\n");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Server Connection Failed");
        }
    }

    public static void main(String[] args) {
        String serverIP = "localhost"; //base ip
        int serverPort = 9999; //base port
        String configFileName = "server_info.dat"; //file name
        //Read IP and port number from file (reuse HW1 code)
        try (BufferedReader br = new BufferedReader(new FileReader(configFileName))) {
            serverIP = br.readLine();  //ip
            String portStr = br.readLine();//port
            if (portStr != null) {
                serverPort = Integer.parseInt(portStr);
            }
            System.out.println("Read file from " + configFileName);
            System.out.println(" -> " + serverIP + ":" + serverPort);
        } catch (FileNotFoundException e) { 
            System.out.println("Can't find " + configFileName);
            System.out.println("Connect to default " + serverIP + ":" + serverPort);
        } catch (IOException | NumberFormatException e) { 
            System.out.println("incorrect format");
            System.out.println("Connect to default " + serverIP + ":" + serverPort);
        }
        //run client with readfile
        ChatClient client = new ChatClient(serverIP, serverPort);
        client.run();
    }
}
package ui;

import backend.User;
import backend.UserManager;
import backend.GameMode;
import backend.networks.NetworkClient;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.InetAddress;

public class CreateMatchUI extends JFrame {
    private NetworkClient client;
    private final UserManager userManager;
    private final User currentUser;

    public CreateMatchUI(UserManager userManager, User currentUser) {
        this.userManager = userManager;
        this.currentUser = currentUser;

        String matchName = JOptionPane.showInputDialog(null, "Enter Match Name:");
        if (matchName == null || matchName.trim().isEmpty()) {
            new ModeSelectionUI(userManager, currentUser);
            return;
        }

        try {
            client = new NetworkClient(this::handleMessage);
            client.send("CREATE:" + currentUser.getUsername() + ":" + matchName);

            // Show waiting dialog
            setTitle("Creating Match...");
            setSize(400, 200);
            setLocationRelativeTo(null);
            JPanel p = new JPanel(new BorderLayout());
            p.add(new JLabel("Connecting and creating match...", SwingConstants.CENTER), BorderLayout.CENTER);
            add(p);
            setVisible(true);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not connect to server: " + e.getMessage());
            new ModeSelectionUI(userManager, currentUser);
        }
    }

    private void handleMessage(String msg) {
        String[] parts = msg.split(":");
        if (parts[0].equals("CREATED")) {
            String code = parts[1];
            SwingUtilities.invokeLater(() -> {
                dispose();
                showWaitingDialog(code);
            });
        } else if (parts[0].equals("PLAYER_JOINED")) {
            String joinerName = parts[1];
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, joinerName + " joined! Starting game...");
                dispose();
                new GameUI(userManager, currentUser, GameMode.ONLINE_PVP, null, client, true, joinerName);
            });
        }
    }

    private void showWaitingDialog(String code) {
        JFrame waitingFrame = new JFrame("Match Created");
        waitingFrame.setSize(400, 250);
        waitingFrame.setLocationRelativeTo(null);
        waitingFrame.setResizable(false);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel l1 = new JLabel("Match Code: " + code);
        l1.setFont(new Font("SansSerif", Font.BOLD, 20));
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel l2 = new JLabel("Share this code with your friend.");
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);

        String localIP = "Your-IP";
        try {
            localIP = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
        }

        JTextField linkTxt = new JTextField(localIP + ":5000#" + code);
        linkTxt.setEditable(false);
        linkTxt.setMaximumSize(new Dimension(350, 30));
        linkTxt.setAlignmentX(Component.CENTER_ALIGNMENT);
        linkTxt.setBackground(new Color(240, 240, 240));

        JLabel l3 = new JLabel("Smart Link (Copy this to your friend):");
        l3.setFont(new Font("SansSerif", Font.BOLD, 12));
        l3.setAlignmentX(Component.CENTER_ALIGNMENT);
        l3.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        JLabel tip = new JLabel("<html><center><i>Note: If playing over internet, replace <b>" + localIP
                + "</b><br>with your Public IP or Ngrok address.</i></center></html>");
        tip.setFont(new Font("SansSerif", Font.PLAIN, 10));
        tip.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel l4 = new JLabel("Waiting for opponent to join...");
        l4.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        l4.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(l1);
        p.add(l2);
        p.add(Box.createVerticalStrut(15));
        p.add(l3);
        p.add(linkTxt);
        p.add(Box.createVerticalGlue());
        p.add(l4);

        waitingFrame.add(p);
        waitingFrame.setVisible(true);
    }
}

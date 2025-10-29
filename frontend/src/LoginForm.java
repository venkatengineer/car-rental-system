import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import org.json.JSONObject;

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    private static final String LOGIN_URL = "http://127.0.0.1:5000/login";

    public LoginForm() {
        setTitle("Car Rental - Login");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(3,2));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        loginButton = new JButton("Login");
        panel.add(loginButton);

        statusLabel = new JLabel("");
        panel.add(statusLabel);

        add(panel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> {
            try {
                JSONObject data = new JSONObject();
                data.put("username", usernameField.getText());
                data.put("password", new String(passwordField.getPassword()));

                String response = HttpClient.sendPost(LOGIN_URL, data.toString());
                JSONObject jsonResponse = new JSONObject(response);

                if (jsonResponse.has("user_id")) {
    int userId = jsonResponse.getInt("user_id");
    boolean isAdmin = jsonResponse.optBoolean("is_admin", false);
    dispose();
    if (isAdmin) {
        AdminDashboard adminDash = new AdminDashboard(userId);
        adminDash.setVisible(true);
    } else {
        CarListForm carList = new CarListForm(userId);
        carList.setVisible(true);
    }
} else {
    statusLabel.setText(jsonResponse.getString("message"));
}

            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });
    }
}

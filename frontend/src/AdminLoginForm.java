import javax.swing.*;
import java.awt.*;
import org.json.JSONObject;

public class AdminLoginForm extends JFrame {
    private JTextField username;
    private JPasswordField password;
    private JButton loginBtn;
    private JLabel infoLabel;

    private static final String ADMIN_LOGIN_URL = "http://127.0.0.1:5000/admin/login";

    public AdminLoginForm() {
        setTitle("Admin Login");
        setSize(300, 180);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2));

        add(new JLabel("Username:"));
        username = new JTextField();
        add(username);

        add(new JLabel("Password:"));
        password = new JPasswordField();
        add(password);

        loginBtn = new JButton("Login");
        add(loginBtn);

        infoLabel = new JLabel("");
        add(infoLabel);

        loginBtn.addActionListener(e -> {
            try {
                JSONObject data = new JSONObject();
                data.put("username", username.getText());
                data.put("password", new String(password.getPassword()));

                String response = HttpClient.sendPost(ADMIN_LOGIN_URL, data.toString());
                JSONObject json = new JSONObject(response);

                if (json.has("user_id")) {
                    int adminId = json.getInt("user_id");
                    dispose();
                    AdminDashboard dashboard = new AdminDashboard(adminId);
                    dashboard.setVisible(true);
                } else {
                    infoLabel.setText(json.getString("message"));
                }
            } catch (Exception ex) {
                infoLabel.setText("Error: " + ex.getMessage());
            }
        });
    }
}

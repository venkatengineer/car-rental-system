import javax.swing.*;
import java.awt.*;
import org.json.*;

public class AdminDashboard extends JFrame {
    private int adminId;

    private JTextArea carsStatusArea;
    private JTextArea overdueAlertsArea;

    private JTextField newUserField;
    private JPasswordField newUserPassField;
    private JCheckBox adminCheckBox;
    private JButton addUserButton;
    private JLabel addUserStatusLabel;

    private JTextField newCarModelField;
    private JTextField newCarRateField;
    private JButton addCarButton;
    private JLabel addCarStatusLabel;

    private static final String GET_CARS_URL = "http://127.0.0.1:5000/admin/cars";
    private static final String GET_OVERDUE_URL = "http://127.0.0.1:5000/admin/overdue";
    private static final String ADD_USER_URL = "http://127.0.0.1:5000/admin/users";
    private static final String ADD_CAR_URL = "http://127.0.0.1:5000/admin/cars";

    public AdminDashboard(int adminId) {
        this.adminId = adminId;
        setTitle("Admin Dashboard");
        setSize(700, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top panel: Cars status and Overdue alerts side by side
        JPanel topPanel = new JPanel(new GridLayout(1, 2));

        carsStatusArea = new JTextArea();
        carsStatusArea.setEditable(false);
        carsStatusArea.setBorder(BorderFactory.createTitledBorder("Cars Status"));

        overdueAlertsArea = new JTextArea();
        overdueAlertsArea.setEditable(false);
        overdueAlertsArea.setBorder(BorderFactory.createTitledBorder("Overdue Alerts"));

        topPanel.add(new JScrollPane(carsStatusArea));
        topPanel.add(new JScrollPane(overdueAlertsArea));
        add(topPanel, BorderLayout.CENTER);

        // Bottom panel: Form to add user and add car
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Add User Section ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        bottomPanel.add(new JLabel("New Username:"), gbc);
        newUserField = new JTextField(15);
        gbc.gridx = 1;
        bottomPanel.add(newUserField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        bottomPanel.add(new JLabel("Password:"), gbc);
        newUserPassField = new JPasswordField(15);
        gbc.gridx = 1;
        bottomPanel.add(newUserPassField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        bottomPanel.add(new JLabel("Admin?"), gbc);
        adminCheckBox = new JCheckBox();
        gbc.gridx = 1;
        bottomPanel.add(adminCheckBox, gbc);

        addUserButton = new JButton("Add User");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        bottomPanel.add(addUserButton, gbc);

        addUserStatusLabel = new JLabel(" ");
        gbc.gridy = 4;
        bottomPanel.add(addUserStatusLabel, gbc);

        // --- Separator ---
        JSeparator separator = new JSeparator();
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        bottomPanel.add(separator, gbc);

        // --- Add Car Section ---
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 6;
        bottomPanel.add(new JLabel("New Car Model:"), gbc);
        newCarModelField = new JTextField(15);
        gbc.gridx = 1;
        bottomPanel.add(newCarModelField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        bottomPanel.add(new JLabel("Rate per Day:"), gbc);
        newCarRateField = new JTextField(15);
        gbc.gridx = 1;
        bottomPanel.add(newCarRateField, gbc);

        addCarButton = new JButton("Add Car");
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        bottomPanel.add(addCarButton, gbc);

        addCarStatusLabel = new JLabel(" ");
        gbc.gridy = 9;
        bottomPanel.add(addCarStatusLabel, gbc);

        add(bottomPanel, BorderLayout.SOUTH);

        // Add Listeners

        addUserButton.addActionListener(e -> {
            try {
                String username = newUserField.getText().trim();
                String password = new String(newUserPassField.getPassword()).trim();
                boolean isAdmin = adminCheckBox.isSelected();

                if(username.isEmpty() || password.isEmpty()){
                    addUserStatusLabel.setText("Username and password cannot be empty.");
                    return;
                }

                JSONObject data = new JSONObject();
                data.put("username", username);
                data.put("password", password);
                data.put("is_admin", isAdmin);

                String response = HttpClient.sendPost(ADD_USER_URL, data.toString());
                JSONObject json = new JSONObject(response);
                addUserStatusLabel.setText(json.getString("message"));

                if (json.getString("message").toLowerCase().contains("success")) {
                    newUserField.setText("");
                    newUserPassField.setText("");
                    adminCheckBox.setSelected(false);
                }
            } catch (Exception ex) {
                addUserStatusLabel.setText("Error: " + ex.getMessage());
            }
        });

        addCarButton.addActionListener(e -> {
            try {
                String model = newCarModelField.getText().trim();
                String rateStr = newCarRateField.getText().trim();

                if(model.isEmpty() || rateStr.isEmpty()) {
                    addCarStatusLabel.setText("Model and rate cannot be empty.");
                    return;
                }

                double rate;
                try {
                    rate = Double.parseDouble(rateStr);
                } catch (NumberFormatException nfe) {
                    addCarStatusLabel.setText("Rate must be a valid number.");
                    return;
                }

                JSONObject data = new JSONObject();
                data.put("model", model);
                data.put("rate_per_day", rate);

                String response = HttpClient.sendPost(ADD_CAR_URL, data.toString());
                JSONObject json = new JSONObject(response);
                addCarStatusLabel.setText(json.getString("message"));

                if (json.getString("message").toLowerCase().contains("success")) {
                    newCarModelField.setText("");
                    newCarRateField.setText("");
                    refreshData();
                }
            } catch (Exception ex) {
                addCarStatusLabel.setText("Error: " + ex.getMessage());
            }
        });

        refreshData();
    }

    private void refreshData() {
        try {
            String carsResp = HttpClient.sendGet(GET_CARS_URL);
            JSONArray cars = new JSONArray(carsResp);
            StringBuilder carsText = new StringBuilder();
            carsText.append("Cars Status:\n\n");
            for (int i = 0; i < cars.length(); i++) {
                JSONObject car = cars.getJSONObject(i);
                carsText.append(String.format("ID: %d, Model: %s, Available: %s, Rented: %s",
                        car.getInt("car_id"),
                        car.getString("model"),
                        car.getBoolean("available"),
                        car.getBoolean("rented")));
                if (car.getBoolean("rented") && !car.isNull("bill_amount")) {
                    carsText.append(String.format(", Bill: $%.2f", car.getDouble("bill_amount")));
                }
                carsText.append("\n");
            }
            carsStatusArea.setText(carsText.toString());

            String overdueResp = HttpClient.sendGet(GET_OVERDUE_URL);
            JSONArray overdue = new JSONArray(overdueResp);
            StringBuilder overdueText = new StringBuilder();
            overdueText.append("Overdue Alerts:\n\n");
            for (int i = 0; i < overdue.length(); i++) {
                JSONObject alert = overdue.getJSONObject(i);
                overdueText.append(String.format("Rental ID: %d, Car: %s, Days Overdue: %d, Price Hike: %.2f\n",
                        alert.getInt("rental_id"),
                        alert.getString("car_model"),
                        alert.getInt("days_overdue"),
                        alert.getDouble("price_hike")));
            }
            if (overdue.length() == 0) {
                overdueText.append("No overdue rentals.\n");
            }
            overdueAlertsArea.setText(overdueText.toString());

        } catch (Exception ex) {
            carsStatusArea.setText("Error loading cars: " + ex.getMessage());
            overdueAlertsArea.setText("Error loading overdue alerts: " + ex.getMessage());
        }
    }
}

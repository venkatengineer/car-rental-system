import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import org.json.*;
import java.util.ArrayList;

public class CarListForm extends JFrame {
    private JTable carTable;
    private JButton bookButton;
    private int userId;

    private static final String CARS_URL = "http://127.0.0.1:5000/cars";

    public CarListForm(int userId) {
        this.userId = userId;
        setTitle("Available Cars");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columnNames = {"ID", "Model", "Rate Per Day"};
        Object[][] data = fetchCarData();

        carTable = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(carTable);
        add(scrollPane, BorderLayout.CENTER);

        bookButton = new JButton("Book Selected Car");
        add(bookButton, BorderLayout.SOUTH);

        bookButton.addActionListener(e -> {
            int selectedRow = carTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a car to book.");
                return;
            }
            int carId = (Integer) carTable.getValueAt(selectedRow, 0);
            BookingForm bookingForm = new BookingForm(userId, carId);
            bookingForm.setVisible(true);
        });
    }

    private Object[][] fetchCarData() {
        try {
            String response = HttpClient.sendGet(CARS_URL);
            JSONArray cars = new JSONArray(response);
            int n = cars.length();
            Object[][] tableData = new Object[n][3];
            for (int i = 0; i < n; i++) {
                JSONObject car = cars.getJSONObject(i);
                tableData[i][0] = car.getInt("id");
                tableData[i][1] = car.getString("model");
                tableData[i][2] = car.getDouble("rate_per_day");
            }
            return tableData;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load cars: " + e.getMessage());
            return new Object[0][0];
        }
    }
}

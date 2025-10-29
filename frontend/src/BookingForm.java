import javax.swing.*;
import java.awt.*;
import org.json.JSONObject;

public class BookingForm extends JFrame {
    private JTextField startDateField;
    private JTextField endDateField;
    private JButton bookButton;
    private JLabel statusLabel;

    private int userId;
    private int carId;

    private static final String BOOK_URL = "http://127.0.0.1:5000/book";

    public BookingForm(int userId, int carId) {
        this.userId = userId;
        this.carId = carId;

        setTitle("Book Car");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2));

        add(new JLabel("Start Date (YYYY-MM-DD):"));
        startDateField = new JTextField();
        add(startDateField);

        add(new JLabel("End Date (YYYY-MM-DD):"));
        endDateField = new JTextField();
        add(endDateField);

        bookButton = new JButton("Book");
        add(bookButton);

        statusLabel = new JLabel("");
        add(statusLabel);

        bookButton.addActionListener(e -> {
            try {
                JSONObject data = new JSONObject();
                data.put("user_id", userId);
                data.put("car_id", carId);
                data.put("start_date", startDateField.getText());
                data.put("end_date", endDateField.getText());

                String response = HttpClient.sendPost(BOOK_URL, data.toString());
                JSONObject jsonResponse = new JSONObject(response);

                statusLabel.setText(jsonResponse.getString("message"));
                if ("Booking successful".equalsIgnoreCase(jsonResponse.getString("message"))) {
                    bookButton.setEnabled(false);
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });
    }
}

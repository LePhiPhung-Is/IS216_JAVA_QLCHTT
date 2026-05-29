package src.view;

import javax.swing.*;
import java.awt.*;

public class ChatBoxHuongDan extends JDialog {
    private JTextArea chatArea;
    private JTextField txtMessage;
    private JButton btnSend;

    public ChatBoxHuongDan(JFrame parent) {
        super(parent, "Trợ lý hướng dẫn sử dụng", false);

        setSize(450, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        txtMessage = new JTextField();
        btnSend = new JButton("Gửi");

        bottomPanel.add(txtMessage, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(bottomPanel, BorderLayout.SOUTH);

        chatArea.append("Bot: Xin chào! Tôi có thể hướng dẫn bạn sử dụng app Beauty Shop.\n");
        chatArea.append("Bot: Bạn có thể hỏi: mua hàng, giỏ hàng, thanh toán, đổi mật khẩu, xem đơn hàng.\n\n");

        btnSend.addActionListener(e -> sendMessage());
        txtMessage.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {
        String msg = txtMessage.getText().trim();

        if (msg.isEmpty()) {
            return;
        }

        chatArea.append("Bạn: " + msg + "\n");
        chatArea.append("Bot: " + traLoi(msg) + "\n\n");

        txtMessage.setText("");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private String traLoi(String msg) {
        String text = msg.toLowerCase();

        if (text.contains("mua") || text.contains("đặt hàng") || text.contains("dat hang")) {
            return "Để mua hàng, bạn vào trang sản phẩm, chọn sản phẩm muốn mua, chọn số lượng rồi bấm thêm vào giỏ hàng. Sau đó vào giỏ hàng để tiến hành đặt hàng.";
        }

        if (text.contains("giỏ") || text.contains("gio")) {
            return "Giỏ hàng là nơi lưu các sản phẩm bạn đã chọn. Bạn có thể xem lại sản phẩm, thay đổi số lượng hoặc xóa sản phẩm trước khi thanh toán.";
        }

        if (text.contains("thanh toán") || text.contains("thanh toan") || text.contains("chuyển khoản") || text.contains("chuyen khoan")) {
            return "Khi thanh toán, bạn kiểm tra lại thông tin đơn hàng, chọn phương thức thanh toán rồi xác nhận. Nếu chuyển khoản, hãy chuyển đúng số tiền và ghi đúng nội dung đơn hàng.";
        }

        if (text.contains("đổi mật khẩu") || text.contains("doi mat khau") || text.contains("mật khẩu") || text.contains("mat khau")) {
            return "Để đổi mật khẩu, bạn vào mục tài khoản cá nhân, chọn đổi mật khẩu, nhập mật khẩu cũ và mật khẩu mới rồi bấm xác nhận.";
        }

        if (text.contains("đơn hàng") || text.contains("don hang") || text.contains("lịch sử") || text.contains("lich su")) {
            return "Bạn có thể vào mục đơn hàng hoặc lịch sử mua hàng để xem trạng thái đơn hàng, tổng tiền và thông tin sản phẩm đã mua.";
        }

        if (text.contains("liên hệ") || text.contains("lien he") || text.contains("hỗ trợ") || text.contains("ho tro")) {
            return "Nếu cần hỗ trợ thêm, bạn có thể liên hệ nhân viên cửa hàng hoặc gửi phản hồi trong hệ thống.";
        }

        return "Xin lỗi, tôi chưa hiểu câu hỏi này. Bạn có thể hỏi về: mua hàng, giỏ hàng, thanh toán, đổi mật khẩu hoặc xem đơn hàng.";
    }
}
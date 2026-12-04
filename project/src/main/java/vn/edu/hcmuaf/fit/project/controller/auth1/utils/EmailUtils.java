package vn.edu.hcmuaf.fit.project.controller.auth1.utils;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailUtils {

    private static final String EMAIL = "22130177@st.hcmuaf.edu.vn";
    private static final String APP_PASSWORD = "pmfz fery bebt iqta";

    public static boolean sendEmail(String toEmail, String fullName, String newPassword) {
        // Cấu hình SMTP Gmail
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        // tạo session xác thực Gmail
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL, APP_PASSWORD);
            }
        });

        try {
            // tạo nội dung email
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Mật khẩu tài khoản");

            String content = "Xin chào " + fullName + ",\n\n"
                    +"Bạn đã yêu cầu khôi phục mật khẩu. \n"
                    + "Mật khẩu mới của bạn là: " + newPassword + "\n\n"
                    + "Vui lòng đăng nhập lại \n\n"
                    + "Trân trọng!";

            message.setText(content);

            // gửi email
            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean sendResetLink(String toEmail, String name, String link){
        String subject = "Đặt lại mật khẩu";
        String content = "Xin chào " + name + ",\n\n"
                + "Nhấn vào link sau để đặt lại mật khẩu:\n"
                + link + "\n\n"
                + "Link sẽ hết hạn sau 15 phút.";

        return sendEmail(toEmail, subject, content);
    }
    //tạo mật khẩu ngẫu nhiên gồm 8 ký tự
    public static String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$&";
        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // gửi Email chào mừng cho khách hàng
    public static boolean sendWelcomeEmail(String toEmail, String fullName, String rawPassword) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL, APP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL, "Hệ Thống Quản Trị"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Thông báo: Khởi tạo tài khoản thành viên thành công");

            // Thiết kế nội dung Email bằng thẻ HTML và Inline CSS cho đẹp mắt
            String htmlContent = "<div style='font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e1e1e1; border-radius: 8px;'>"
                    + "<h3 style='color: #2563eb;'>Xin chào " + fullName + ",</h3>"
                    + "<p>Tài khoản khách hàng của bạn đã được quản trị viên khởi tạo thành công.</p>"
                    + "<p>Dưới đây là thông tin đăng nhập cá nhân của bạn:</p>"
                    + "<div style='background-color: #f9fafb; padding: 15px; border-radius: 6px; border-left: 4px solid #2563eb; margin: 15px 0;'>"
                    + "<strong>Tài khoản (Email):</strong> <span style='color: #111827;'>" + toEmail + "</span><br>"
                    + "<strong>Mật khẩu tạm thời:</strong> <span style='color: #dc2626; font-weight: bold; font-size: 15px;'>" + rawPassword + "</span>"
                    + "</div>"
                    + "<p style='color: #6b7280; font-size: 13px;'><em>* Vì lý do an toàn bảo mật, bạn vui lòng tiến hành đăng nhập website và đổi lại mật khẩu mới ngay trong lần truy cập đầu tiên.</em></p>"
                    + "<hr style='border: none; border-top: 1px solid #eee; margin: 20px 0;'>"
                    + "<p style='margin: 0; font-size: 13px; color: #9ca3af;'>Thư này được gửi tự động từ hệ thống quản trị, vui lòng không phản hồi.</p>"
                    + "</div>";

            message.setContent(htmlContent, "text/html; charset=UTF-8");

            Transport.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

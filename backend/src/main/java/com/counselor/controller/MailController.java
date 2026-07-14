package com.counselor.controller;

import com.counselor.dto.Result;
import com.counselor.util.InputSanitizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.mail.Address;
import javax.mail.BodyPart;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/mail")
public class MailController {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @Value("${mail.enabled:false}")
    private boolean enabled;
    @Value("${mail.username:}")
    private String username;
    @Value("${mail.auth-code:}")
    private String authCode;
    @Value("${mail.smtp-host:smtp.qq.com}")
    private String smtpHost;
    @Value("${mail.smtp-port:465}")
    private int smtpPort;
    @Value("${mail.imap-host:imap.qq.com}")
    private String imapHost;
    @Value("${mail.imap-port:993}")
    private int imapPort;

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Map<String, Object> data = baseStatus();
        data.put("ready", configured());
        data.put("message", configured()
                ? "QQ 邮箱已配置，可进行真实收件和发件。"
                : "QQ 邮箱未配置。请使用 QQ 邮箱授权码启动后端后再使用真实收发件。");
        return Result.ok(data);
    }

    @GetMapping("/test")
    public Result<Map<String, Object>> testConnection() {
        requireConfigured();
        Store store = null;
        try {
            store = createStore();
            Map<String, Object> data = baseStatus();
            data.put("ready", true);
            data.put("imapConnected", store.isConnected());
            data.put("message", "QQ 邮箱 IMAP 连接成功。");
            return Result.ok(data);
        } catch (Exception ex) {
            throw new IllegalArgumentException("QQ 邮箱连接失败，请确认已开启 IMAP/SMTP 服务并使用授权码：" + cleanError(ex));
        } finally {
            closeQuietly(store);
        }
    }

    @GetMapping("/inbox")
    public Result<List<MailItem>> inbox(@RequestParam(defaultValue = "8") int limit) {
        requireConfigured();
        List<MailItem> items = new ArrayList<>();
        Store store = null;
        Folder inbox = null;
        try {
            store = createStore();
            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);
            int total = inbox.getMessageCount();
            if (total == 0) {
                return Result.ok(items);
            }
            int safeLimit = Math.max(1, Math.min(limit, 20));
            int start = Math.max(1, total - safeLimit + 1);
            Message[] messages = inbox.getMessages(start, total);
            for (int i = messages.length - 1; i >= 0; i--) {
                Message msg = messages[i];
                items.add(new MailItem(
                        msg.getMessageNumber(),
                        InputSanitizer.limit(msg.getSubject(), 120),
                        addressText(msg.getFrom()),
                        msg.getSentDate(),
                        InputSanitizer.limit(extractText(msg), 180)
                ));
            }
            return Result.ok(items);
        } catch (Exception ex) {
            throw new IllegalArgumentException("QQ 邮箱收件失败，请检查授权码和 IMAP 服务：" + cleanError(ex));
        } finally {
            closeQuietly(inbox);
            closeQuietly(store);
        }
    }

    @PostMapping("/send")
    public Result<Map<String, Object>> send(@RequestBody SendMailRequest request) {
        requireConfigured();
        validateSendRequest(request);
        try {
            Session session = Session.getInstance(smtpProperties(), new javax.mail.Authenticator() {
                @Override
                protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                    return new javax.mail.PasswordAuthentication(username, authCode);
                }
            });
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(InputSanitizer.limit(request.to, 160)));
            message.setSubject(InputSanitizer.limit(request.subject, 120), "UTF-8");
            message.setText(InputSanitizer.limit(request.content, 5000), "UTF-8");
            message.setSentDate(new Date());
            javax.mail.Transport.send(message);

            Map<String, Object> data = new HashMap<>();
            data.put("sent", true);
            data.put("demo", false);
            data.put("provider", "QQ Mail");
            data.put("time", new Date());
            return Result.ok(data);
        } catch (Exception ex) {
            throw new IllegalArgumentException("QQ 邮箱发件失败，请检查收件人、授权码和 SMTP 服务：" + cleanError(ex));
        }
    }

    private Map<String, Object> baseStatus() {
        Map<String, Object> data = new HashMap<>();
        data.put("configured", configured());
        data.put("account", mask(username));
        data.put("provider", "QQ Mail");
        data.put("smtp", smtpHost + ":" + smtpPort);
        data.put("imap", imapHost + ":" + imapPort);
        data.put("hint", "启动参数示例：-MailEnabled -QqMailUsername your@qq.com -QqMailAuthCode 授权码");
        return data;
    }

    private boolean configured() {
        return enabled
                && username != null && !username.trim().isEmpty()
                && authCode != null && !authCode.trim().isEmpty();
    }

    private void requireConfigured() {
        if (!configured()) {
            throw new IllegalArgumentException("QQ 邮箱未配置，无法真实收发件。请先开启 QQ 邮箱 IMAP/SMTP 服务，生成授权码，并用授权码启动后端。");
        }
    }

    private void validateSendRequest(SendMailRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("邮件内容不能为空");
        }
        String to = InputSanitizer.text(request.to);
        String subject = InputSanitizer.text(request.subject);
        String content = InputSanitizer.text(request.content);
        if (to == null || !EMAIL_PATTERN.matcher(to).matches()) {
            throw new IllegalArgumentException("收件人邮箱格式有误");
        }
        if (subject == null || subject.isEmpty()) {
            throw new IllegalArgumentException("邮件主题不能为空");
        }
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("邮件正文不能为空");
        }
    }

    private Store createStore() throws MessagingException {
        Session session = Session.getInstance(imapProperties());
        Store store = session.getStore("imaps");
        store.connect(imapHost, imapPort, username, authCode);
        return store;
    }

    private Properties imapProperties() {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.imaps.ssl.enable", "true");
        props.put("mail.imaps.connectiontimeout", "8000");
        props.put("mail.imaps.timeout", "8000");
        props.put("mail.imaps.writetimeout", "8000");
        return props;
    }

    private Properties smtpProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", String.valueOf(smtpPort));
        props.put("mail.smtp.connectiontimeout", "8000");
        props.put("mail.smtp.timeout", "8000");
        props.put("mail.smtp.writetimeout", "8000");
        return props;
    }

    private String mask(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "未配置";
        }
        int at = value.indexOf('@');
        String head = value.substring(0, Math.min(3, at > 0 ? at : value.length()));
        return head + "***" + (at > 0 ? value.substring(at) : "");
    }

    private String addressText(Address[] addresses) {
        if (addresses == null || addresses.length == 0) {
            return "";
        }
        return InputSanitizer.limit(addresses[0].toString(), 120);
    }

    private String extractText(Message message) {
        try {
            Object content = message.getContent();
            if (content instanceof String) {
                return (String) content;
            }
            if (content instanceof Multipart) {
                Multipart multipart = (Multipart) content;
                for (int i = 0; i < multipart.getCount(); i++) {
                    BodyPart part = multipart.getBodyPart(i);
                    if (part.isMimeType("text/plain")) {
                        return String.valueOf(part.getContent());
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private String cleanError(Exception ex) {
        return InputSanitizer.limit(ex.getMessage(), 260);
    }

    private void closeQuietly(Folder folder) {
        try {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
        } catch (Exception ignored) {
        }
    }

    private void closeQuietly(Store store) {
        try {
            if (store != null && store.isConnected()) {
                store.close();
            }
        } catch (Exception ignored) {
        }
    }

    public static class SendMailRequest {
        public String to;
        public String subject;
        public String content;
    }

    public static class MailItem {
        public long id;
        public String subject;
        public String from;
        public Date sentDate;
        public String preview;

        public MailItem(long id, String subject, String from, Date sentDate, String preview) {
            this.id = id;
            this.subject = subject;
            this.from = from;
            this.sentDate = sentDate;
            this.preview = preview;
        }
    }
}

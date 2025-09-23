package com.example.hrms.service;

import com.example.hrms.config.AppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    private final AppProperties props;

    public MailService(AppProperties props) {
        this.props = props;
    }

    public void send(String to, String subject, String text) {
        String from = props.getMail().getFrom();

        if (mailSender == null) {
            log.warn("""
          No JavaMailSender configured. Logging email instead.
          FROM: {}
          TO:   {}
          SUBJ: {}
          ---- BODY ----
          {}
          ---------------
          """, from, to, subject, text);
            return;
        }

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            mailSender.send(msg);
        } catch (MailException ex) {
            log.error("Failed to send email to {}: {}", to, ex.getMessage(), ex);
            log.warn("""
          Fallback: Logging email content so you can proceed.
          FROM: {}
          TO:   {}
          SUBJ: {}
          ---- BODY ----
          {}
          ---------------
          """, from, to, subject, text);
        }
    }
}

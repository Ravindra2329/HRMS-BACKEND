package com.example.hrms.seed.service;

import com.example.hrms.seed.config.AppProperties;
import com.example.hrms.seed.dto.InviteEmployeeRequest;
import com.example.hrms.seed.dto.InviteEmployeeResponse;
import com.example.hrms.seed.model.*;
import com.example.hrms.seed.repository.ActivationTokenRepository;
import com.example.hrms.seed.repository.EmployeeRepository;
import com.example.hrms.seed.repository.IdSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvitationService {

 private final EmployeeRepository empRepo;
 private final ActivationTokenRepository tokenRepo;
 private final IdSequenceRepository seqRepo;
 private final AppProperties props;
 private final MailOutboxService mailOutbox;

 private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMddyy");

 @Transactional(readOnly = true)
 public String previewNextEmployeeId() {
  return formatEmployeeId(nextSeqValue(false));
 }

 @Transactional
 public InviteEmployeeResponse invite(InviteEmployeeRequest req) {
  Role role = Role.valueOf(req.getRole().toLowerCase(Locale.ROOT));

  String empId = (req.getEmployeeId() != null && !req.getEmployeeId().isBlank())
          ? req.getEmployeeId().trim()
          : formatEmployeeId(nextSeqValue(true));

  if (empRepo.findByEmployeeId(empId).isPresent()) {
   throw new IllegalArgumentException("Employee ID already exists: " + empId);
  }
  if (empRepo.findByEmail(req.getEmail().trim().toLowerCase()).isPresent()) {
   throw new IllegalArgumentException("Email already exists: " + req.getEmail());
  }

  Employee e = new Employee();
  e.setEmployeeId(empId);
  e.setEmail(req.getEmail().trim().toLowerCase());
  e.setName(req.getName().trim());
  e.setRole(role);
  e.setDepartment(req.getDepartment().trim());
  e.setDesignation(req.getDesignation().trim());
  e.setStatus(AccountStatus.PENDING);
  e = empRepo.save(e);

  ActivationToken t = new ActivationToken();
  t.setToken(UUID.randomUUID().toString().replace("-", ""));
  t.setEmployee(e);
  t.setExpiresAt(Instant.now().plusSeconds(props.getActivationTtlHours() * 3600));
  tokenRepo.save(t);

  String link = props.getFrontendBaseUrl() + "/activate?token=" + t.getToken();

  String subject = "Activate your CYE HRMS account";
  String body = "Hi " + e.getName() + ",\n\n"
          + "Your Employee ID is: " + e.getEmployeeId() + "\n"
          + "Please activate your account by clicking the link below:\n"
          + link + "\n\n"
          + "This link expires in " + props.getActivationTtlHours() + " hours.\n\n"
          + "— CYE HRMS";

  // NEW: send & record to outbox with meta
  mailOutbox.sendAndRecord(
          e.getEmail(), subject, body,
          Map.of(
                  "type", "activation",
                  "token", t.getToken(),
                  "employeeId", e.getEmployeeId(),
                  "name", e.getName()
          )
  );

  return InviteEmployeeResponse.builder()
          .employeeId(e.getEmployeeId())
          .activationLink(link)
          .message("Invitation sent to " + e.getEmail())
          .build();
 }

 private String formatEmployeeId(long seq) {
  String datePart = LocalDate.now(ZoneId.of("Asia/Kolkata")).format(DATE_FMT);
  String num = String.format("%03d", seq % 1000);
  return "CT-" + datePart + num;
 }

 private long nextSeqValue(boolean commit) {
  final String NAME = "EMP_SEQ";
  var seq = seqRepo.findById(NAME).orElseGet(() -> {
   var s = new IdSequence();
   s.setName(NAME);
   s.setValue(100L);
   return s;
  });
  long next = seq.getValue() + 1;
  if (commit) {
   seq.setValue(next);
   seqRepo.save(seq);
  }
  return next;
 }
}

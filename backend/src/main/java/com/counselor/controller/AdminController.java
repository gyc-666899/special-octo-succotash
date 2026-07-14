package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.counselor.dto.PageResult;
import com.counselor.dto.Result;
import com.counselor.entity.Announcement;
import com.counselor.entity.BatchRecord;
import com.counselor.entity.CollectionBatch;
import com.counselor.entity.StudyExp;
import com.counselor.entity.UpdateRecord;
import com.counselor.entity.User;
import com.counselor.entity.WorkExp;
import com.counselor.mapper.AnnouncementMapper;
import com.counselor.mapper.BatchRecordMapper;
import com.counselor.mapper.CollectionBatchMapper;
import com.counselor.mapper.StudyExpMapper;
import com.counselor.mapper.UpdateRecordMapper;
import com.counselor.mapper.UserMapper;
import com.counselor.mapper.WorkExpMapper;
import com.counselor.util.InputSanitizer;
import com.counselor.util.LoginUser;
import com.counselor.util.PasswordUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final UserMapper userMapper;
    private final CollectionBatchMapper batchMapper;
    private final BatchRecordMapper recordMapper;
    private final AnnouncementMapper announcementMapper;
    private final WorkExpMapper workExpMapper;
    private final StudyExpMapper studyExpMapper;
    private final UpdateRecordMapper updateRecordMapper;
    private final ObjectMapper objectMapper;

    public AdminController(UserMapper userMapper,
                           CollectionBatchMapper batchMapper,
                           BatchRecordMapper recordMapper,
                           AnnouncementMapper announcementMapper,
                           WorkExpMapper workExpMapper,
                           StudyExpMapper studyExpMapper,
                           UpdateRecordMapper updateRecordMapper,
                           ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.batchMapper = batchMapper;
        this.recordMapper = recordMapper;
        this.announcementMapper = announcementMapper;
        this.workExpMapper = workExpMapper;
        this.studyExpMapper = studyExpMapper;
        this.updateRecordMapper = updateRecordMapper;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        checkAdmin();
        Map<String, Object> data = new HashMap<>();
        data.put("counselors", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "COUNSELOR")));
        data.put("admins", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "ADMIN")));
        data.put("batches", batchMapper.selectCount(null));
        data.put("pending", recordMapper.selectCount(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getStatus, 2)));
        data.put("rejected", recordMapper.selectCount(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getStatus, 4)));
        data.put("passed", recordMapper.selectCount(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getStatus, 3)));
        data.put("changePending", updateRecordMapper.selectCount(new LambdaQueryWrapper<UpdateRecord>().eq(UpdateRecord::getStatus, 1)));
        return Result.ok(data);
    }

    @GetMapping("/users")
    public Result<PageResult<User>> users(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String role) {
        checkAdmin();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(role != null && !role.trim().isEmpty(), User::getRole, role)
                .and(keyword != null && !keyword.trim().isEmpty(), w -> w.like(User::getName, keyword).or().like(User::getJobNo, keyword))
                .orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @PostMapping("/users")
    public Result<User> saveUser(@RequestBody User user) {
        checkAdmin();
        sanitizeUser(user);
        if (user.getRole() != null && !user.getRole().trim().isEmpty()
                && !"ADMIN".equals(user.getRole()) && !"COUNSELOR".equals(user.getRole())) {
            throw new IllegalArgumentException("角色只能是 ADMIN 或 COUNSELOR");
        }
        if (user.getId() == null) {
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                user.setPassword(PasswordUtil.encode("123456"));
            } else if (user.getPassword().length() != 32) {
                user.setPassword(PasswordUtil.encode(user.getPassword()));
            }
            if (user.getRole() == null || user.getRole().trim().isEmpty()) {
                user.setRole("COUNSELOR");
            }
            userMapper.insert(user);
        } else {
            user.setPassword(null);
            userMapper.updateById(user);
        }
        return Result.ok(user);
    }

    @DeleteMapping("/users/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteUser(@PathVariable Long id) {
        checkAdmin();
        if (id == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (id.equals(LoginUser.id())) {
            throw new IllegalArgumentException("不能删除当前登录账号");
        }
        User target = userMapper.selectById(id);
        if (target == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if ("ADMIN".equals(target.getRole())) {
            Long adminCount = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "ADMIN"));
            if (adminCount != null && adminCount <= 1) {
                throw new IllegalArgumentException("至少保留一个管理员账号");
            }
        }
        updateRecordMapper.delete(new LambdaQueryWrapper<UpdateRecord>().eq(UpdateRecord::getUserId, id));
        studyExpMapper.delete(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, id));
        workExpMapper.delete(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, id));
        recordMapper.delete(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getUserId, id));
        userMapper.deleteById(id);
        return Result.ok();
    }

    @GetMapping("/batches")
    public Result<List<CollectionBatch>> batches() {
        checkAdmin();
        return Result.ok(batchMapper.selectList(new LambdaQueryWrapper<CollectionBatch>().orderByDesc(CollectionBatch::getCreateTime)));
    }

    @PostMapping("/batches")
    public Result<CollectionBatch> saveBatch(@RequestBody CollectionBatch batch) {
        checkAdmin();
        batch.setBatchName(InputSanitizer.limit(batch.getBatchName(), 100));
        if (batch.getId() == null) {
            batchMapper.insert(batch);
        } else {
            batchMapper.updateById(batch);
        }
        return Result.ok(batch);
    }

    @DeleteMapping("/batches/{id}")
    public Result<Void> deleteBatch(@PathVariable Long id) {
        checkAdmin();
        recordMapper.delete(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getBatchId, id));
        batchMapper.deleteById(id);
        return Result.ok();
    }

    @GetMapping("/records")
    public Result<List<Map<String, Object>>> records(@RequestParam(required = false) Integer status,
                                                     @RequestParam(required = false) Long batchId,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(defaultValue = "200") Integer size) {
        checkAdmin();
        int limit = Math.min(Math.max(size == null ? 200 : size, 1), 500);
        List<BatchRecord> records = recordMapper.selectList(new LambdaQueryWrapper<BatchRecord>()
                .eq(status != null, BatchRecord::getStatus, status)
                .eq(batchId != null, BatchRecord::getBatchId, batchId)
                .orderByDesc(BatchRecord::getSubmitTime)
                .last("limit " + limit));
        Map<Long, User> users = records.isEmpty() ? new HashMap<>() : userMapper.selectBatchIds(records.stream().map(BatchRecord::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, item -> item));
        Map<Long, CollectionBatch> batches = records.isEmpty() ? new HashMap<>() : batchMapper.selectBatchIds(records.stream().map(BatchRecord::getBatchId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(CollectionBatch::getId, item -> item));
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        return Result.ok(records.stream().filter(item -> {
            if (normalizedKeyword.isEmpty()) {
                return true;
            }
            User user = users.get(item.getUserId());
            CollectionBatch batch = batches.get(item.getBatchId());
            return (user != null && ((user.getName() != null && user.getName().contains(normalizedKeyword))
                    || (user.getJobNo() != null && user.getJobNo().contains(normalizedKeyword))))
                    || (batch != null && batch.getBatchName() != null && batch.getBatchName().contains(normalizedKeyword));
        }).map(item -> {
            Map<String, Object> row = new HashMap<>();
            User user = users.get(item.getUserId());
            CollectionBatch batch = batches.get(item.getBatchId());
            row.put("id", item.getId());
            row.put("userId", item.getUserId());
            row.put("batchId", item.getBatchId());
            row.put("status", item.getStatus());
            row.put("rejectReason", item.getRejectReason());
            row.put("submitTime", item.getSubmitTime());
            row.put("userName", user == null ? "" : user.getName());
            row.put("jobNo", user == null ? "" : user.getJobNo());
            row.put("batchName", batch == null ? "" : batch.getBatchName());
            return row;
        }).collect(Collectors.toList()));
    }

    @GetMapping("/changes")
    public Result<List<Map<String, Object>>> changes(@RequestParam(required = false) Integer status,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(defaultValue = "200") Integer size) {
        checkAdmin();
        int limit = Math.min(Math.max(size == null ? 200 : size, 1), 500);
        List<UpdateRecord> changes = updateRecordMapper.selectList(new LambdaQueryWrapper<UpdateRecord>()
                .eq(status != null, UpdateRecord::getStatus, status)
                .orderByDesc(UpdateRecord::getCreateTime)
                .last("limit " + limit));
        Map<Long, User> users = changes.isEmpty() ? new HashMap<>() : userMapper.selectBatchIds(changes.stream().map(UpdateRecord::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, item -> item));
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        return Result.ok(changes.stream().filter(item -> {
            if (normalizedKeyword.isEmpty()) {
                return true;
            }
            User user = users.get(item.getUserId());
            return user != null && ((user.getName() != null && user.getName().contains(normalizedKeyword))
                    || (user.getJobNo() != null && user.getJobNo().contains(normalizedKeyword))
                    || (user.getCollege() != null && user.getCollege().contains(normalizedKeyword)));
        }).map(item -> {
            Map<String, Object> row = new HashMap<>();
            User user = users.get(item.getUserId());
            row.put("id", item.getId());
            row.put("userId", item.getUserId());
            row.put("userName", user == null ? "" : user.getName());
            row.put("jobNo", user == null ? "" : user.getJobNo());
            row.put("college", user == null ? "" : user.getCollege());
            row.put("changeContent", item.getChangeContent());
            row.put("status", item.getStatus());
            row.put("rejectReason", item.getRejectReason());
            row.put("createTime", item.getCreateTime());
            return row;
        }).collect(Collectors.toList()));
    }

    @PostMapping("/changes/{id}/approve")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> approveChange(@PathVariable Long id) {
        checkAdmin();
        UpdateRecord existing = updateRecordMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("变更申请不存在");
        }
        applyUserChange(existing);
        UpdateRecord record = new UpdateRecord();
        record.setId(id);
        record.setStatus(2);
        record.setRejectReason(null);
        updateRecordMapper.updateById(record);
        return Result.ok();
    }

    @PostMapping("/changes/{id}/reject")
    public Result<Void> rejectChange(@PathVariable Long id, @RequestBody Map<String, String> body) {
        checkAdmin();
        UpdateRecord record = new UpdateRecord();
        record.setId(id);
        record.setStatus(3);
        record.setRejectReason(body.getOrDefault("rejectReason", "变更内容不完整，请修改后重新提交。"));
        updateRecordMapper.updateById(record);
        return Result.ok();
    }

    @GetMapping("/analytics")
    public Result<Map<String, Object>> analytics(@RequestParam(required = false) String college,
                                                 @RequestParam(required = false) String politics,
                                                 @RequestParam(required = false) String highestEdu,
                                                 @RequestParam(required = false) String campus) {
        checkAdmin();
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "COUNSELOR")
                .eq(college != null && !college.trim().isEmpty(), User::getCollege, college)
                .eq(politics != null && !politics.trim().isEmpty(), User::getPolitics, politics)
                .eq(highestEdu != null && !highestEdu.trim().isEmpty(), User::getHighestEdu, highestEdu)
                .eq(campus != null && !campus.trim().isEmpty(), User::getCampus, campus));
        Map<String, Object> data = new HashMap<>();
        data.put("total", users.size());
        data.put("byCollege", groupCount(users.stream().map(User::getCollege).collect(Collectors.toList())));
        data.put("byEducation", groupCount(users.stream().map(User::getHighestEdu).collect(Collectors.toList())));
        data.put("byPolitics", groupCount(users.stream().map(User::getPolitics).collect(Collectors.toList())));
        data.put("byCampus", groupCount(users.stream().map(User::getCampus).collect(Collectors.toList())));
        data.put("completeProfile", users.stream().filter(this::isProfileComplete).count());
        return Result.ok(data);
    }

    @GetMapping("/users/{id}/profile")
    public Result<Map<String, Object>> userProfile(@PathVariable Long id) {
        checkAdmin();
        List<BatchRecord> records = recordMapper.selectList(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getUserId, id).orderByDesc(BatchRecord::getSubmitTime));
        Map<Long, CollectionBatch> batches = records.isEmpty() ? new HashMap<>() : batchMapper.selectBatchIds(records.stream().map(BatchRecord::getBatchId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(CollectionBatch::getId, item -> item));
        List<Map<String, Object>> recordRows = records.stream().map(item -> {
            Map<String, Object> row = new HashMap<>();
            CollectionBatch batch = batches.get(item.getBatchId());
            row.put("id", item.getId());
            row.put("batchId", item.getBatchId());
            row.put("batchName", batch == null ? "未知批次" : batch.getBatchName());
            row.put("status", item.getStatus());
            row.put("rejectReason", item.getRejectReason());
            row.put("submitTime", item.getSubmitTime());
            return row;
        }).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("user", userMapper.selectById(id));
        data.put("work", workExpMapper.selectList(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, id).orderByDesc(WorkExp::getStartDate)));
        data.put("study", studyExpMapper.selectList(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, id).orderByDesc(StudyExp::getInDate)));
        data.put("records", recordRows);
        return Result.ok(data);
    }

    @PostMapping("/records/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        checkAdmin();
        BatchRecord record = new BatchRecord();
        record.setId(id);
        record.setStatus(3);
        record.setRejectReason(null);
        recordMapper.updateById(record);
        return Result.ok();
    }

    @PostMapping("/records/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        checkAdmin();
        BatchRecord record = new BatchRecord();
        record.setId(id);
        record.setStatus(4);
        record.setRejectReason(body.getOrDefault("rejectReason", "信息不完整，请修改后重新提交。"));
        recordMapper.updateById(record);
        return Result.ok();
    }

    @GetMapping("/announcements")
    public Result<List<Announcement>> announcements() {
        checkAdmin();
        return Result.ok(announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getPublishTime)));
    }

    @PostMapping("/announcements")
    public Result<Announcement> saveAnnouncement(@RequestBody Announcement announcement) {
        checkAdmin();
        announcement.setTitle(InputSanitizer.limit(announcement.getTitle(), 120));
        announcement.setContent(InputSanitizer.limit(announcement.getContent(), 2000));
        if (announcement.getPublishTime() == null) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        if (announcement.getId() == null) {
            announcementMapper.insert(announcement);
        } else {
            announcementMapper.updateById(announcement);
        }
        return Result.ok(announcement);
    }

    @DeleteMapping("/announcements/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        checkAdmin();
        announcementMapper.deleteById(id);
        return Result.ok();
    }

    private List<Map<String, Object>> groupCount(List<String> values) {
        return values.stream()
                .collect(Collectors.groupingBy(value -> value == null || value.trim().isEmpty() ? "未填写" : value, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("name", entry.getKey());
                    row.put("value", entry.getValue());
                    return row;
                })
                .sorted((left, right) -> Long.compare((Long) right.get("value"), (Long) left.get("value")))
                .collect(Collectors.toList());
    }

    private boolean isProfileComplete(User user) {
        return user.getName() != null && !user.getName().trim().isEmpty()
                && user.getCollege() != null && !user.getCollege().trim().isEmpty()
                && user.getHighestEdu() != null && !user.getHighestEdu().trim().isEmpty()
                && user.getCampus() != null && !user.getCampus().trim().isEmpty()
                && user.getOfficeAddr() != null && !user.getOfficeAddr().trim().isEmpty()
                && user.getCertImg() != null && !user.getCertImg().trim().isEmpty();
    }

    private void applyUserChange(UpdateRecord record) {
        String content = record.getChangeContent();
        if (content == null || content.trim().isEmpty() || !content.trim().startsWith("{")) {
            return;
        }
        try {
            Map<String, Object> payload = objectMapper.readValue(content.replace('＂', '"'), new TypeReference<Map<String, Object>>() {});
            User patch = new User();
            patch.setId(record.getUserId());
            setString(payload, "name", patch::setName, 20);
            setString(payload, "college", patch::setCollege, 50);
            setString(payload, "gender", patch::setGender, 6);
            setString(payload, "politics", patch::setPolitics, 30);
            setString(payload, "highestEdu", patch::setHighestEdu, 50);
            setString(payload, "campus", patch::setCampus, 30);
            setString(payload, "officeAddr", patch::setOfficeAddr, 100);
            setString(payload, "phone", patch::setPhone, 30);
            setString(payload, "email", patch::setEmail, 100);
            if (payload.get("age") != null && !String.valueOf(payload.get("age")).trim().isEmpty()) {
                patch.setAge(Integer.valueOf(String.valueOf(payload.get("age"))));
            }
            userMapper.updateById(patch);
        } catch (Exception ignored) {
            // 老数据可能是纯文本说明，审批通过只流转状态，不做字段写回。
        }
    }

    private void setString(Map<String, Object> payload, String key, java.util.function.Consumer<String> setter, int maxLength) {
        if (!payload.containsKey(key)) {
            return;
        }
        setter.accept(InputSanitizer.limit(String.valueOf(payload.get(key)), maxLength));
    }

    private void checkAdmin() {
        if (!LoginUser.isAdmin()) {
            throw new IllegalArgumentException("无管理员权限");
        }
    }

    private void sanitizeUser(User user) {
        user.setJobNo(InputSanitizer.limit(user.getJobNo(), 30));
        user.setName(InputSanitizer.limit(user.getName(), 20));
        user.setCollege(InputSanitizer.limit(user.getCollege(), 50));
        user.setGender(InputSanitizer.limit(user.getGender(), 6));
        user.setPolitics(InputSanitizer.limit(user.getPolitics(), 30));
        user.setHighestEdu(InputSanitizer.limit(user.getHighestEdu(), 50));
        user.setCampus(InputSanitizer.limit(user.getCampus(), 30));
        user.setOfficeAddr(InputSanitizer.limit(user.getOfficeAddr(), 100));
        user.setPhone(InputSanitizer.limit(user.getPhone(), 30));
        user.setEmail(InputSanitizer.limit(user.getEmail(), 100));
        if (user.getAge() != null && (user.getAge() < 18 || user.getAge() > 80)) {
            throw new IllegalArgumentException("年龄需在 18 到 80 之间");
        }
        user.setRole(InputSanitizer.limit(user.getRole(), 20));
    }
}

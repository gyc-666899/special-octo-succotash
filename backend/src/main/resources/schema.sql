CREATE DATABASE IF NOT EXISTS counselor_manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE counselor_manage;

DROP TABLE IF EXISTS update_record;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS study_exp;
DROP TABLE IF EXISTS work_exp;
DROP TABLE IF EXISTS batch_record;
DROP TABLE IF EXISTS collection_batch;
DROP TABLE IF EXISTS dict;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  job_no VARCHAR(30) NOT NULL UNIQUE COMMENT '工号（登录账号）',
  password VARCHAR(100) NOT NULL COMMENT '加密密码',
  name VARCHAR(20) NOT NULL COMMENT '姓名',
  college VARCHAR(50) NOT NULL COMMENT '学院',
  gender VARCHAR(6) COMMENT '男/女',
  politics VARCHAR(30) COMMENT '政治面貌',
  highest_edu VARCHAR(50) COMMENT '最高学历',
  campus VARCHAR(30) COMMENT '校区',
  office_addr VARCHAR(100) COMMENT '办公地点',
  phone VARCHAR(30) COMMENT '联系电话',
  email VARCHAR(100) COMMENT '电子邮件',
  age INT COMMENT '年龄',
  cert_img VARCHAR(255) COMMENT '证件照地址',
  life_imgs TEXT COMMENT '多张生活照，逗号分隔',
  role VARCHAR(20) DEFAULT 'COUNSELOR' COMMENT '角色 ADMIN/COUNSELOR',
  create_time DATETIME DEFAULT NOW(),
  update_time DATETIME DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE collection_batch (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  batch_name VARCHAR(100) NOT NULL COMMENT '批次名称',
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  is_open TINYINT DEFAULT 1 COMMENT '1启用 0关闭',
  create_time DATETIME DEFAULT NOW()
);

CREATE TABLE batch_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '辅导员ID',
  batch_id BIGINT NOT NULL COMMENT '批次ID',
  status TINYINT NOT NULL COMMENT '1未填写 2审核中 3已通过 4驳回',
  reject_reason TEXT COMMENT '驳回原因',
  submit_time DATETIME NULL,
  FOREIGN KEY(user_id) REFERENCES user(id),
  FOREIGN KEY(batch_id) REFERENCES collection_batch(id)
);

CREATE TABLE work_exp (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  unit VARCHAR(100) COMMENT '任职单位',
  start_date DATE,
  end_date DATE,
  work_type VARCHAR(30) COMMENT '任职类别',
  student_type VARCHAR(30) COMMENT '带教学生类型',
  student_count INT COMMENT '学生人数',
  grade VARCHAR(50) COMMENT '带教年级',
  FOREIGN KEY(user_id) REFERENCES user(id)
);

CREATE TABLE study_exp (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  edu_type VARCHAR(50) COMMENT '学历类型',
  school VARCHAR(100) COMMENT '院校',
  major VARCHAR(50) COMMENT '专业',
  in_date DATE,
  out_date DATE,
  FOREIGN KEY(user_id) REFERENCES user(id)
);

CREATE TABLE update_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  change_content TEXT COMMENT '变更JSON',
  status TINYINT COMMENT '1审核中 2通过 3驳回',
  reject_reason TEXT,
  create_time DATETIME DEFAULT NOW()
);

CREATE TABLE announcement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(120) NOT NULL COMMENT '公告标题',
  content TEXT COMMENT '公告内容',
  level VARCHAR(20) DEFAULT 'info' COMMENT 'info/warn/urgent',
  is_top TINYINT DEFAULT 0 COMMENT '1置顶 0普通',
  publish_time DATETIME DEFAULT NOW()
);

CREATE TABLE dict (
  id INT AUTO_INCREMENT PRIMARY KEY,
  type VARCHAR(20) COMMENT '字典类型edu/college/politic',
  label VARCHAR(50) COMMENT '展示文本',
  value VARCHAR(50) COMMENT '存储值'
);

CREATE INDEX idx_user_role ON user(role);
CREATE INDEX idx_user_college ON user(college);
CREATE INDEX idx_user_edu ON user(highest_edu);
CREATE INDEX idx_user_politics ON user(politics);
CREATE INDEX idx_user_campus ON user(campus);
CREATE INDEX idx_batch_open_time ON collection_batch(is_open, start_time, end_time);
CREATE INDEX idx_batch_record_user ON batch_record(user_id, batch_id);
CREATE INDEX idx_batch_record_status ON batch_record(status, submit_time);
CREATE INDEX idx_work_user_start ON work_exp(user_id, start_date);
CREATE INDEX idx_study_user_in ON study_exp(user_id, in_date);
CREATE INDEX idx_update_user_status ON update_record(user_id, status, create_time);
CREATE INDEX idx_update_status_time ON update_record(status, create_time);
CREATE INDEX idx_announcement_top_time ON announcement(is_top, publish_time);
CREATE INDEX idx_dict_type ON dict(type);

INSERT INTO user(job_no,password,name,college,gender,politics,highest_edu,campus,office_addr,phone,email,age,cert_img,role)
VALUES
('admin','e10adc3949ba59abbe56e057f20f883e','系统管理员','学生工作部','男','中共党员','硕士研究生','主校区','行政楼 201','028-80000001','admin@school.edu.cn',38,'/avatars/admin.svg','ADMIN'),
('1001','e10adc3949ba59abbe56e057f20f883e','张老师','A学院','女','中共党员','硕士研究生','主校区','学工楼 301','13800001001','zhang@school.edu.cn',29,'/avatars/zhang.svg','COUNSELOR'),
('1002','e10adc3949ba59abbe56e057f20f883e','李老师','B学院','男','群众','本科','南校区','综合楼 206','13800001002','li@school.edu.cn',31,'/avatars/li.svg','COUNSELOR'),
('1003','e10adc3949ba59abbe56e057f20f883e','王老师','A学院','女','中共党员','博士研究生','主校区','学工楼 415','13800001003','wang@school.edu.cn',35,'/avatars/wang.svg','COUNSELOR');

INSERT INTO collection_batch(batch_name,start_time,end_time,is_open) VALUES
('2026 年辅导员基础信息采集','2026-07-01 00:00:00','2026-08-31 23:59:59',1),
('2026 年暑期信息核验','2026-06-01 00:00:00','2026-06-30 23:59:59',0),
('2026 年秋季开学档案复核','2026-09-01 00:00:00','2026-09-20 23:59:59',1);

INSERT INTO batch_record(user_id,batch_id,status,reject_reason) VALUES
(2,1,1,NULL),
(2,2,3,NULL),
(2,3,4,'工作经历缺少带教学生人数，请补充后重新提交。'),
(3,1,2,NULL),
(4,1,3,NULL);

INSERT INTO work_exp(user_id,unit,start_date,end_date,work_type,student_type,student_count,grade) VALUES
(2,'A学院学生工作办公室','2024-09-01',NULL,'专职辅导员','本科生',268,'2024级'),
(2,'A学院团委','2022-09-01','2024-08-31','兼职辅导员','本科生',180,'2022级'),
(3,'B学院学生事务中心','2023-03-01',NULL,'专职辅导员','本科生',235,'2023级'),
(4,'A学院研究生工作办公室','2021-09-01',NULL,'研究生辅导员','研究生',128,'2021级');

INSERT INTO study_exp(user_id,edu_type,school,major,in_date,out_date) VALUES
(2,'硕士研究生','示范大学','思想政治教育','2021-09-01','2024-06-30'),
(3,'本科','城市学院','心理学','2018-09-01','2022-06-30'),
(4,'博士研究生','重点大学','教育管理','2017-09-01','2021-06-30');

INSERT INTO update_record(user_id,change_content,status,reject_reason) VALUES
(2,'申请更新办公地点为学工楼 301',2,NULL),
(2,'申请补充 2024 级本科生带教信息',1,NULL),
(2,'申请修改最高学历为博士研究生',3,'学历证明材料未上传。');

INSERT INTO announcement(title,content,level,is_top,publish_time) VALUES
('2026 年辅导员基础信息采集已开始','请各位辅导员在截止日期前完成基础信息、照片、工作经历和学习经历维护。','urgent',1,NOW()),
('照片上传规范提醒','证件照请使用清晰正面照，生活照最多上传 5 张，单张不超过 10MB。','warn',0,NOW()),
('AI 档案助手上线','系统已上线档案完整度评分、风险提示、文本润色和业务问答能力。','info',0,NOW());

INSERT INTO dict(type,label,value) VALUES
('edu','专科','专科'),
('edu','本科','本科'),
('edu','硕士','硕士'),
('politic','中共党员','中共党员'),
('politic','中共预备党员','中共预备党员'),
('politic','共青团员','共青团员'),
('politic','群众','群众'),
('politic','民主党派','民主党派'),
('college','A学院','A学院'),
('college','B学院','B学院'),
('college','城市学院','城市学院'),
('college','信息工程学院','信息工程学院'),
('college','马克思主义学院','马克思主义学院'),
('college','学生工作部','学生工作部'),
('campus','主校区','主校区'),
('campus','南校区','南校区'),
('campus','东校区','东校区'),
('campus','西校区','西校区');
